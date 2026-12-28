import { useCallback, useEffect, useState } from 'react'
import {
  ClipboardCheck,
  History,
  RefreshCw,
  Sparkles,
  ChevronDown,
  ChevronUp,
} from 'lucide-react'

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

function ScoreCard({ label, score }) {
  const value = Number(score)
  const valid = Number.isFinite(value)

  return (
    <div className="rounded-lg border border-gray-200 bg-white p-3">
      <p className="text-xs font-medium text-gray-500">{label}</p>
      <p className="mt-1 text-2xl font-bold text-gray-900">
        {valid ? `${value}/100` : 'N/A'}
      </p>
      {valid && (
        <div className="mt-2 h-2 overflow-hidden rounded-full bg-gray-100">
          <div
            className="h-full rounded-full bg-blue-600"
            style={{ width: `${Math.max(0, Math.min(100, value))}%` }}
          />
        </div>
      )}
    </div>
  )
}

function AnalysisList({ title, items, color = 'gray' }) {
  const colors = {
    green: 'border-green-200 bg-green-50',
    red: 'border-red-200 bg-red-50',
    amber: 'border-amber-200 bg-amber-50',
    blue: 'border-blue-200 bg-blue-50',
    gray: 'border-gray-200 bg-gray-50',
  }

  return (
    <section>
      <h4 className="mb-2 text-sm font-semibold text-gray-800">{title}</h4>
      {!items?.length ? (
        <p className="text-sm text-gray-500">No items provided.</p>
      ) : (
        <ul className="space-y-2">
          {items.map((item, index) => (
            <li
              key={`${title}-${index}`}
              className={`rounded-lg border px-3 py-2 text-sm leading-5 text-gray-700 ${colors[color]}`}
            >
              {item}
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

function AiAnalysisReport({ analysis }) {
  if (!analysis) return null

  return (
    <div className="mt-4 space-y-5 rounded-xl border border-blue-200 bg-blue-50/40 p-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <h3 className="font-bold text-gray-900">AI Proposal Assessment</h3>
          <p className="mt-1 text-xs text-gray-500">
            Generated: {formatDate(analysis.createdAt)}
          </p>
        </div>
        <span className="rounded-full bg-blue-100 px-3 py-1 text-sm font-bold text-blue-800">
          Overall: {analysis.overallScore}/100
        </span>
      </div>

      <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-5">
        <ScoreCard label="Problem alignment" score={analysis.problemAlignmentScore} />
        <ScoreCard label="Technical feasibility" score={analysis.technicalFeasibilityScore} />
        <ScoreCard label="Budget assessment" score={analysis.budgetAssessmentScore} />
        <ScoreCard label="Timeline assessment" score={analysis.timelineAssessmentScore} />
        <ScoreCard label="Overall score" score={analysis.overallScore} />
      </div>

      <section>
        <h4 className="text-sm font-semibold text-gray-800">Executive assessment</h4>
        <p className="mt-1 whitespace-pre-line text-sm leading-6 text-gray-700">
          {analysis.summary}
        </p>
      </section>

      <div className="grid gap-5 md:grid-cols-2">
        <AnalysisList title="Strengths" items={analysis.strengths} color="green" />
        <AnalysisList title="Weaknesses" items={analysis.weaknesses} color="red" />
        <AnalysisList title="Implementation risks" items={analysis.implementationRisks} color="amber" />
        <AnalysisList title="Missing information" items={analysis.missingInformation} color="gray" />
      </div>

      <AnalysisList
        title="Recommendations"
        items={analysis.recommendations}
        color="blue"
      />

      <p className="border-t border-blue-100 pt-3 text-xs text-gray-500">
        AI model: {analysis.modelName || 'Not available'}.
        This assessment is advisory and does not make or change government approval decisions.
      </p>
    </div>
  )
}

function GovernmentProposalsPage() {
  const [proposals, setProposals] = useState([])
  const [comments, setComments] = useState({})
  const [history, setHistory] = useState({})
  const [analyses, setAnalyses] = useState({})
  const [analysisHistoryOpen, setAnalysisHistoryOpen] = useState({})
  const [analysisLoading, setAnalysisLoading] = useState({})
  const [analysisErrors, setAnalysisErrors] = useState({})
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [activeProposal, setActiveProposal] = useState('')
  const [workingProposal, setWorkingProposal] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sortOrder, setSortOrder] = useState('NEWEST')

  const loadProposals = useCallback(async (showLoader = true) => {
    if (showLoader) setLoading(true)
    else setRefreshing(true)

    setError('')

    try {
      const response = await governmentService.getProposals()
      const receivedProposals = response.data || []
      setProposals(receivedProposals)

      const analysisResults = await Promise.all(
        receivedProposals.map(async (proposal) => {
          try {
            const result = await governmentService.getProposalAiAnalysisHistory(proposal.id)
            return [proposal.id, result.data || []]
          } catch {
            return [proposal.id, []]
          }
        })
      )

      setAnalyses(Object.fromEntries(analysisResults))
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

  const analyzeProposal = async (proposalId) => {
    setAnalysisLoading((current) => ({ ...current, [proposalId]: true }))
    setAnalysisErrors((current) => ({ ...current, [proposalId]: '' }))

    try {
      const response = await governmentService.analyzeProposal(proposalId)
      const newAnalysis = response.data

      setAnalyses((current) => ({
        ...current,
        [proposalId]: [
          newAnalysis,
          ...(current[proposalId] || []).filter((item) => item.id !== newAnalysis.id),
        ],
      }))

      setAnalysisHistoryOpen((current) => ({
        ...current,
        [proposalId]: false,
      }))
    } catch (err) {
      setAnalysisErrors((current) => ({
        ...current,
        [proposalId]: err.response?.data?.message || 'Unable to generate AI proposal analysis.',
      }))
    } finally {
      setAnalysisLoading((current) => ({ ...current, [proposalId]: false }))
    }
  }

  const toggleAnalysisHistory = (proposalId) => {
    setAnalysisHistoryOpen((current) => ({
      ...current,
      [proposalId]: !current[proposalId],
    }))
  }

  if (loading) return <Loading message="Loading received proposals..." fullScreen />

  const pending = proposals.filter((item) =>
    ['SUBMITTED', 'UNDER_REVIEW'].includes(item.status)
  )

  const filteredProposals = proposals
    .filter((proposal) => {
      const term = search.trim().toLowerCase()

      const matchesSearch =
        !term ||
        [proposal.title, proposal.startupName, proposal.problemTitle]
          .some((value) => String(value || '').toLowerCase().includes(term))

      const matchesStatus =
        statusFilter === 'ALL' ||
        String(proposal.status || '').toUpperCase() === statusFilter

      return matchesSearch && matchesStatus
    })
    .sort((a, b) => {
      const dateA = new Date(a.submittedAt || 0).getTime()
      const dateB = new Date(b.submittedAt || 0).getTime()

      return sortOrder === 'NEWEST'
        ? dateB - dateA
        : dateA - dateB
    })

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Proposals & Reviews"
        description="Review startup submissions, assess proposals using AI and record government decisions."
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

      {proposals.length > 0 && (
        <div className="mb-5 grid gap-3 rounded-xl border border-gray-200 bg-white p-4 sm:grid-cols-3">
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search proposals, startups or problems..."
            aria-label="Search proposals"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-100"
          />

          <select
            value={statusFilter}
            onChange={(event) => setStatusFilter(event.target.value)}
            aria-label="Filter proposals by status"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="ALL">All proposal statuses</option>
            <option value="SUBMITTED">Submitted</option>
            <option value="UNDER_REVIEW">Under review</option>
            <option value="REVISION_REQUESTED">Revision requested</option>
            <option value="ACCEPTED">Accepted</option>
            <option value="REJECTED">Rejected</option>
          </select>

          <select
            value={sortOrder}
            onChange={(event) => setSortOrder(event.target.value)}
            aria-label="Sort proposals by submission date"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="NEWEST">Newest submissions first</option>
            <option value="OLDEST">Oldest submissions first</option>
          </select>

          <p className="text-xs text-gray-500 sm:col-span-3">
            Showing {filteredProposals.length} of {proposals.length} proposals
          </p>
        </div>
      )}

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
      ) : filteredProposals.length === 0 ? (
        <Card>
          <div className="py-10 text-center">
            <ClipboardCheck className="mx-auto text-gray-300" size={38} />
            <h2 className="mt-3 font-semibold text-gray-900">No matching proposals</h2>
            <p className="mt-1 text-sm text-gray-500">
              Try changing your search term or status filter.
            </p>
            <button
              type="button"
              onClick={() => {
                setSearch('')
                setStatusFilter('ALL')
                setSortOrder('NEWEST')
              }}
              className="mt-4 rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Clear filters
            </button>
          </div>
        </Card>
      ) : (
        filteredProposals.map((proposal) => {
          const canReview = ['SUBMITTED', 'UNDER_REVIEW'].includes(proposal.status)
          const isWorking = workingProposal === proposal.id
          const proposalAnalyses = analyses[proposal.id] || []
          const latestAnalysis = proposalAnalyses[0]
          const isAnalyzing = Boolean(analysisLoading[proposal.id])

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
                  <p>
                    <span className="font-semibold">Requested budget:</span>{' '}
                    {proposal.requestedBudget == null
                      ? 'Not specified'
                      : `₹${Number(proposal.requestedBudget).toLocaleString('en-IN')}`}
                  </p>
                  <p>
                    <span className="font-semibold">Timeline:</span>{' '}
                    {proposal.estimatedTimelineWeeks
                      ? `${proposal.estimatedTimelineWeeks} weeks`
                      : 'Not specified'}
                  </p>
                </div>
              </div>

              <div className="mt-5 border-t border-gray-100 pt-5">
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div>
                    <h3 className="flex items-center gap-2 font-semibold text-gray-900">
                      <Sparkles size={18} className="text-blue-600" />
                      AI Proposal Analysis
                    </h3>
                    <p className="mt-1 text-xs text-gray-500">
                      Generate an evidence-based assessment using the local AI model.
                    </p>
                  </div>

                  <button
                    type="button"
                    disabled={isAnalyzing}
                    onClick={() => analyzeProposal(proposal.id)}
                    className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                  >
                    <Sparkles size={15} className={isAnalyzing ? 'animate-pulse' : ''} />
                    {isAnalyzing
                      ? 'Analyzing...'
                      : latestAnalysis
                        ? 'Re-analyze Proposal'
                        : 'Analyze Proposal'}
                  </button>
                </div>

                {analysisErrors[proposal.id] && (
                  <div className="mt-3 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
                    {analysisErrors[proposal.id]}
                  </div>
                )}

                {latestAnalysis ? (
                  <>
                    <AiAnalysisReport analysis={latestAnalysis} />

                    {proposalAnalyses.length > 1 && (
                      <div className="mt-4">
                        <button
                          type="button"
                          onClick={() => toggleAnalysisHistory(proposal.id)}
                          className="inline-flex items-center gap-2 text-sm font-semibold text-blue-700 hover:text-blue-800"
                        >
                          <History size={15} />
                          {analysisHistoryOpen[proposal.id]
                            ? 'Hide analysis history'
                            : `View analysis history (${proposalAnalyses.length})`}
                          {analysisHistoryOpen[proposal.id]
                            ? <ChevronUp size={15} />
                            : <ChevronDown size={15} />}
                        </button>

                        {analysisHistoryOpen[proposal.id] && (
                          <div className="mt-4 space-y-4">
                            {proposalAnalyses.slice(1).map((analysis, index) => (
                              <details
                                key={analysis.id}
                                className="rounded-lg border border-gray-200 bg-white p-3"
                              >
                                <summary className="cursor-pointer text-sm font-semibold text-gray-800">
                                  Analysis #{proposalAnalyses.length - index - 1}
                                  {' · '}
                                  {formatDate(analysis.createdAt)}
                                  {' · '}
                                  Overall score: {analysis.overallScore}/100
                                </summary>
                                <AiAnalysisReport analysis={analysis} />
                              </details>
                            ))}
                          </div>
                        )}
                      </div>
                    )}
                  </>
                ) : (
                  <p className="mt-4 rounded-lg bg-gray-50 p-4 text-sm text-gray-500">
                    No AI assessment has been generated for this proposal yet.
                  </p>
                )}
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
                            {entry.comments && (
                              <p className="mt-1 text-sm text-gray-600">{entry.comments}</p>
                            )}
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