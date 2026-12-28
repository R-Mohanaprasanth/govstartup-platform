import PilotMilestones from '../../components/pilots/PilotMilestones';
import PilotKpis from '../../components/pilots/PilotKpis';
import { useCallback, useEffect, useState } from 'react'
import { RefreshCw, Rocket, History } from 'lucide-react'
import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'

const statusOptions = {
  NOT_STARTED: ['PLANNING', 'IN_PROGRESS', 'CANCELLED'],
  PLANNING: ['IN_PROGRESS', 'ON_HOLD', 'CANCELLED'],
  IN_PROGRESS: ['ON_HOLD', 'COMPLETED', 'CANCELLED'],
  ON_HOLD: ['IN_PROGRESS', 'CANCELLED'],
  COMPLETED: [],
  CANCELLED: [],
}

const statusStyle = {
  NOT_STARTED: 'bg-gray-100 text-gray-700',
  PLANNING: 'bg-blue-100 text-blue-700',
  IN_PROGRESS: 'bg-indigo-100 text-indigo-700',
  ON_HOLD: 'bg-amber-100 text-amber-700',
  COMPLETED: 'bg-green-100 text-green-700',
  CANCELLED: 'bg-red-100 text-red-700',
}

function formatDate(value) {
  if (!value) return 'Not available'
  return new Date(value).toLocaleDateString()
}

function GovernmentPilotsPage() {
  const [proposals, setProposals] = useState([])
  const [pilots, setPilots] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [workingPilot, setWorkingPilot] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sortOrder, setSortOrder] = useState('NEWEST')
  const [selectedProposal, setSelectedProposal] = useState('')
  const [history, setHistory] = useState({})
  const [historyOpen, setHistoryOpen] = useState({})
  const [statusValues, setStatusValues] = useState({})
  const [comments, setComments] = useState({})
  const [form, setForm] = useState({
    projectObjectives: '',
    approvedBudget: '',
    startDate: '',
    expectedEndDate: '',
  })

  const loadData = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const [proposalResult, pilotResult] = await Promise.all([
        governmentService.getProposals(),
        governmentService.getPilots(),
      ])
      setProposals(proposalResult.data || [])
      setPilots(pilotResult.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load pilot projects.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  const existingProposalIds = new Set(pilots.map((pilot) => pilot.proposalId))
  const eligibleProposals = proposals.filter(
    (proposal) =>
      proposal.status === 'ACCEPTED' && !existingProposalIds.has(proposal.id)
  )

  const filteredPilots = pilots
    .filter((pilot) => {
      const term = search.trim().toLowerCase()
      const matchesSearch =
        !term ||
        [pilot.proposalTitle, pilot.problemTitle, pilot.startupName]
          .some((value) => String(value || '').toLowerCase().includes(term))
      const matchesStatus =
        statusFilter === 'ALL' ||
        String(pilot.status || '').toUpperCase() === statusFilter
      return matchesSearch && matchesStatus
    })
    .sort((a, b) => {
      const dateA = new Date(a.startDate || 0).getTime()
      const dateB = new Date(b.startDate || 0).getTime()
      return sortOrder === 'NEWEST' ? dateB - dateA : dateA - dateB
    })

  const createPilot = async (event) => {
    event.preventDefault()
    setError('')
    setNotice('')

    if (!selectedProposal) {
      setError('Select an accepted proposal first.')
      return
    }

    if (form.approvedBudget === '' || !Number.isFinite(Number(form.approvedBudget)) || Number(form.approvedBudget) < 0) {
      setError('Enter a valid approved budget.')
      return
    }

    if (form.expectedEndDate < form.startDate) {
      setError('Expected end date cannot be before the start date.')
      return
    }

    setSaving(true)
    try {
      await governmentService.createPilot(selectedProposal, {
        ...form,
        approvedBudget: Number(form.approvedBudget),
      })
      setNotice('Pilot project created successfully.')
      setSelectedProposal('')
      setForm({
        projectObjectives: '',
        approvedBudget: '',
        startDate: '',
        expectedEndDate: '',
      })
      await loadData()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create pilot project.')
    } finally {
      setSaving(false)
    }
  }

  const updateStatus = async (pilot) => {
    const nextStatus = statusValues[pilot.id]
    if (!nextStatus) return

    setError('')
    setNotice('')
    setWorkingPilot(pilot.id)

    try {
      await governmentService.updatePilotStatus(pilot.id, {
        status: nextStatus,
        comments: comments[pilot.id] || '',
      })
      setNotice('Pilot project status updated.')
      setStatusValues((current) => ({ ...current, [pilot.id]: '' }))
      setComments((current) => ({ ...current, [pilot.id]: '' }))
      await loadData()
      if (historyOpen[pilot.id]) await loadHistory(pilot.id)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update pilot status.')
    } finally {
      setWorkingPilot('')
    }
  }

  const loadHistory = async (pilotId) => {
    try {
      const result = await governmentService.getPilotHistory(pilotId)
      setHistory((current) => ({ ...current, [pilotId]: result.data || [] }))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load status history.')
    }
  }

  const toggleHistory = async (pilotId) => {
    const opening = !historyOpen[pilotId]
    setHistoryOpen((current) => ({ ...current, [pilotId]: opening }))
    if (opening) await loadHistory(pilotId)
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <PageHeader
        title="Pilot Projects"
        description="Create and manage pilot projects from accepted startup proposals."
      />

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}
      {notice && (
        <div className="rounded-lg border border-green-200 bg-green-50 p-3 text-sm text-green-700">
          {notice}
        </div>
      )}

      <section className="rounded-xl border border-gray-200 bg-white p-5">
        <div className="mb-4 flex items-center gap-2">
          <Rocket className="text-blue-600" size={21} />
          <h2 className="text-lg font-semibold text-gray-900">Create Pilot Project</h2>
        </div>

        <p className="mb-4 text-sm text-gray-500">
          Only accepted proposals that do not already have a pilot project are eligible.
        </p>

        {eligibleProposals.length === 0 ? (
          <p className="rounded-lg bg-gray-50 p-4 text-sm text-gray-600">
            No eligible accepted proposals are currently available.
          </p>
        ) : (
          <form onSubmit={createPilot} className="space-y-4">
            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">
                Accepted proposal
              </label>
              <select
                required
                value={selectedProposal}
                onChange={(event) => setSelectedProposal(event.target.value)}
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
              >
                <option value="">Select proposal</option>
                {eligibleProposals.map((proposal) => (
                  <option key={proposal.id} value={proposal.id}>
                    {proposal.title} — {proposal.startupName}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="mb-1 block text-sm font-medium text-gray-700">
                Project objectives
              </label>
              <textarea
                required
                rows={3}
                maxLength={10000}
                value={form.projectObjectives}
                onChange={(event) =>
                  setForm({ ...form, projectObjectives: event.target.value })
                }
                placeholder="Describe the objectives and expected outcomes of this pilot."
                className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
              />
            </div>

            <div className="grid gap-4 md:grid-cols-3">
              <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">
                  Approved budget
                </label>
                <input
                  required
                  type="number"
                  min="0"
                  step="0.01"
                  value={form.approvedBudget}
                  onChange={(event) =>
                    setForm({ ...form, approvedBudget: event.target.value })
                  }
                  className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">
                  Start date
                </label>
                <input
                  required
                  type="date"
                  min={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)}
                  value={form.startDate}
                  onChange={(event) =>
                    setForm({ ...form, startDate: event.target.value })
                  }
                  className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
                />
              </div>
              <div>
                <label className="mb-1 block text-sm font-medium text-gray-700">
                  Expected end date
                </label>
                <input
                  required
                  type="date"
                  min={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)}
                  min={form.startDate || undefined}
                  value={form.expectedEndDate}
                  onChange={(event) =>
                    setForm({ ...form, expectedEndDate: event.target.value })
                  }
                  className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
                />
              </div>
            </div>

            <button
              type="submit"
              disabled={saving}
              className="rounded-lg bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
            >
              {saving ? 'Creating...' : 'Create Pilot Project'}
            </button>
          </form>
        )}
      </section>

      <section>
        <div className="mb-4 flex items-center justify-between">
          <h2 className="text-lg font-semibold text-gray-900">
            Department Pilot Projects ({pilots.length})
          </h2>
          <button
            type="button"
            onClick={loadData}
            disabled={loading}
            className="flex items-center gap-2 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50"
          >
            <RefreshCw size={15} />
            Refresh
          </button>
        </div>

        {!loading && pilots.length > 0 && (
          <div className="mb-4 grid gap-3 rounded-xl border border-gray-200 bg-white p-4 sm:grid-cols-3">
            <input
              type="search"
              aria-label="Search pilot projects"
              placeholder="Search proposal, problem, or startup..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            />
            <select
              aria-label="Filter pilot projects by status"
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="ALL">All statuses</option>
              {Object.keys(statusStyle).map((status) => (
                <option key={status} value={status}>{status.replaceAll('_', ' ')}</option>
              ))}
            </select>
            <select
              aria-label="Sort pilot projects by start date"
              value={sortOrder}
              onChange={(event) => setSortOrder(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="NEWEST">Newest start date</option>
              <option value="OLDEST">Oldest start date</option>
            </select>
            <p className="text-sm text-gray-500 sm:col-span-3">
              Showing {filteredPilots.length} of {pilots.length} pilot projects
            </p>
          </div>
        )}

        {loading ? (
          <p className="rounded-lg bg-white p-6 text-sm text-gray-500">Loading pilot projects...</p>
        ) : pilots.length === 0 ? (
          <div className="rounded-xl border border-gray-200 bg-white p-8 text-center text-sm text-gray-500">
            No pilot projects have been created yet.
          </div>
        ) : filteredPilots.length === 0 ? (
          <div className="rounded-xl border border-gray-200 bg-white p-8 text-center">
            <p className="text-sm text-gray-600">No pilot projects match your search or filters.</p>
            <button
              type="button"
              onClick={() => {
                setSearch('')
                setStatusFilter('ALL')
                setSortOrder('NEWEST')
              }}
              className="mt-3 rounded-lg border border-gray-300 px-4 py-2 text-sm font-medium text-gray-700 hover:bg-gray-50"
            >
              Clear filters
            </button>
          </div>
        ) : (
          <div className="space-y-4">
            {filteredPilots.map((pilot) => {
              const allowedStatuses = statusOptions[pilot.status] || []
              return (
                <article key={pilot.id} className="rounded-xl border border-gray-200 bg-white p-5">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <h3 className="font-semibold text-gray-900">{pilot.proposalTitle}</h3>
                      <p className="mt-1 text-sm text-gray-600">{pilot.problemTitle}</p>
                      <p className="mt-1 text-sm text-gray-500">Startup: {pilot.startupName}</p>
                    </div>
                    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyle[pilot.status] || statusStyle.NOT_STARTED}`}>
                      {(pilot.status || '').replaceAll('_', ' ')}
                    </span>
                  </div>

                  <p className="mt-4 whitespace-pre-line text-sm text-gray-700">
                    {pilot.projectObjectives}
                  </p>

                  <div className="mt-4 grid gap-3 text-sm sm:grid-cols-3">
                    <div>
                      <p className="text-gray-500">Approved budget</p>
                      <p className="font-semibold text-gray-900">
                        {Number(pilot.approvedBudget).toLocaleString()}
                      </p>
                    </div>
                    <div>
                      <p className="text-gray-500">Start date</p>
                      <p className="font-medium text-gray-900">{formatDate(pilot.startDate)}</p>
                    </div>
                    <div>
                      <p className="text-gray-500">Expected end</p>
                      <p className="font-medium text-gray-900">{formatDate(pilot.expectedEndDate)}</p>
                    </div>
                  </div>

                  {allowedStatuses.length > 0 && (
                    <div className="mt-5 rounded-lg bg-gray-50 p-4">
                      <h4 className="mb-3 text-sm font-semibold text-gray-800">Update project status</h4>
                      <div className="grid gap-3 md:grid-cols-2">
                        <select
                          value={statusValues[pilot.id] || ''}
                          onChange={(event) =>
                            setStatusValues((current) => ({
                              ...current,
                              [pilot.id]: event.target.value,
                            }))
                          }
                          className="rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                        >
                          <option value="">Select new status</option>
                          {allowedStatuses.map((status) => (
                            <option key={status} value={status}>
                              {status.replaceAll('_', ' ')}
                            </option>
                          ))}
                        </select>
                        <input
                          value={comments[pilot.id] || ''}
                          onChange={(event) =>
                            setComments((current) => ({
                              ...current,
                              [pilot.id]: event.target.value,
                            }))
                          }
                          placeholder="Status update comments (optional)"
                          className="rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                        />
                      </div>
                      <button
                        type="button"
                        disabled={!statusValues[pilot.id] || workingPilot === pilot.id}
                        onClick={() => updateStatus(pilot)}
                        className="mt-3 rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
                      >
                        {workingPilot === pilot.id ? 'Updating...' : 'Update Status'}
                      </button>
                    </div>
                  )}

                  <div className="mt-4 border-t border-gray-100 pt-3">
                    <button
                      type="button"
                      onClick={() => toggleHistory(pilot.id)}
                      className="flex items-center gap-2 text-sm font-medium text-blue-700 hover:text-blue-800"
                    >
                      <History size={16} />
                      {historyOpen[pilot.id] ? 'Hide status history' : 'View status history'}
                    </button>

                    {historyOpen[pilot.id] && (
                      <div className="mt-3 space-y-3">
                        {(history[pilot.id] || []).length === 0 ? (
                          <p className="text-sm text-gray-500">No status history available.</p>
                        ) : (
                          history[pilot.id].map((entry) => (
                            <div key={entry.id} className="border-l-2 border-blue-200 pl-3">
                              <p className="text-sm font-semibold text-gray-800">
                                {entry.previousStatus || 'Created'} → {entry.newStatus}
                              </p>
                              <p className="text-xs text-gray-500">
                                {entry.changedBy} · {formatDate(entry.createdAt)}
                              </p>
                              {entry.comments && (
                                <p className="mt-1 text-sm text-gray-600">{entry.comments}</p>
                              )}
                            </div>
                          ))
                        )}
                      </div>
                    )}
                  </div>
                
            <PilotMilestones pilot={pilot} role="GOVERNMENT" />
            <PilotKpis pilot={pilot} role="GOVERNMENT" />
        </article>
              )
            })}
          </div>
        )}
      </section>
    </div>
  )
}

export default GovernmentPilotsPage