import { useCallback, useEffect, useState } from 'react'
import { RefreshCw, Search, ChevronLeft, ChevronRight } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import StatusBadge from '../../components/common/StatusBadge'
import adminService from '../../services/adminService'

function AdminAuditLogs() {
  const [logs, setLogs] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [actionType, setActionType] = useState('ALL')
  const [entityType, setEntityType] = useState('ALL')
  const [from, setFrom] = useState('')
  const [to, setTo] = useState('')
  const [page, setPage] = useState(0)
  const [pagination, setPagination] = useState({
    totalElements: 0,
    totalPages: 0,
    first: true,
    last: true,
  })

  const fetchLogs = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const params = {
        page,
        size: 20,
        ...(search.trim() ? { search: search.trim() } : {}),
        ...(actionType !== 'ALL' ? { actionType } : {}),
        ...(entityType !== 'ALL' ? { entityType } : {}),
        ...(from ? { from: new Date(`${from}T00:00:00`).toISOString() } : {}),
        ...(to ? { to: new Date(`${to}T23:59:59.999`).toISOString() } : {}),
      }

      const response = await adminService.getAuditLogs(params)
      setLogs(response.data.content || [])
      setPagination({
        totalElements: response.data.totalElements || 0,
        totalPages: response.data.totalPages || 0,
        first: response.data.first,
        last: response.data.last,
      })
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load audit logs.')
    } finally {
      setLoading(false)
    }
  }, [page, search, actionType, entityType, from, to])

  useEffect(() => {
    const timer = setTimeout(fetchLogs, 300)
    return () => clearTimeout(timer)
  }, [fetchLogs])

  const applyFilters = () => setPage(0)

  const formatDate = (value) =>
    value
      ? new Date(value).toLocaleString('en-IN', {
          dateStyle: 'medium',
          timeStyle: 'short',
        })
      : '—'

  return (
    <div className="space-y-6">
      <PageHeader
        title="Audit Logs"
        description="Review important platform activities, who performed them, and when they occurred."
        action={
          <Button variant="outline" onClick={fetchLogs}>
            <RefreshCw size={16} className="mr-2" />
            Refresh
          </Button>
        }
      />

      {error && <ErrorMessage message={error} />}

      <Card>
        <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
          <div className="relative">
            <Search size={17} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input
              value={search}
              onChange={(event) => {
                setSearch(event.target.value)
                setPage(0)
              }}
              placeholder="Search actor or description..."
              className="w-full rounded-lg border border-gray-300 py-2.5 pl-10 pr-3 text-sm outline-none focus:border-blue-500"
            />
          </div>

          <select
            value={actionType}
            onChange={(event) => {
              setActionType(event.target.value)
              setPage(0)
            }}
            className="rounded-lg border border-gray-300 bg-white px-3 py-2.5 text-sm"
          >
            <option value="ALL">All actions</option>
            <option value="USER_ACTIVATED">User activated</option>
            <option value="USER_DEACTIVATED">User deactivated</option>
            <option value="DOCUMENT_VERIFIED">Document verified</option>
            <option value="DOCUMENT_REJECTED">Document rejected</option>
            <option value="ORGANIZATION_VERIFIED">Organization verified</option>
            <option value="ORGANIZATION_REJECTED">Organization rejected</option>
            <option value="PROPOSAL_SUBMITTED">Proposal submitted</option>
            <option value="PROPOSAL_RESUBMITTED">Proposal resubmitted</option>
            <option value="PROPOSAL_ACCEPTED">Proposal accepted</option>
            <option value="PROPOSAL_REJECTED">Proposal rejected</option>
            <option value="PILOT_CREATED">Pilot created</option>
            <option value="PILOT_STATUS_CHANGED">Pilot status changed</option>
            <option value="MILESTONE_CREATED">Milestone created</option>
            <option value="MILESTONE_PROGRESS_UPDATED">Milestone updated</option>
            <option value="MILESTONE_SUBMITTED_FOR_REVIEW">Milestone submitted</option>
            <option value="KPI_CREATED">KPI created</option>
            <option value="KPI_MEASUREMENT_SUBMITTED">KPI measurement submitted</option>
          </select>

          <select
            value={entityType}
            onChange={(event) => {
              setEntityType(event.target.value)
              setPage(0)
            }}
            className="rounded-lg border border-gray-300 bg-white px-3 py-2.5 text-sm"
          >
            <option value="ALL">All entity types</option>
            <option value="USER">User</option>
            <option value="GOVERNMENT_DOCUMENT">Government document</option>
            <option value="STARTUP_DOCUMENT">Startup document</option>
            <option value="GOVERNMENT_DEPARTMENT">Government department</option>
            <option value="STARTUP">Startup</option>
            <option value="PROPOSAL">Proposal</option>
            <option value="PILOT_PROJECT">Pilot project</option>
            <option value="PILOT_MILESTONE">Pilot milestone</option>
            <option value="PILOT_KPI">Pilot KPI</option>
            <option value="PILOT_KPI_MEASUREMENT">KPI measurement</option>
          </select>

          <div>
            <label htmlFor="audit-from-date" className="mb-1 block text-xs text-gray-500">From date</label>
            <input
              type="date"
              value={from}
              max={to || undefined}
              onChange={(event) => {
                setFrom(event.target.value)
                setPage(0)
              }}
              className="w-full rounded-lg border border-gray-300 px-3 py-2.5 text-sm"
            />
          </div>

          <div>
            <label htmlFor="audit-to-date" className="mb-1 block text-xs text-gray-500">To date</label>
            <input
              type="date"
              value={to}
              min={from || undefined}
              onChange={(event) => {
                setTo(event.target.value)
                setPage(0)
              }}
              className="w-full rounded-lg border border-gray-300 px-3 py-2.5 text-sm"
            />
          </div>

          <div className="flex items-end">
            <Button
              variant="outline"
              onClick={() => {
                setSearch('')
                setActionType('ALL')
                setEntityType('ALL')
                setFrom('')
                setTo('')
                setPage(0)
              }}
            >
              Clear filters
            </Button>
          </div>
        </div>
      </Card>

      <Card>
        <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
          <h3 className="font-semibold text-gray-900">Activity history</h3>
          <span className="text-sm text-gray-500">
            {pagination.totalElements} total records
          </span>
        </div>

        {loading ? (
          <Loading message="Loading audit logs..." />
        ) : logs.length === 0 ? (
          <p className="py-10 text-center text-sm text-gray-500">
            No audit records found for the selected filters.
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[900px] text-left text-sm">
              <thead>
                <tr className="border-b bg-gray-50 text-xs uppercase text-gray-500">
                  <th className="px-4 py-3">Date & time</th>
                  <th className="px-4 py-3">Performed by</th>
                  <th className="px-4 py-3">Action</th>
                  <th className="px-4 py-3">Entity</th>
                  <th className="px-4 py-3">Description</th>
                </tr>
              </thead>
              <tbody>
                {logs.map((log) => (
                  <tr key={log.id} className="border-b last:border-0 hover:bg-gray-50">
                    <td className="whitespace-nowrap px-4 py-3 text-gray-600">
                      {formatDate(log.createdAt)}
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-medium text-gray-900">{log.actorName}</p>
                      <p className="text-xs text-gray-500">{log.actorEmail}</p>
                    </td>
                    <td className="px-4 py-3">
                      <StatusBadge status={log.actionType} />
                    </td>
                    <td className="px-4 py-3">
                      <p className="font-medium text-gray-700">{log.entityType}</p>
                      <p className="max-w-36 truncate text-xs text-gray-500" title={log.entityId}>
                        {log.entityId || '—'}
                      </p>
                    </td>
                    <td className="max-w-md whitespace-normal px-4 py-3 text-gray-600">
                      {log.description}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <div className="mt-5 flex items-center justify-between border-t pt-4">
          <p className="text-sm text-gray-500">
            Page {pagination.totalPages === 0 ? 0 : page + 1} of {pagination.totalPages}
          </p>
          <div className="flex gap-2">
            <Button
              variant="outline"
              disabled={loading || pagination.first}
              onClick={() => setPage((current) => Math.max(0, current - 1))}
            >
              <ChevronLeft size={16} className="mr-1" />
              Previous
            </Button>
            <Button
              variant="outline"
              disabled={loading || pagination.last || pagination.totalPages === 0}
              onClick={() => setPage((current) => current + 1)}
            >
              Next
              <ChevronRight size={16} className="ml-1" />
            </Button>
          </div>
        </div>
      </Card>
    </div>
  )
}

export default AdminAuditLogs