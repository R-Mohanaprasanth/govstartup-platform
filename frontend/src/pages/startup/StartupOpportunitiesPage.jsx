import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  BriefcaseBusiness,
  CalendarDays,
  CheckCircle2,
  ChevronDown,
  ChevronUp,
  Clock3,
  Mail,
  RefreshCw,
  Send,
  XCircle,
} from 'lucide-react'
import startupService from '../../services/startupService'
import Card from '../../components/common/Card'
import ErrorMessage from '../../components/common/ErrorMessage'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'

function formatDate(value) {
  if (!value) return 'Not specified'
  return new Date(value).toLocaleDateString()
}

function formatAmount(value) {
  if (value === null || value === undefined) return null
  return `₹${Number(value).toLocaleString('en-IN')}`
}

function readable(value) {
  if (value === null || value === undefined || value === '') return []
  if (Array.isArray(value)) return value.map(String)
  if (typeof value === 'object') {
    if (Array.isArray(value.items)) return value.items.map(String)
    return Object.entries(value).map(([key, item]) =>
      `${key}: ${Array.isArray(item) ? item.join(', ') : String(item)}`
    )
  }
  return [String(value)]
}

function ScoreBreakdown({ opportunity }) {
  const scores = [
    ['Semantic', opportunity.semanticScore],
    ['Technology', opportunity.technologyScore],
    ['Domain', opportunity.domainScore],
    ['Experience', opportunity.experienceScore],
    ['Budget', opportunity.budgetScore],
    ['Other', opportunity.otherScore],
  ].filter(([, value]) => value !== null && value !== undefined)

  if (scores.length === 0) {
    return <p className="text-sm text-gray-500">No score breakdown available.</p>
  }

  return (
    <div className="grid gap-3 sm:grid-cols-2">
      {scores.map(([label, value]) => (
        <div key={label}>
          <div className="mb-1 flex justify-between text-sm">
            <span className="text-gray-600">{label}</span>
            <span className="font-semibold text-gray-800">{Number(value).toFixed(2)}</span>
          </div>
          <div className="h-2 overflow-hidden rounded-full bg-gray-100">
            <div
              className="h-full rounded-full bg-blue-600"
              style={{ width: `${Math.min(100, Math.max(0, Number(value)))}%` }}
            />
          </div>
        </div>
      ))}
    </div>
  )
}

function OpportunityCard({ opportunity }) {
  const [expanded, setExpanded] = useState(false)
  const reasons = readable(opportunity.eligibilityReasons)
  const explanations = readable(opportunity.matchingExplanations)
  const eligible = opportunity.eligibilityStatus === 'ELIGIBLE'
  const budget = [
    formatAmount(opportunity.budgetMin),
    formatAmount(opportunity.budgetMax),
  ].filter(Boolean).join(' – ')

  return (
    <Card className="mb-5">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="min-w-0 flex-1">
          <div className="mb-2 flex flex-wrap items-center gap-2">
            <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
              eligible
                ? 'bg-green-50 text-green-700'
                : 'bg-amber-50 text-amber-700'
            }`}>
              {(opportunity.eligibilityStatus || 'NOT EVALUATED').replaceAll('_', ' ')}
            </span>
            {opportunity.rankingPosition && (
              <span className="rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700">
                Rank #{opportunity.rankingPosition}
              </span>
            )}
          </div>
          <h2 className="text-lg font-bold text-gray-900">
            {opportunity.problemTitle}
          </h2>
          <p className="mt-1 text-sm text-gray-500">
            {opportunity.domain || 'General domain'}
          </p>
        </div>

        <div className="min-w-28 rounded-xl bg-gray-50 px-4 py-3 text-center">
          <p className="text-xs font-medium text-gray-500">Match score</p>
          <p className="mt-1 text-2xl font-bold text-blue-700">
            {opportunity.overallScore == null
              ? '—'
              : Number(opportunity.overallScore).toFixed(1)}
          </p>
        </div>
      </div>

      <p className="mt-4 whitespace-pre-line text-sm leading-6 text-gray-600">
        {opportunity.problemDescription}
      </p>

      <div className="mt-4 grid gap-3 text-sm sm:grid-cols-2">
        <div className="flex items-center gap-2 text-gray-600">
          <BriefcaseBusiness size={16} />
          <span>Budget: {budget || 'Not specified'}</span>
        </div>
        <div className="flex items-center gap-2 text-gray-600">
          <CalendarDays size={16} />
          <span>Deadline: {formatDate(opportunity.deadline)}</span>
        </div>
      </div>

      <button
        type="button"
        onClick={() => setExpanded(!expanded)}
        className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-blue-700 hover:text-blue-800"
      >
        {expanded ? 'Hide match details' : 'View match details'}
        {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
      </button>

      {expanded && (
        <div className="mt-4 space-y-5 border-t border-gray-100 pt-5">
          <section>
            <h3 className="mb-3 font-semibold text-gray-900">Score breakdown</h3>
            <ScoreBreakdown opportunity={opportunity} />
          </section>

          <section>
            <h3 className="mb-2 font-semibold text-gray-900">Eligibility assessment</h3>
            {reasons.length === 0 ? (
              <p className="text-sm text-gray-500">No eligibility concerns recorded.</p>
            ) : (
              <ul className="list-disc space-y-1 pl-5 text-sm text-gray-600">
                {reasons.map((reason, index) => <li key={index}>{reason}</li>)}
              </ul>
            )}
          </section>

          <section>
            <h3 className="mb-2 font-semibold text-gray-900">Why this opportunity matches</h3>
            {explanations.length === 0 ? (
              <p className="text-sm text-gray-500">No matching explanations recorded.</p>
            ) : (
              <ul className="list-disc space-y-1 pl-5 text-sm text-gray-600">
                {explanations.map((item, index) => <li key={index}>{item}</li>)}
              </ul>
            )}
          </section>
        </div>
      )}
    </Card>
  )
}

function InvitationCard({ invitation, onRespond, responding }) {
  const [expanded, setExpanded] = useState(false)
  const pending = invitation.status === 'PENDING'
  const reasons = readable(invitation.eligibilityReasons)
  const explanations = readable(invitation.matchingExplanations)

  return (
    <Card className="mb-5">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="min-w-0 flex-1">
          <div className="mb-2 flex items-center gap-2">
            <Mail size={17} className="text-blue-600" />
            <span className="text-xs font-semibold uppercase tracking-wide text-gray-500">
              Government invitation
            </span>
          </div>
          <h2 className="text-lg font-bold text-gray-900">
            {invitation.problemTitle}
          </h2>
          <p className="mt-1 text-sm text-gray-500">
            From {invitation.startupName ? 'your startup' : 'Government department'}
          </p>
        </div>
        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
          invitation.status === 'ACCEPTED'
            ? 'bg-green-50 text-green-700'
            : invitation.status === 'DECLINED'
              ? 'bg-red-50 text-red-700'
              : 'bg-amber-50 text-amber-700'
        }`}>
          {invitation.status}
        </span>
      </div>

      {invitation.message && (
        <div className="mt-4 rounded-lg bg-gray-50 p-4">
          <p className="text-xs font-semibold uppercase text-gray-500">Message</p>
          <p className="mt-2 whitespace-pre-line text-sm text-gray-700">
            {invitation.message}
          </p>
        </div>
      )}

      <div className="mt-4 flex flex-wrap gap-4 text-sm text-gray-500">
        <span className="inline-flex items-center gap-2">
          <Clock3 size={15} /> Invited {formatDate(invitation.invitedAt)}
        </span>
        {invitation.respondedAt && (
          <span>Responded {formatDate(invitation.respondedAt)}</span>
        )}
        {invitation.overallScore != null && (
          <span>Match score: {Number(invitation.overallScore).toFixed(1)}</span>
        )}
      </div>

      <button
        type="button"
        onClick={() => setExpanded(!expanded)}
        className="mt-4 inline-flex items-center gap-2 text-sm font-semibold text-blue-700"
      >
        {expanded ? 'Hide match details' : 'View match details'}
        {expanded ? <ChevronUp size={16} /> : <ChevronDown size={16} />}
      </button>

      {expanded && (
        <div className="mt-4 space-y-4 border-t border-gray-100 pt-4">
          <ScoreBreakdown opportunity={invitation} />
          {reasons.length > 0 && (
            <div>
              <h3 className="mb-2 text-sm font-semibold text-gray-900">Eligibility</h3>
              <ul className="list-disc space-y-1 pl-5 text-sm text-gray-600">
                {reasons.map((item, index) => <li key={index}>{item}</li>)}
              </ul>
            </div>
          )}
          {explanations.length > 0 && (
            <div>
              <h3 className="mb-2 text-sm font-semibold text-gray-900">Matching explanations</h3>
              <ul className="list-disc space-y-1 pl-5 text-sm text-gray-600">
                {explanations.map((item, index) => <li key={index}>{item}</li>)}
              </ul>
            </div>
          )}
        </div>
      )}

      {invitation.status === 'ACCEPTED' && (
        <div className="mt-5 border-t border-gray-100 pt-4">
          <Link
            to="/startup/proposals"
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700"
          >
            <Send size={16} /> Submit or View Proposal
          </Link>
        </div>
      )}

      {pending && (
        <div className="mt-5 flex flex-wrap gap-3 border-t border-gray-100 pt-4">
          <button
            type="button"
            disabled={responding}
            onClick={() => onRespond(invitation.invitationId, 'ACCEPTED')}
            className="inline-flex items-center gap-2 rounded-lg bg-green-600 px-4 py-2 text-sm font-semibold text-white hover:bg-green-700 disabled:opacity-50"
          >
            <CheckCircle2 size={16} /> Accept invitation
          </button>
          <button
            type="button"
            disabled={responding}
            onClick={() => onRespond(invitation.invitationId, 'DECLINED')}
            className="inline-flex items-center gap-2 rounded-lg border border-red-200 px-4 py-2 text-sm font-semibold text-red-700 hover:bg-red-50 disabled:opacity-50"
          >
            <XCircle size={16} /> Decline
          </button>
        </div>
      )}
    </Card>
  )
}

function StartupOpportunitiesPage() {
  const [opportunities, setOpportunities] = useState([])
  const [invitations, setInvitations] = useState([])
  const [activeTab, setActiveTab] = useState('opportunities')
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [responding, setResponding] = useState(false)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [opportunitySearch, setOpportunitySearch] = useState('')
  const [eligibilityFilter, setEligibilityFilter] = useState('ALL')
  const [sortOrder, setSortOrder] = useState('HIGH_TO_LOW')
  const [invitationSearch, setInvitationSearch] = useState('')
  const [invitationStatusFilter, setInvitationStatusFilter] = useState('ALL')

  const loadData = useCallback(async (showLoader = true) => {
    if (showLoader) setLoading(true)
    else setRefreshing(true)

    setError('')
    try {
      const [opportunityResponse, invitationResponse] = await Promise.all([
        startupService.getOpportunities(),
        startupService.getInvitations(),
      ])
      setOpportunities(opportunityResponse.data || [])
      setInvitations(invitationResponse.data || [])
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to load opportunities and invitations.'
      )
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  const pendingCount = useMemo(
    () => invitations.filter((item) => item.status === 'PENDING').length,
    [invitations]
  )

  const filteredOpportunities = useMemo(() => {
    const term = opportunitySearch.trim().toLowerCase()

    return opportunities
      .filter((item) => {
        const matchesSearch =
          !term ||
          [item.problemTitle, item.problemDescription, item.domain]
            .some((value) => String(value || '').toLowerCase().includes(term))

        const matchesEligibility =
          eligibilityFilter === 'ALL' ||
          String(item.eligibilityStatus || '').toUpperCase() === eligibilityFilter

        return matchesSearch && matchesEligibility
      })
      .sort((a, b) => {
        const scoreA = Number(a.overallScore ?? -1)
        const scoreB = Number(b.overallScore ?? -1)

        return sortOrder === 'HIGH_TO_LOW'
          ? scoreB - scoreA
          : scoreA - scoreB
      })
  }, [opportunities, opportunitySearch, eligibilityFilter, sortOrder])

  const filteredInvitations = useMemo(() => {
    const term = invitationSearch.trim().toLowerCase()

    return invitations.filter((item) => {
      const matchesSearch =
        !term ||
        [item.problemTitle, item.message]
          .some((value) => String(value || '').toLowerCase().includes(term))

      const matchesStatus =
        invitationStatusFilter === 'ALL' ||
        String(item.status || '').toUpperCase() === invitationStatusFilter

      return matchesSearch && matchesStatus
    })
  }, [invitations, invitationSearch, invitationStatusFilter])

  const handleRespond = async (invitationId, status) => {
    setResponding(true)
    setError('')
    setNotice('')
    try {
      await startupService.respondToInvitation(invitationId, status)
      setNotice(`Invitation ${status.toLowerCase()} successfully.`)
      await loadData(false)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to update this invitation.'
      )
    } finally {
      setResponding(false)
    }
  }

  if (loading) {
    return <Loading message="Loading opportunities..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Opportunities & Invitations"
        description="Explore Government opportunities matched to your startup and manage invitations."
      />

      {error && (
        <ErrorMessage
          message={error}
          onClose={() => setError('')}
          className="mb-5"
        />
      )}

      {notice && (
        <div className="mb-5 flex items-center justify-between rounded-lg border border-green-200 bg-green-50 px-4 py-3 text-sm text-green-800">
          {notice}
          <button type="button" onClick={() => setNotice('')} aria-label="Dismiss">
            <XCircle size={16} />
          </button>
        </div>
      )}

      <div className="mb-6 grid gap-4 sm:grid-cols-3">
        <Card>
          <p className="text-sm text-gray-500">Matched opportunities</p>
          <p className="mt-2 text-3xl font-bold text-gray-900">{opportunities.length}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Total invitations</p>
          <p className="mt-2 text-3xl font-bold text-gray-900">{invitations.length}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Pending responses</p>
          <p className="mt-2 text-3xl font-bold text-amber-600">{pendingCount}</p>
        </Card>
      </div>

      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div className="flex gap-2 rounded-lg bg-gray-100 p-1">
          <button
            type="button"
            onClick={() => setActiveTab('opportunities')}
            className={`rounded-md px-4 py-2 text-sm font-semibold ${
              activeTab === 'opportunities'
                ? 'bg-white text-blue-700 shadow-sm'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            Opportunities ({opportunities.length})
          </button>
          <button
            type="button"
            onClick={() => setActiveTab('invitations')}
            className={`rounded-md px-4 py-2 text-sm font-semibold ${
              activeTab === 'invitations'
                ? 'bg-white text-blue-700 shadow-sm'
                : 'text-gray-600 hover:text-gray-900'
            }`}
          >
            Invitations ({invitations.length})
          </button>
        </div>

        <button
          type="button"
          onClick={() => loadData(false)}
          disabled={refreshing}
          className="inline-flex items-center gap-2 rounded-lg border border-gray-200 px-3 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50 disabled:opacity-50"
        >
          <RefreshCw size={15} className={refreshing ? 'animate-spin' : ''} />
          Refresh
        </button>
      </div>

      {activeTab === 'opportunities' ? (
        <div className="mb-5 grid gap-3 rounded-xl border border-gray-200 bg-white p-4 sm:grid-cols-3">
          <input
            type="search"
            value={opportunitySearch}
            onChange={(event) => setOpportunitySearch(event.target.value)}
            placeholder="Search opportunities..."
            aria-label="Search opportunities"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-100"
          />
          <select
            value={eligibilityFilter}
            onChange={(event) => setEligibilityFilter(event.target.value)}
            aria-label="Filter opportunities by eligibility"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="ALL">All eligibility statuses</option>
            <option value="ELIGIBLE">Eligible</option>
            <option value="INELIGIBLE">Ineligible</option>
          </select>
          <select
            value={sortOrder}
            onChange={(event) => setSortOrder(event.target.value)}
            aria-label="Sort opportunities by match score"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="HIGH_TO_LOW">Highest match score first</option>
            <option value="LOW_TO_HIGH">Lowest match score first</option>
          </select>
          <p className="text-xs text-gray-500 sm:col-span-3">
            Showing {filteredOpportunities.length} of {opportunities.length} opportunities
          </p>
        </div>
      ) : (
        <div className="mb-5 grid gap-3 rounded-xl border border-gray-200 bg-white p-4 sm:grid-cols-2">
          <input
            type="search"
            value={invitationSearch}
            onChange={(event) => setInvitationSearch(event.target.value)}
            placeholder="Search invitations..."
            aria-label="Search invitations"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:border-blue-500 focus:outline-none focus:ring-2 focus:ring-blue-100"
          />
          <select
            value={invitationStatusFilter}
            onChange={(event) => setInvitationStatusFilter(event.target.value)}
            aria-label="Filter invitations by status"
            className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="ALL">All invitation statuses</option>
            <option value="PENDING">Pending</option>
            <option value="ACCEPTED">Accepted</option>
            <option value="DECLINED">Declined</option>
          </select>
          <p className="text-xs text-gray-500 sm:col-span-2">
            Showing {filteredInvitations.length} of {invitations.length} invitations
          </p>
        </div>
      )}

      {activeTab === 'opportunities' ? (
        filteredOpportunities.length === 0 ? (
          <Card>
            <div className="py-8 text-center">
              <BriefcaseBusiness className="mx-auto text-gray-300" size={36} />
              <h2 className="mt-3 font-semibold text-gray-900">{opportunities.length === 0 ? 'No matched opportunities yet' : 'No opportunities match your filters'}</h2>
              <p className="mt-1 text-sm text-gray-500">
                {opportunities.length === 0 ? 'Opportunities will appear after Government problems are evaluated through the matching process.' : 'Try changing your search or eligibility filter.'}
              </p>
            </div>
          </Card>
        ) : (
          filteredOpportunities.map((item) => (
            <OpportunityCard key={item.matchingResultId} opportunity={item} />
          ))
        )
      ) : filteredInvitations.length === 0 ? (
        <Card>
          <div className="py-8 text-center">
            <Send className="mx-auto text-gray-300" size={36} />
            <h2 className="mt-3 font-semibold text-gray-900">{invitations.length === 0 ? 'No invitations received' : 'No invitations match your filters'}</h2>
            <p className="mt-1 text-sm text-gray-500">
              {invitations.length === 0 ? 'Government invitations will appear here when a department invites your startup.' : 'Try changing your search or invitation status filter.'}
            </p>
          </div>
        </Card>
      ) : (
        filteredInvitations.map((item) => (
          <InvitationCard
            key={item.invitationId}
            invitation={item}
            onRespond={handleRespond}
            responding={responding}
          />
        ))
      )}
    </div>
  )
}

export default StartupOpportunitiesPage