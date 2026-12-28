import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Plus, CalendarDays, Wallet, ClipboardList } from 'lucide-react'

import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import EmptyState from '../../components/common/EmptyState'
import StatusBadge from '../../components/common/StatusBadge'

function formatBudget(min, max) {
  const format = (value) =>
    `₹${Number(value).toLocaleString('en-IN')}`

  if (min == null && max == null) return 'Not specified'
  if (min == null) return `Up to ${format(max)}`
  if (max == null) return `From ${format(min)}`

  return `${format(min)} – ${format(max)}`
}

function GovernmentProblemsPage() {
  const [problems, setProblems] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const filteredProblems = problems.filter((problem) => {
    const term = search.trim().toLowerCase()

    const matchesSearch =
      !term ||
      [problem.title, problem.description, problem.domain]
        .some((value) => String(value || '').toLowerCase().includes(term))

    const matchesStatus =
      statusFilter === 'ALL' ||
      String(problem.status || '').toUpperCase() === statusFilter

    return matchesSearch && matchesStatus
  })

  useEffect(() => {
    let isMounted = true

    async function loadProblems() {
      try {
        const response = await governmentService.getMyProblems()

        if (isMounted) {
          setProblems(
            Array.isArray(response.data) ? response.data : []
          )
        }
      } catch (err) {
        if (isMounted) {
          setError(
            err.response?.data?.message ||
            'Unable to load problem statements.'
          )
        }
      } finally {
        if (isMounted) setLoading(false)
      }
    }

    loadProblems()

    return () => {
      isMounted = false
    }
  }, [])

  if (loading) {
    return <Loading message="Loading problem statements..." fullScreen />
  }

  return (
    <div>
      <PageHeader
        title="Problem Statements"
        description="Manage challenges published by your department."
        action={
          <Link to="/government/problems/new">
            <Button>
              <Plus size={17} />
              Create Problem
            </Button>
          </Link>
        }
      />

      {error && <ErrorMessage message={error} />}

      {!error && problems.length > 0 && (
        <Card className="mb-5">
          <div className="grid gap-3 sm:grid-cols-2">
            <input
              type="search"
              aria-label="Search problem statements"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search title, description or domain..."
              className="w-full rounded-lg border border-gray-300 px-3 py-2.5 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            />

            <select
              aria-label="Filter problem statements by status"
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-500"
            >
              <option value="ALL">All statuses</option>
              <option value="OPEN">Open</option>
              <option value="CLOSED">Closed</option>
            </select>
          </div>

          <div className="mt-3 flex flex-wrap items-center justify-between gap-2 text-sm text-gray-500">
            <p>
              Showing <strong className="text-gray-900">{filteredProblems.length}</strong> of{' '}
              <strong className="text-gray-900">{problems.length}</strong> problems
            </p>

            {(search || statusFilter !== 'ALL') && (
              <button
                type="button"
                onClick={() => {
                  setSearch('')
                  setStatusFilter('ALL')
                }}
                className="font-medium text-blue-600 hover:text-blue-800"
              >
                Clear filters
              </button>
            )}
          </div>
        </Card>
      )}

      {!error && problems.length === 0 ? (
        <Card>
          <EmptyState
            title="No problem statements found"
            description="Your department has not published any challenges yet. Create your first problem statement to get started."
            action={
              <Link to="/government/problems/new">
                <Button>
                  <Plus size={17} />
                  Create Problem
                </Button>
              </Link>
            }
          />
        </Card>
      ) : (
        <div className="space-y-4">
          {filteredProblems.map((problem) => (
            <Card key={problem.id}>
              <div className="flex flex-col justify-between gap-4 sm:flex-row sm:items-start">
                <div className="min-w-0 flex-1">
                  <div className="mb-2 flex flex-wrap items-center gap-3">
                    <h2 className="text-lg font-semibold text-gray-900">
                      {problem.title}
                    </h2>
                    <StatusBadge status={problem.status} />
                  </div>

                  <p className="text-sm text-gray-600">
                    {problem.description}
                  </p>

                  <div className="mt-4 flex flex-wrap gap-x-6 gap-y-3 text-sm text-gray-500">
                    <span className="inline-flex items-center gap-2">
                      <ClipboardList size={16} />
                      {problem.domain}
                    </span>

                    <span className="inline-flex items-center gap-2">
                      <Wallet size={16} />
                      {formatBudget(
                        problem.budgetMin,
                        problem.budgetMax
                      )}
                    </span>

                    <span className="inline-flex items-center gap-2">
                      <CalendarDays size={16} />
                      {problem.deadline
                        ? new Date(
                            `${problem.deadline}T00:00:00`
                          ).toLocaleDateString('en-IN')
                        : 'No deadline'}
                    </span>
                  </div>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}

      {!error && problems.length > 0 && filteredProblems.length === 0 && (
        <Card>
          <EmptyState
            title="No matching problem statements"
            description="Try changing your search term or clearing the selected filters."
            action={
              <Button
                variant="outline"
                onClick={() => {
                  setSearch('')
                  setStatusFilter('ALL')
                }}
              >
                Clear filters
              </Button>
            }
          />
        </Card>
      )}

      <div className="mt-6">
        <Link
          to="/government/dashboard"
          className="text-sm font-medium text-blue-600 hover:text-blue-700"
        >
          Back to Dashboard
        </Link>
      </div>
    </div>
  )
}

export default GovernmentProblemsPage
