import { useCallback, useEffect, useState } from 'react'
import { ClipboardCheck, History, RefreshCw, Send } from 'lucide-react'
import governmentService from '../../services/governmentService'
import Card from '../../components/common/Card'
import ErrorMessage from '../../components/common/ErrorMessage'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'

function formatDate(value) {
  return value ? new Date(value).toLocaleString() : 'Not available'
}

function StatusBadge({ status }) {
  const styles = {
    SUBMITTED: 'bg-blue-50 text-blue-700',
    UNDER_REVIEW: 'bg-amber-50 text-amber-700',
    REVISION_REQUESTED: 'bg-orange-50 text-orange-700',
    ACCEPTED: 'bg-green-50 text-green-700',
    REJECTED: 'bg-red-50 text-red-700',
  }

  return (
    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${styles[status] || 'bg-gray-100 text-gray-700'}`}>
      {(status || 'UNKNOWN').replaceAll('_', ' ')}
    </span>
  )
}

function GovernmentProposalsPage() {
  const [proposals, setProposals] = useState([])
  const [comments, setComments] = useState({})
  const [history, setHistory] = useState({})
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [activeProposal, setActiveProposal] = useState('')
  const [workingProposal, setWorkingProposal] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  const loadProposals = useCallback(async (showLoader = true) => {
    if (showLoader) setLoading(true)
    else setRefreshing(true)

    setError('')
    try {
      const response = await governmentService.getProposals()
      setProposals(response.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load received proposals.')
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    loadProposals()
  }, [loadProposals])

  const review = async (proposalId, status) => {
    const message = comments[proposalId] || ''

    if (status === 'REVISION_REQUESTED' && !message.trim()) {
      setError('Comments are required when requesting revisions.')
      return
    }

    if (status === 'REJECTED' && !message.trim()) {
      setError('Please provide a reason before rejecting a proposal.')
      return
    }

    setWorkingProposal(proposalId)
    setError('')
    setNotice('')

    try {
      await governmentService.reviewProposal(proposalId, {
        status,
        comments: message,
      })
      setNotice(`Proposal ${status.toLowerCase().replaceAll('_', ' ')} successfully.`)
      await loadProposals(false)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update proposal status.')
    } finally {
      setWorkingProposal('')
    }
  }

  const viewHistory = async (proposalId) => {
    setError('')
    setActiveProposal(proposalId)

    try {
      const response = await governmentService.getProposalHistory(proposalId)
      setHistory((current) => ({
        ...current,
        [proposalId]: response.data || [],
      }))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load proposal history.')
    }
  }

  if (loading) return <Loading message="Loading received proposals..." fullScreen />

  const pending = proposals.filter((item) =>
    ['SUBMITTED', 'UNDER_REVIEW'].includes(item.status)
  )

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Proposals & Reviews"
        description="Review startup submissions, provide feedback and record decisions."
      />

      {error && <ErrorMessage message={error} onClose={() => setError('')} className="mb-5" />}

      {notice && (
        <div className="mb-5 rounded-lg border border-green-200 bg-green-50 px-4 py-3 text-sm text-green-800">
          {notice}
        </div>
      )}

      <div className="mb-6 grid gap-4 sm:grid-cols-3">
        <Card>
          <p className="text-sm text-gray-500">Total proposals</p>
          <p className="mt-2 text-3xl font-bold">{proposals.length}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Awaiting decision</p>
          <p className="mt-2 text-3xl font-bold text-blue-700">{pending.length}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Accepted</p>
          <p className="mt-2 text-3xl font-bold text-green-600">
            {proposals.filter((item) => item.status === 'ACCEPTED').length}
          </p>
        </Card>
      </div>

      <div className="mb-5 flex justify-end">
        <button
          type="button"
          onClick={() => loadProposals(false)}
          disabled={refreshing}
          className="inline-flex items-center gap-2 rounded-lg border px-3 py-2 text-sm font-medium hover:bg-gray-50 disabled:opacity-50"
        >
          <RefreshCw size={15} className={refreshing ? 'animate-spin' : ''} />
          Refresh
        </button>
      </div>

      {proposals.length === 0 ? (
        <Card>
          <div className="py-10 text-center">
            <ClipboardCheck className="mx-auto text-gray-300" size={38} />
            <h2 className="mt-3 font-semibold text-gray-900">No proposals received</h2>
            <p className="mt-1 text-sm text-gray-500">
              Startup proposals submitted against your department's accepted invitations will appear here.
            </p>
          </div>
        </Card>
      ) : (
        proposals.map((proposal) => {
          const canReview = ['SUBMITTED', 'UNDER_REVIEW'].includes(proposal.status)
          const isWorking = workingProposal === proposal.id

          return (
            <Card key={proposal.id} className="mb-5">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <h2 className="text-lg font-bold text-gray-900">{proposal.title}</h2>
                  <p className="mt-1 text-sm text-gray-600">
                    Problem: {proposal.problemTitle}
                  </p>
                  <p className="mt-1 text-sm text-gray-500">
                    Startup: {proposal.startupName}
                  </p>
                  <p className="mt-1 text-xs text-gray-400">
                    Submitted: {formatDate(proposal.submittedAt)}
                  </p>
                </div>
                <StatusBadge status={proposal.status} />
              </div>

              <div className="mt-5 space-y-4">
                <section>
                  <h3 className="text-sm font-semibold text-gray-800">Executive summary</h3>
                  <p className="mt-1 whitespace-pre-line text-sm leading-6 text-gray-600">{proposal.executiveSummary}</p>
                </section>
                <section>
                  <h3 className="text-sm font-semibold text-gray-800">Proposed solution</h3>
                  <p className="mt-1 whitespace-pre-line text-sm leading-6 text-gray-600">{proposal.proposedSolution}</p>
                </section>

                {proposal.technicalApproach && (
                  <section>
                    <h3 className="text-sm font-semibold text-gray-800">Technical approach</h3>
                    <p className="mt-1 whitespace-pre-line text-sm text-gray-600">{proposal.technicalApproach}</p>
                  </section>
                )}

                {proposal.implementationPlan && (
                  <section>
                    <h3 className="text-sm font-semibold text-gray-800">Implementation plan</h3>
                    <p className="mt-1 whitespace-pre-line text-sm text-gray-600">{proposal.implementationPlan}</p>
                  </section>
                )}

                {proposal.expectedOutcomes && (
                  <section>
                    <h3 className="text-sm font-semibold text-gray-800">Expected outcomes</h3>
                    <p className="mt-1 whitespace-pre-line text-sm text-gray-600">{proposal.expectedOutcomes}</p>
                  </section>
                )}

                <div className="grid gap-3 rounded-lg bg-gray-50 p-4 text-sm sm:grid-cols-2">
                  <p><span className="font-semibold">Requested budget:</span> {proposal.requestedBudget == null ? 'Not specified' : `₹${Number(proposal.requestedBudget).toLocaleString('en-IN')}`}</p>
                  <p><span className="font-semibold">Timeline:</span> {proposal.estimatedTimelineWeeks ? `${proposal.estimatedTimelineWeeks} weeks` : 'Not specified'}</p>
                </div>
              </div>

              {canReview && (
                <div className="mt-5 border-t border-gray-100 pt-5">
                  <label className="mb-2 block text-sm font-semibold text-gray-800">
                    Review comments
                  </label>
                  <textarea
                    rows={3}
                    value={comments[proposal.id] || ''}
                    onChange={(event) => setComments((current) => ({
                      ...current,
                      [proposal.id]: event.target.value,
                    }))}
                    placeholder="Add feedback or explain requested revisions..."
                    className="w-full rounded-lg border border-gray-300 px-3 py-2.5 text-sm"
                  />

                  <div className="mt-3 flex flex-wrap gap-2">
                    {proposal.status === 'SUBMITTED' && (
                      <button
                        type="button"
                        disabled={isWorking}
                        onClick={() => review(proposal.id, 'UNDER_REVIEW')}
                        className="rounded-lg bg-amber-500 px-4 py-2 text-sm font-semibold text-white hover:bg-amber-600 disabled:opacity-50"
                      >
                        {isWorking ? 'Updating...' : 'Start Review'}
                      </button>
                    )}
                    <button
                      type="button"
                      disabled={isWorking}
                      onClick={() => review(proposal.id, 'REVISION_REQUESTED')}
                      className="rounded-lg border border-orange-300 px-4 py-2 text-sm font-semibold text-orange-700 hover:bg-orange-50 disabled:opacity-50"
                    >
                      Request Revision
                    </button>
                    <button
                      type="button"
                      disabled={isWorking}
                      onClick={() => review(proposal.id, 'ACCEPTED')}
                      className="rounded-lg bg-green-600 px-4 py-2 text-sm font-semibold text-white hover:bg-green-700 disabled:opacity-50"
                    >
                      Accept Proposal
                    </button>
                    <button
                      type="button"
                      disabled={isWorking}
                      onClick={() => review(proposal.id, 'REJECTED')}
                      className="rounded-lg border border-red-300 px-4 py-2 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50"
                    >
                      Reject
                    </button>
                  </div>
                </div>
              )}

              <div className="mt-4 border-t border-gray-100 pt-4">
                <button
                  type="button"
                  onClick={() => viewHistory(proposal.id)}
                  className="inline-flex items-center gap-2 text-sm font-semibold text-blue-700 hover:text-blue-800"
                >
                  <History size={15} /> View status history
                </button>

                {activeProposal === proposal.id && (
                  <div className="mt-4 rounded-lg bg-gray-50 p-4">
                    {(history[proposal.id] || []).length === 0 ? (
                      <p className="text-sm text-gray-500">No history entries found.</p>
                    ) : (
                      <div className="space-y-4">
                        {history[proposal.id].map((entry) => (
                          <div key={entry.id} className="border-l-2 border-blue-300 pl-3">
                            <p className="text-sm font-semibold text-gray-800">
                              {entry.previousStatus || 'Created'} → {entry.newStatus}
                            </p>
                            {entry.comments && <p className="mt-1 text-sm text-gray-600">{entry.comments}</p>}
                            <p className="mt-1 text-xs text-gray-400">
                              {entry.changedBy} · {formatDate(entry.createdAt)}
                            </p>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                )}
              </div>
            </Card>
          )
        })
      )}
    </div>
  )
}

export default GovernmentProposalsPage