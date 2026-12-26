import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  ArrowLeft,
  BrainCircuit,
  RefreshCw,
  Send,
  Trophy,
  Users,
  CheckCircle2,
  XCircle,
  Clock,
  ChevronDown,
  ChevronUp,
} from 'lucide-react'

import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'

function formatScore(value) {
  if (value == null) return '—'
  return `${Number(value).toFixed(2)}`
}

function readable(value) {
  if (value == null) return 'Not available'
  if (typeof value === 'string' || typeof value === 'number') return String(value)

  if (Array.isArray(value)) {
    return value.map((item) => readable(item)).join(', ')
  }

  return Object.entries(value)
    .map(([key, item]) => `${key.replace(/([A-Z])/g, ' $1')}: ${readable(item)}`)
    .join(' • ')
}

function GovernmentMatchingPage() {
  const [problems, setProblems] = useState([])
  const [selectedProblemId, setSelectedProblemId] = useState('')
  const [matches, setMatches] = useState([])
  const [invitations, setInvitations] = useState([])
  const [analysis, setAnalysis] = useState(null)

  const [loading, setLoading] = useState(true)
  const [resultsLoading, setResultsLoading] = useState(false)
  const [processing, setProcessing] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [message, setMessage] = useState(
    'Your startup has been shortlisted for this government innovation opportunity. We invite you to express your interest.'
  )

  const [sectorFilter, setSectorFilter] = useState('')
  const [technologyFilter, setTechnologyFilter] = useState('')
  const [eligibilityFilter, setEligibilityFilter] = useState('ALL')
  const [minimumScore, setMinimumScore] = useState('')

  useEffect(() => {
    let active = true

    async function loadProblems() {
      try {
        const response = await governmentService.getMyProblems()
        if (!active) return

        const items = Array.isArray(response.data) ? response.data : []
        setProblems(items)

        if (items.length > 0) {
          setSelectedProblemId(items[0].id)
        }
      } catch (err) {
        if (active) {
          setError(err.response?.data?.message || 'Unable to load problem statements.')
        }
      } finally {
        if (active) setLoading(false)
      }
    }

    loadProblems()
    return () => { active = false }
  }, [])

  useEffect(() => {
    if (!selectedProblemId) {
      setMatches([])
      setInvitations([])
      return
    }

    let active = true

    async function loadExistingResults() {
      setResultsLoading(true)
      setError('')
      setSuccess('')
      setAnalysis(null)

      try {
        const [matchResponse, invitationResponse] = await Promise.all([
          governmentService.getPhaseDMatches(selectedProblemId),
          governmentService.getInvitations(selectedProblemId),
        ])

        if (!active) return

        setMatches(Array.isArray(matchResponse.data) ? matchResponse.data : [])
        setInvitations(
          Array.isArray(invitationResponse.data) ? invitationResponse.data : []
        )
      } catch (err) {
        if (active) {
          setMatches([])
          setInvitations([])
          setError(
            err.response?.data?.message ||
            'Unable to load matching results. Run AI analysis and matching to generate results.'
          )
        }
      } finally {
        if (active) setResultsLoading(false)
      }
    }

    loadExistingResults()
    return () => { active = false }
  }, [selectedProblemId])

  const selectedProblem = problems.find(
    (problem) => problem.id === selectedProblemId
  )

  const sectors = useMemo(
    () => [...new Set(matches.map((item) => item.sector).filter(Boolean))].sort(),
    [matches]
  )

  const technologies = useMemo(
    () => [...new Set(matches.flatMap((item) => item.technologies || []))].sort(),
    [matches]
  )

  const filteredMatches = useMemo(() => {
    return matches.filter((item) => {
      if (sectorFilter && item.sector !== sectorFilter) return false

      if (
        technologyFilter &&
        !(item.technologies || []).some(
          (technology) => technology.toLowerCase() === technologyFilter.toLowerCase()
        )
      ) return false

      if (
        eligibilityFilter !== 'ALL' &&
        item.eligibilityStatus !== eligibilityFilter
      ) return false

      if (
        minimumScore !== '' &&
        Number(item.overallScore ?? 0) < Number(minimumScore)
      ) return false

      return true
    })
  }, [matches, sectorFilter, technologyFilter, eligibilityFilter, minimumScore])

  async function runAnalysisAndMatching() {
    if (!selectedProblemId) return

    setProcessing(true)
    setError('')
    setSuccess('')
    setAnalysis(null)

    try {
      const analysisResponse =
        await governmentService.analyzeProblem(selectedProblemId)

      setAnalysis(analysisResponse.data)

      await governmentService.evaluateMatches(selectedProblemId)

      const [matchResponse, invitationResponse] = await Promise.all([
        governmentService.getPhaseDMatches(selectedProblemId),
        governmentService.getInvitations(selectedProblemId),
      ])

      setMatches(Array.isArray(matchResponse.data) ? matchResponse.data : [])
      setInvitations(
        Array.isArray(invitationResponse.data) ? invitationResponse.data : []
      )
      setSuccess('AI analysis and matching evaluation completed successfully.')
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to complete AI analysis and matching. Please check the backend and try again.'
      )
    } finally {
      setProcessing(false)
    }
  }

  async function sendInvitation(match) {
    if (!selectedProblemId) return

    setError('')
    setSuccess('')

    try {
      await governmentService.inviteStartup(
        selectedProblemId,
        match.resultId,
        message.trim()
      )

      const response = await governmentService.getInvitations(selectedProblemId)
      setInvitations(Array.isArray(response.data) ? response.data : [])
      setSuccess(`Invitation sent to ${match.startupName}.`)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Unable to send an invitation to ${match.startupName}.`
      )
    }
  }

  if (loading) {
    return <Loading message="Loading matching workspace..." fullScreen />
  }

  const eligibleCount = matches.filter(
    (item) => item.eligibilityStatus === 'ELIGIBLE'
  ).length

  const pendingCount = invitations.filter(
    (item) => item.status === 'PENDING'
  ).length

  return (
    <div className="space-y-6">
      <PageHeader
        title="Startup Matching"
        description="Analyze government challenges, discover eligible startups, compare matching scores and send invitations."
        action={
          <Link
            to="/government/problems"
            className="inline-flex items-center gap-2 rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
          >
            <ArrowLeft size={16} />
            Problems
          </Link>
        }
      />

      {error && <ErrorMessage message={error} />}
      {success && (
        <div className="rounded-lg border border-green-200 bg-green-50 px-4 py-3 text-sm text-green-800">
          {success}
        </div>
      )}

      <Card
        title="Select a Government Problem"
        description="Choose a published problem statement to view or generate its matching results."
      >
        {problems.length === 0 ? (
          <div className="rounded-lg bg-gray-50 p-5 text-sm text-gray-600">
            No problem statements found.{' '}
            <Link to="/government/problems/new" className="font-medium text-blue-600">
              Create a problem statement
            </Link>{' '}
            before starting matching.
          </div>
        ) : (
          <div className="space-y-4">
            <select
              value={selectedProblemId}
              onChange={(event) => setSelectedProblemId(event.target.value)}
              className="w-full rounded-lg border border-gray-300 bg-white px-3 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            >
              {problems.map((problem) => (
                <option key={problem.id} value={problem.id}>
                  {problem.title}
                </option>
              ))}
            </select>

            {selectedProblem && (
              <div className="rounded-lg bg-gray-50 p-4">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <span className="text-sm font-semibold text-gray-800">
                    {selectedProblem.domain || 'Domain not specified'}
                  </span>
                  <span className="rounded-full bg-blue-100 px-3 py-1 text-xs font-medium text-blue-700">
                    {selectedProblem.status}
                  </span>
                </div>
                <p className="mt-2 text-sm text-gray-600">
                  {selectedProblem.description}
                </p>
              </div>
            )}

            <button
              type="button"
              onClick={runAnalysisAndMatching}
              disabled={!selectedProblemId || processing}
              className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60"
            >
              {processing ? (
                <RefreshCw size={17} className="animate-spin" />
              ) : (
                <BrainCircuit size={18} />
              )}
              {processing ? 'Analyzing and evaluating...' : 'Run AI Analysis & Matching'}
            </button>
            <p className="text-xs text-gray-500">
              This runs the existing AI analysis first, saves its results, and then runs Phase D eligibility and matching evaluation.
            </p>
          </div>
        )}
      </Card>

      {analysis && (
        <Card
          title="AI Problem Analysis"
          description="Structured information extracted from the selected government problem."
        >
          <div className="grid gap-4 sm:grid-cols-2">
            {[
              ['Analyzed Domain', analysis.domain],
              ['Keywords', analysis.keywords],
              ['Required Technologies', analysis.requiredTechnologies],
              ['Expected Outcomes', analysis.expectedOutcomes],
              ['Technical Requirements', analysis.technicalRequirements],
            ].map(([label, value]) => (
              <div key={label} className="rounded-lg border border-gray-200 p-4">
                <p className="text-xs font-semibold uppercase tracking-wide text-gray-500">
                  {label}
                </p>
                <p className="mt-2 text-sm text-gray-800">{readable(value)}</p>
              </div>
            ))}
          </div>
        </Card>
      )}

      <div className="grid gap-4 sm:grid-cols-3">
        <Card>
          <div className="flex items-center gap-3">
            <div className="rounded-lg bg-blue-50 p-3 text-blue-600">
              <Users size={21} />
            </div>
            <div>
              <p className="text-sm text-gray-500">Total Matches</p>
              <p className="text-2xl font-bold text-gray-900">{matches.length}</p>
            </div>
          </div>
        </Card>

        <Card>
          <div className="flex items-center gap-3">
            <div className="rounded-lg bg-green-50 p-3 text-green-600">
              <CheckCircle2 size={21} />
            </div>
            <div>
              <p className="text-sm text-gray-500">Eligible Startups</p>
              <p className="text-2xl font-bold text-gray-900">{eligibleCount}</p>
            </div>
          </div>
        </Card>

        <Card>
          <div className="flex items-center gap-3">
            <div className="rounded-lg bg-amber-50 p-3 text-amber-600">
              <Clock size={21} />
            </div>
            <div>
              <p className="text-sm text-gray-500">Pending Invitations</p>
              <p className="text-2xl font-bold text-gray-900">{pendingCount}</p>
            </div>
          </div>
        </Card>
      </div>

      <Card
        title="Filter Matching Startups"
        description="Narrow results by startup sector, registered technologies, eligibility and overall score."
      >
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          <select
            value={sectorFilter}
            onChange={(event) => setSectorFilter(event.target.value)}
            className="rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="">All industries</option>
            {sectors.map((sector) => (
              <option key={sector} value={sector}>{sector}</option>
            ))}
          </select>

          <select
            value={technologyFilter}
            onChange={(event) => setTechnologyFilter(event.target.value)}
            className="rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="">All technologies</option>
            {technologies.map((technology) => (
              <option key={technology} value={technology}>{technology}</option>
            ))}
          </select>

          <select
            value={eligibilityFilter}
            onChange={(event) => setEligibilityFilter(event.target.value)}
            className="rounded-lg border border-gray-300 px-3 py-2 text-sm"
          >
            <option value="ALL">All eligibility statuses</option>
            <option value="ELIGIBLE">Eligible</option>
            <option value="INELIGIBLE">Ineligible</option>
          </select>

          <input
            type="number"
            min="0"
            max="100"
            step="0.01"
            placeholder="Minimum score (0–100)"
            value={minimumScore}
            onChange={(event) => setMinimumScore(event.target.value)}
            className="rounded-lg border border-gray-300 px-3 py-2 text-sm"
          />
        </div>
        <button
          type="button"
          onClick={() => {
            setSectorFilter('')
            setTechnologyFilter('')
            setEligibilityFilter('ALL')
            setMinimumScore('')
          }}
          className="mt-3 text-sm font-medium text-blue-600 hover:text-blue-700"
        >
          Clear filters
        </button>
      </Card>

      <Card
        title="Ranked Startup Matches"
        description="Rankings and score breakdowns are based on the persisted Phase D evaluation."
      >
        {resultsLoading ? (
          <Loading message="Loading matching results..." />
        ) : filteredMatches.length === 0 ? (
          <div className="rounded-lg bg-gray-50 p-6 text-center">
            <p className="font-medium text-gray-800">No matching results to display</p>
            <p className="mt-1 text-sm text-gray-500">
              Run AI Analysis & Matching, or adjust your filters.
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {filteredMatches.map((match) => (
              <MatchCard
                key={match.resultId}
                match={match}
                invitation={invitations.find(
                  (item) => item.startupId === match.startupId
                )}
                message={message}
                onInvite={sendInvitation}
              />
            ))}
          </div>
        )}

        {filteredMatches.length > 0 && (
          <p className="mt-4 text-xs text-gray-500">
            Showing {filteredMatches.length} of {matches.length} matching startups.
          </p>
        )}
      </Card>

      <Card title="Invitation Message" description="This message is sent with each new startup invitation.">
        <textarea
          value={message}
          onChange={(event) => setMessage(event.target.value)}
          rows={3}
          maxLength={2000}
          className="w-full rounded-lg border border-gray-300 px-3 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
          placeholder="Write an invitation message..."
        />
      </Card>

      <Card title="Sent Invitations" description="Track invitation responses from startups.">
        {invitations.length === 0 ? (
          <p className="text-sm text-gray-500">No invitations sent for this problem yet.</p>
        ) : (
          <div className="divide-y divide-gray-100">
            {invitations.map((invitation) => (
              <div
                key={invitation.invitationId}
                className="flex flex-wrap items-center justify-between gap-3 py-3"
              >
                <div>
                  <p className="text-sm font-semibold text-gray-800">
                    {invitation.startupName}
                  </p>
                  <p className="text-xs text-gray-500">
                    Invited {invitation.invitedAt
                      ? new Date(invitation.invitedAt).toLocaleString('en-IN')
                      : '—'}
                  </p>
                </div>
                <span className={`rounded-full px-3 py-1 text-xs font-semibold ${
                  invitation.status === 'ACCEPTED'
                    ? 'bg-green-100 text-green-700'
                    : invitation.status === 'DECLINED'
                      ? 'bg-red-100 text-red-700'
                      : 'bg-amber-100 text-amber-700'
                }`}>
                  {invitation.status}
                </span>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  )
}

function MatchCard({ match, invitation, message, onInvite }) {
  const [expanded, setExpanded] = useState(false)
  const [sending, setSending] = useState(false)

  const eligible = match.eligibilityStatus === 'ELIGIBLE'

  async function handleInvite() {
    setSending(true)
    try {
      await onInvite(match)
    } finally {
      setSending(false)
    }
  }

  const scoreItems = [
    ['Semantic', match.semanticScore],
    ['Technology', match.technologyScore],
    ['Domain', match.domainScore],
    ['Experience', match.experienceScore],
    ['Budget', match.budgetScore],
    ['Other', match.otherScore],
  ]

  return (
    <div className="rounded-xl border border-gray-200 p-4">
      <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-2">
            <span className="inline-flex items-center gap-1 rounded-full bg-blue-50 px-2.5 py-1 text-xs font-bold text-blue-700">
              <Trophy size={13} />
              Rank #{match.rankingPosition ?? '—'}
            </span>
            <span className={`rounded-full px-2.5 py-1 text-xs font-semibold ${
              eligible ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
            }`}>
              {match.eligibilityStatus}
            </span>
          </div>

          <h3 className="mt-3 text-lg font-semibold text-gray-900">
            {match.startupName}
          </h3>
          <p className="mt-1 text-sm text-gray-500">
            {match.sector || 'Sector not specified'}
          </p>

          <div className="mt-3 flex flex-wrap gap-2">
            {(match.technologies || []).map((technology) => (
              <span
                key={technology}
                className="rounded-md bg-gray-100 px-2.5 py-1 text-xs text-gray-700"
              >
                {technology}
              </span>
            ))}
            {(match.technologies || []).length === 0 && (
              <span className="text-xs text-gray-400">No technologies registered</span>
            )}
          </div>
        </div>

        <div className="shrink-0 sm:text-right">
          <p className="text-xs text-gray-500">Overall Matching Score</p>
          <p className="text-3xl font-bold text-blue-700">
            {formatScore(match.overallScore)}
          </p>
          {eligible && !invitation && (
            <button
              type="button"
              onClick={handleInvite}
              disabled={sending || !message.trim()}
              className="mt-3 inline-flex items-center justify-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              <Send size={15} />
              {sending ? 'Sending...' : 'Invite Startup'}
            </button>
          )}
          {invitation && (
            <span className="mt-3 inline-block rounded-full bg-gray-100 px-3 py-1 text-xs font-semibold text-gray-700">
              Invitation: {invitation.status}
            </span>
          )}
          {!eligible && (
            <p className="mt-3 text-xs text-gray-500">Not eligible for invitation</p>
          )}
        </div>
      </div>

      <button
        type="button"
        onClick={() => setExpanded(!expanded)}
        className="mt-4 flex w-full items-center justify-between border-t border-gray-100 pt-3 text-sm font-medium text-blue-700"
      >
        View score breakdown and explanations
        {expanded ? <ChevronUp size={17} /> : <ChevronDown size={17} />}
      </button>

      {expanded && (
        <div className="mt-4 space-y-4">
          <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
            {scoreItems.map(([label, value]) => (
              <div key={label} className="rounded-lg bg-gray-50 p-3">
                <p className="text-xs text-gray-500">{label} Score</p>
                <p className="mt-1 text-lg font-semibold text-gray-900">
                  {formatScore(value)}
                </p>
              </div>
            ))}
          </div>

          <div>
            <p className="mb-1 text-sm font-semibold text-gray-800">Eligibility Reasons</p>
            <p className="rounded-lg bg-gray-50 p-3 text-sm text-gray-600">
              {readable(match.eligibilityReasons)}
            </p>
          </div>

          <div>
            <p className="mb-1 text-sm font-semibold text-gray-800">Matching Explanations</p>
            <p className="rounded-lg bg-gray-50 p-3 text-sm text-gray-600">
              {readable(match.matchingExplanations)}
            </p>
          </div>
        </div>
      )}
    </div>
  )
}

export default GovernmentMatchingPage