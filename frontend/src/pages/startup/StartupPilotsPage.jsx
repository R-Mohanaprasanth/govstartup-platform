import PilotMilestones from '../../components/pilots/PilotMilestones';
import PilotKpis from '../../components/pilots/PilotKpis';
import { useCallback, useEffect, useState } from 'react'
import { History, RefreshCw, Rocket } from 'lucide-react'
import startupService from '../../services/startupService'
import PageHeader from '../../components/common/PageHeader'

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

function StartupPilotsPage() {
  const [pilots, setPilots] = useState([])
  const [history, setHistory] = useState({})
  const [historyOpen, setHistoryOpen] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sortOrder, setSortOrder] = useState('NEWEST')

  const loadPilots = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await startupService.getPilots()
      setPilots(result.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load your pilot projects.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadPilots()
  }, [loadPilots])

  const filteredPilots = pilots
    .filter((pilot) => {
      const term = search.trim().toLowerCase()
      const matchesSearch =
        !term ||
        [pilot.proposalTitle, pilot.problemTitle]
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

  const toggleHistory = async (pilotId) => {
    const opening = !historyOpen[pilotId]
    setHistoryOpen((current) => ({ ...current, [pilotId]: opening }))
    if (!opening) return

    try {
      const result = await startupService.getPilotHistory(pilotId)
      setHistory((current) => ({ ...current, [pilotId]: result.data || [] }))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load pilot status history.')
    }
  }

  return (
    <div className="mx-auto max-w-6xl space-y-6">
      <PageHeader
        title="My Pilot Projects"
        description="Track the government pilot projects associated with your accepted proposals."
      />

      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}

      <div className="flex items-center justify-between">
        <p className="text-sm text-gray-500">
          {pilots.length} pilot project{pilots.length === 1 ? '' : 's'}
        </p>
        <button
          type="button"
          onClick={loadPilots}
          disabled={loading}
          className="flex items-center gap-2 rounded-lg border border-gray-300 px-3 py-2 text-sm text-gray-700 hover:bg-gray-50"
        >
          <RefreshCw size={15} />
          Refresh
        </button>
      </div>

      {!loading && pilots.length > 0 && (
        <div className="grid gap-3 rounded-xl border border-gray-200 bg-white p-4 sm:grid-cols-3">
          <input
            type="search"
            aria-label="Search pilot projects"
            placeholder="Search proposal or problem..."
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
        <div className="rounded-xl border border-gray-200 bg-white p-8 text-center text-sm text-gray-500">
          Loading your pilot projects...
        </div>
      ) : pilots.length === 0 ? (
        <div className="rounded-xl border border-gray-200 bg-white p-10 text-center">
          <Rocket className="mx-auto text-gray-300" size={38} />
          <h2 className="mt-3 font-semibold text-gray-900">No pilot projects yet</h2>
          <p className="mt-1 text-sm text-gray-500">
            When a government department creates a pilot from your accepted proposal, it will appear here.
          </p>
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
          {filteredPilots.map((pilot) => (
            <article key={pilot.id} className="rounded-xl border border-gray-200 bg-white p-5">
              <div className="flex flex-wrap items-start justify-between gap-3">
                <div>
                  <h2 className="text-lg font-bold text-gray-900">{pilot.proposalTitle}</h2>
                  <p className="mt-1 text-sm text-gray-600">Problem: {pilot.problemTitle}</p>
                </div>
                <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyle[pilot.status] || statusStyle.NOT_STARTED}`}>
                  {(pilot.status || '').replaceAll('_', ' ')}
                </span>
              </div>

              <div className="mt-4">
                <h3 className="text-sm font-semibold text-gray-800">Project objectives</h3>
                <p className="mt-1 whitespace-pre-line text-sm leading-6 text-gray-600">
                  {pilot.projectObjectives}
                </p>
              </div>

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

              {pilot.actualEndDate && (
                <p className="mt-3 text-sm text-green-700">
                  Completed on: {formatDate(pilot.actualEndDate)}
                </p>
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
            
            <PilotMilestones pilot={pilot} role="STARTUP" />
            <PilotKpis pilot={pilot} role="STARTUP" />
        </article>
          ))}
        </div>
      )}
    </div>
  )
}

export default StartupPilotsPage