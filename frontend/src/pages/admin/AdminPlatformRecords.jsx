import { useCallback, useEffect, useMemo, useState } from 'react'
import { RefreshCw, Search } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import StatusBadge from '../../components/common/StatusBadge'
import adminService from '../../services/adminService'

const configs = {
  problems: {
    title: 'Government Problems',
    description: 'View problem statements registered by government departments.',
    fetch: adminService.getAllProblems,
    searchKeys: ['title', 'description', 'departmentName', 'domain', 'status'],
    columns: [
      { label: 'Problem', key: 'title' },
      { label: 'Department', key: 'departmentName' },
      { label: 'Domain', key: 'domain' },
      { label: 'Budget Range', render: r => `${money(r.budgetMin)} – ${money(r.budgetMax)}` },
      { label: 'Deadline', render: r => date(r.deadline) },
      { label: 'Status', key: 'status', status: true },
    ],
  },
  proposals: {
    title: 'Platform Proposals',
    description: 'View startup proposals submitted against government problems.',
    fetch: adminService.getAllProposals,
    searchKeys: ['title', 'problemTitle', 'startupName', 'status'],
    columns: [
      { label: 'Proposal', key: 'title' },
      { label: 'Government Problem', key: 'problemTitle' },
      { label: 'Startup', key: 'startupName' },
      { label: 'Requested Budget', render: r => money(r.requestedBudget) },
      { label: 'Timeline', render: r => r.estimatedTimelineWeeks ? `${r.estimatedTimelineWeeks} weeks` : '—' },
      { label: 'Status', key: 'status', status: true },
      { label: 'Submitted', render: r => date(r.submittedAt) },
    ],
  },
  pilots: {
    title: 'Pilot Projects',
    description: 'View pilot projects created from accepted startup proposals.',
    fetch: adminService.getAllPilotProjects,
    searchKeys: ['proposalTitle', 'problemTitle', 'startupName', 'status'],
    columns: [
      { label: 'Pilot / Proposal', key: 'proposalTitle' },
      { label: 'Government Problem', key: 'problemTitle' },
      { label: 'Startup', key: 'startupName' },
      { label: 'Approved Budget', render: r => money(r.approvedBudget) },
      { label: 'Start Date', render: r => date(r.startDate) },
      { label: 'Expected End', render: r => date(r.expectedEndDate) },
      { label: 'Status', key: 'status', status: true },
    ],
  },
}

function date(value) {
  return value ? new Date(value).toLocaleDateString('en-IN') : '—'
}

function money(value) {
  if (value === null || value === undefined) return '—'
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0,
  }).format(value)
}

function AdminPlatformRecords({ type }) {
  const config = configs[type]
  const [records, setRecords] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')

  const fetchRecords = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const response = await config.fetch()
      setRecords(Array.isArray(response.data) ? response.data : [])
    } catch (err) {
      setError(err.response?.data?.message || `Unable to load ${config.title.toLowerCase()}.`)
    } finally {
      setLoading(false)
    }
  }, [config])

  useEffect(() => {
    const timer = setTimeout(fetchRecords, 0)
    return () => clearTimeout(timer)
  }, [fetchRecords])

  const filtered = useMemo(() => {
    const term = search.trim().toLowerCase()
    if (!term) return records
    return records.filter(record =>
      config.searchKeys.some(key =>
        String(record[key] ?? '').toLowerCase().includes(term)
      )
    )
  }, [records, search, config])

  if (loading && records.length === 0) {
    return <Loading message={`Loading ${config.title.toLowerCase()}...`} />
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title={config.title}
        description={config.description}
        action={
          <Button variant="outline" onClick={fetchRecords}>
            <RefreshCw size={16} className="mr-2" />
            Refresh
          </Button>
        }
      />

      {error && <ErrorMessage message={error} />}

      <Card>
        <div className="mb-5 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
          <div className="relative w-full sm:max-w-md">
            <Search size={17} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder={`Search ${config.title.toLowerCase()}...`}
              className="w-full rounded-lg border border-gray-300 py-2.5 pl-10 pr-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            />
          </div>
          <p className="text-sm text-gray-500">
            Showing <strong className="text-gray-900">{filtered.length}</strong> of{' '}
            <strong className="text-gray-900">{records.length}</strong> records
          </p>
        </div>

        {loading && <Loading message="Refreshing records..." />}

        {!loading && filtered.length === 0 ? (
          <p className="py-8 text-center text-gray-500">
            {records.length === 0 ? 'No records found.' : 'No records match your search.'}
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[760px] text-left text-sm">
              <thead className="border-b bg-gray-50 text-gray-600">
                <tr>
                  {config.columns.map(column => (
                    <th key={column.label} className="whitespace-nowrap px-4 py-3 font-semibold">
                      {column.label}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {filtered.map((record, index) => (
                  <tr key={record.id || index} className="hover:bg-gray-50">
                    {config.columns.map(column => {
                      const value = column.render ? column.render(record) : record[column.key]
                      return (
                        <td key={column.label} className="max-w-xs px-4 py-4 text-gray-700">
                          {column.status && value
                            ? <StatusBadge status={value} />
                            : <span className="break-words">{value ?? '—'}</span>}
                        </td>
                      )
                    })}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  )
}

export default AdminPlatformRecords