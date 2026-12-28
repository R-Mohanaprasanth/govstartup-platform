import { useCallback, useEffect, useState } from 'react'
import { FileText, Send, History, RefreshCw } from 'lucide-react'
import startupService from '../../services/startupService'
import Card from '../../components/common/Card'
import ErrorMessage from '../../components/common/ErrorMessage'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'

const initialForm = {
  title: '',
  executiveSummary: '',
  proposedSolution: '',
  technicalApproach: '',
  implementationPlan: '',
  expectedOutcomes: '',
  requestedBudget: '',
  estimatedTimelineWeeks: '',
}

function formatDate(value) {
  return value ? new Date(value).toLocaleString() : 'Not available'
}

function ProposalStatus({ status }) {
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

function StartupProposalsPage() {
  const [invitations, setInvitations] = useState([])
  const [proposals, setProposals] = useState([])
  const [selectedInvitation, setSelectedInvitation] = useState('')
  const [form, setForm] = useState(initialForm)
  const [history, setHistory] = useState([])
  const [historyProposal, setHistoryProposal] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [proposalSearch, setProposalSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sortOrder, setSortOrder] = useState('NEWEST')

  const loadData = useCallback(async (showLoader = true) => {
    if (showLoader) setLoading(true)
    else setRefreshing(true)

    setError('')
    try {
      const [invitationResponse, proposalResponse] = await Promise.all([
        startupService.getInvitations(),
        startupService.getProposals(),
      ])

      setInvitations(invitationResponse.data || [])
      setProposals(proposalResponse.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load proposals.')
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  const acceptedInvitations = invitations.filter(
    (item) => item.status === 'ACCEPTED'
  )

  const availableInvitations = acceptedInvitations.filter(
    (item) => !proposals.some((proposal) =>
      proposal.invitationId === item.invitationId &&
      proposal.status !== 'REVISION_REQUESTED'
    )
  )

  const revisionProposals = proposals.filter(
    (proposal) => proposal.status === 'REVISION_REQUESTED'
  )

  const filteredProposals = proposals
    .filter((proposal) => {
      const term = proposalSearch.trim().toLowerCase()
      const matchesSearch =
        !term ||
        [proposal.title, proposal.problemTitle]
          .some((value) => String(value || '').toLowerCase().includes(term))
      const matchesStatus =
        statusFilter === 'ALL' ||
        String(proposal.status || '').toUpperCase() === statusFilter
      return matchesSearch && matchesStatus
    })
    .sort((a, b) => {
      const dateA = new Date(a.submittedAt || 0).getTime()
      const dateB = new Date(b.submittedAt || 0).getTime()
      return sortOrder === 'NEWEST' ? dateB - dateA : dateA - dateB
    })


  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setNotice('')

    if (!selectedInvitation) {
      setError('Select an accepted invitation first.')
      return
    }

    if (form.requestedBudget !== '' &&
      (!Number.isFinite(Number(form.requestedBudget)) || Number(form.requestedBudget) < 0)) {
      setError('Enter a valid non-negative requested budget.')
      return
    }

    if (form.estimatedTimelineWeeks !== '' &&
      (!Number.isInteger(Number(form.estimatedTimelineWeeks)) || Number(form.estimatedTimelineWeeks) < 1)) {
      setError('Estimated timeline must be a positive whole number of weeks.')
      return
    }

    setSubmitting(true)
    try {
      const payload = {
        invitationId: selectedInvitation,
        title: form.title,
        executiveSummary: form.executiveSummary,
        proposedSolution: form.proposedSolution,
        technicalApproach: form.technicalApproach,
        implementationPlan: form.implementationPlan,
        expectedOutcomes: form.expectedOutcomes,
        requestedBudget: form.requestedBudget === '' ? null : Number(form.requestedBudget),
        estimatedTimelineWeeks: form.estimatedTimelineWeeks === '' ? null : Number(form.estimatedTimelineWeeks),
      }

      await startupService.submitProposal(payload)
      setNotice('Proposal submitted successfully.')
      setForm(initialForm)
      setSelectedInvitation('')
      await loadData(false)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to submit the proposal.')
    } finally {
      setSubmitting(false)
    }
  }

  const viewHistory = async (proposalId) => {
    setError('')
    setHistoryProposal(proposalId)
    try {
      const response = await startupService.getProposalHistory(proposalId)
      setHistory(response.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load proposal history.')
    }
  }

  const updateField = (event) => {
    setForm((current) => ({
      ...current,
      [event.target.name]: event.target.value,
    }))
  }

  if (loading) return <Loading message="Loading your proposals..." fullScreen />

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="My Proposals"
        description="Submit solutions for accepted Government invitations and track review progress."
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
          <p className="text-sm text-gray-500">Under review</p>
          <p className="mt-2 text-3xl font-bold text-amber-600">
            {proposals.filter((item) => item.status === 'UNDER_REVIEW').length}
          </p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Revision requested</p>
          <p className="mt-2 text-3xl font-bold text-orange-600">{revisionProposals.length}</p>
        </Card>
      </div>

      <div className="mb-6 flex justify-end">
        <button
          type="button"
          onClick={() => loadData(false)}
          disabled={refreshing}
          className="inline-flex items-center gap-2 rounded-lg border px-3 py-2 text-sm font-medium hover:bg-gray-50 disabled:opacity-50"
        >
          <RefreshCw size={15} className={refreshing ? 'animate-spin' : ''} />
          Refresh
        </button>
      </div>

      <Card title="Submit a Proposal" description="Only accepted invitations can receive proposals.">
        {availableInvitations.length === 0 && revisionProposals.length === 0 ? (
          <p className="text-sm text-gray-500">
            No accepted invitations are currently available for proposal submission.
          </p>
        ) : (
          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Accepted invitation</label>
              <select
                value={selectedInvitation}
                onChange={(event) => setSelectedInvitation(event.target.value)}
                required
                className="w-full rounded-lg border border-gray-300 px-3 py-2.5 text-sm"
              >
                <option value="">Select an invitation</option>
                {availableInvitations.map((item) => (
                  <option key={item.invitationId} value={item.invitationId}>
                    {item.problemTitle}
                  </option>
                ))}
                {revisionProposals.map((item) => (
                  <option key={item.invitationId} value={item.invitationId}>
                    {item.problemTitle} — revision requested
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Proposal title *</label>
              <input name="title" value={form.title} onChange={updateField} maxLength={200} required className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Executive summary *</label>
              <textarea name="executiveSummary" value={form.executiveSummary} onChange={updateField} maxLength={5000} required rows={3} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Proposed solution *</label>
              <textarea name="proposedSolution" value={form.proposedSolution} onChange={updateField} maxLength={10000} required rows={4} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Technical approach</label>
              <textarea name="technicalApproach" value={form.technicalApproach} onChange={updateField} maxLength={10000} rows={3} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Implementation plan</label>
              <textarea name="implementationPlan" value={form.implementationPlan} onChange={updateField} maxLength={10000} rows={3} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">Expected outcomes</label>
              <textarea name="expectedOutcomes" value={form.expectedOutcomes} onChange={updateField} maxLength={5000} rows={3} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">Requested budget (₹)</label>
                <input type="number" min="0" step="0.01" name="requestedBudget" value={form.requestedBudget} onChange={updateField} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
              </div>
              <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">Estimated timeline (weeks)</label>
                <input type="number" min="1" step="1" name="estimatedTimelineWeeks" value={form.estimatedTimelineWeeks} onChange={updateField} className="w-full rounded-lg border px-3 py-2.5 text-sm" />
              </div>
            </div>

            <button
              type="submit"
              disabled={submitting}
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              <Send size={16} />
              {submitting ? 'Submitting...' : 'Submit Proposal'}
            </button>
          </form>
        )}
      </Card>

      <Card title="Submitted Proposals" className="mt-6">
        {proposals.length > 0 && (
          <div className="mb-5 grid gap-3 rounded-lg border border-gray-200 p-4 sm:grid-cols-3">
            <input
              type="search"
              aria-label="Search submitted proposals"
              placeholder="Search proposal or problem..."
              value={proposalSearch}
              onChange={(event) => setProposalSearch(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            />
            <select
              aria-label="Filter proposals by status"
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="ALL">All statuses</option>
              {['SUBMITTED', 'UNDER_REVIEW', 'REVISION_REQUESTED', 'ACCEPTED', 'REJECTED'].map((status) => (
                <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>
              ))}
            </select>
            <select
              aria-label="Sort proposals by submission date"
              value={sortOrder}
              onChange={(event) => setSortOrder(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="NEWEST">Newest first</option>
              <option value="OLDEST">Oldest first</option>
            </select>
            <p className="text-sm text-gray-500 sm:col-span-3">
              Showing {filteredProposals.length} of {proposals.length} proposals
            </p>
          </div>
        )}
        {proposals.length === 0 ? (
          <p className="text-sm text-gray-500">You have not submitted any proposals yet.</p>
        ) : filteredProposals.length === 0 ? (
          <div className="py-8 text-center">
            <p className="text-sm text-gray-500">No proposals match your search or filters.</p>
            <button
              type="button"
              onClick={() => {
                setProposalSearch('')
                setStatusFilter('ALL')
                setSortOrder('NEWEST')
              }}
              className="mt-3 rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Clear filters
            </button>
          </div>
        ) : (
          <div className="divide-y divide-gray-100">
            {filteredProposals.map((proposal) => (
              <div key={proposal.id} className="py-5 first:pt-0 last:pb-0">
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <h3 className="font-semibold text-gray-900">{proposal.title}</h3>
                    <p className="mt-1 text-sm text-gray-500">{proposal.problemTitle}</p>
                    <p className="mt-1 text-xs text-gray-400">Submitted: {formatDate(proposal.submittedAt)}</p>
                  </div>
                  <ProposalStatus status={proposal.status} />
                </div>

                {proposal.status === 'REVISION_REQUESTED' && (
                  <p className="mt-3 text-sm text-orange-700">
                    The Government department has requested revisions. Review the history and resubmit using the same invitation.
                  </p>
                )}

                <button
                  type="button"
                  onClick={() => viewHistory(proposal.id)}
                  className="mt-3 inline-flex items-center gap-2 text-sm font-semibold text-blue-700 hover:text-blue-800"
                >
                  <History size={15} /> View status history
                </button>

                {historyProposal === proposal.id && (
                  <div className="mt-4 rounded-lg bg-gray-50 p-4">
                    {history.length === 0 ? (
                      <p className="text-sm text-gray-500">No history entries found.</p>
                    ) : (
                      <div className="space-y-4">
                        {history.map((entry) => (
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
            ))}
          </div>
        )}
      </Card>
    </div>
  )
}

export default StartupProposalsPage