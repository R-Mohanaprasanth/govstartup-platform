import { useCallback, useEffect, useState } from 'react'
import {
  Users, Building2, Rocket, ShieldCheck,
  ClipboardList, FileCheck, Flag, BarChart3, RefreshCw
} from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import adminService from '../../services/adminService'

function StatusDistribution({ title, data = {} }) {
  const entries = Object.entries(data)
    .map(([status, count]) => [status, Number(count) || 0])
    .sort((a, b) => b[1] - a[1])
  const total = entries.reduce((sum, [, count]) => sum + count, 0)

  return (
    <Card title={title}>
      {entries.length > 0 && (
        <p className="mb-4 text-sm text-gray-500">
          Total records: <span className="font-semibold text-gray-900">{total.toLocaleString()}</span>
        </p>
      )}
      {entries.length === 0 ? (
        <p className="text-sm text-gray-500">No records available.</p>
      ) : (
        <div className="space-y-4">
          {entries.map(([status, count]) => {
            const percentage = total > 0 ? (count / total) * 100 : 0

            return (
              <div key={status}>
                <div className="mb-1 flex items-center justify-between gap-3">
                  <span className="text-sm font-medium text-gray-700">
                    {status.replaceAll('_', ' ')}
                  </span>
                  <span className="text-sm font-semibold text-gray-900">
                    {count.toLocaleString()} ({percentage.toFixed(1)}%)
                  </span>
                </div>
                <div className="h-2.5 overflow-hidden rounded-full bg-gray-100">
                  <div
                    className="h-full rounded-full bg-indigo-500"
                    style={{ width: `${percentage}%` }}
                  />
                </div>

              </div>
            )
          })}
        </div>
      )}
    </Card>
  )
}

function AdminDashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [refreshing, setRefreshing] = useState(false)

  const fetchStats = useCallback(async () => {
    setRefreshing(true)
    setError('')

    try {
      const response = await adminService.getDashboardStats()
      setStats(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to load dashboard statistics.'
      )
    } finally {
      setLoading(false)
      setRefreshing(false)
    }
  }, [])

  useEffect(() => {
    fetchStats()
  }, [fetchStats])

  const statCards = [
    { title: 'Total Users', value: stats?.totalUsers ?? 0, icon: Users, color: 'bg-blue-100 text-blue-700' },
    { title: 'Government Departments', value: stats?.governmentDepartments ?? 0, icon: Building2, color: 'bg-purple-100 text-purple-700' },
    { title: 'Registered Startups', value: stats?.startups ?? 0, icon: Rocket, color: 'bg-green-100 text-green-700' },
    { title: 'Pending Verifications', value: stats?.pendingVerifications ?? 0, icon: ShieldCheck, color: 'bg-amber-100 text-amber-700' },
    { title: 'Problem Statements', value: stats?.totalProblems ?? 0, icon: ClipboardList, color: 'bg-indigo-100 text-indigo-700' },
    { title: 'Total Proposals', value: stats?.totalProposals ?? 0, icon: FileCheck, color: 'bg-cyan-100 text-cyan-700' },
    { title: 'Pilot Projects', value: stats?.totalPilotProjects ?? 0, icon: Flag, color: 'bg-rose-100 text-rose-700' },
  ]

  const analyticsSections = [
    { title: 'Organization Verification', data: stats?.organizationVerificationStats },
    { title: 'Government Problem Status', data: stats?.problemStatusStats },
    { title: 'Proposal Status', data: stats?.proposalStatusStats },
    { title: 'Pilot Project Status', data: stats?.pilotStatusStats },
    { title: 'Milestone Status', data: stats?.milestoneStatusStats },
    { title: 'KPI Activity and Measurements', data: stats?.kpiStats },
  ]

  if (loading) {
    return <Loading message="Loading admin dashboard..." />
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
        <PageHeader
          title="Admin Dashboard"
          description="Monitor platform activity, organization verification, proposals, pilots, milestones and KPI performance."
        />
        <button
          type="button"
          onClick={fetchStats}
          disabled={refreshing}
          className="inline-flex shrink-0 items-center justify-center gap-2 rounded-lg border border-gray-300 bg-white px-4 py-2 text-sm font-medium text-gray-700 transition hover:bg-gray-50 disabled:cursor-not-allowed disabled:opacity-60"
        >
          <RefreshCw size={16} className={refreshing ? 'animate-spin' : ''} />
          {refreshing ? 'Refreshing...' : 'Refresh'}
        </button>
      </div>

      {error && <ErrorMessage message={error} />}

      {!error && (
        <>
          <section>
            <div className="mb-4 flex items-center gap-2">
              <BarChart3 size={20} className="text-gray-600" />
              <h2 className="text-lg font-semibold text-gray-900">
                Platform Overview
              </h2>
            </div>

            <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-3">
              {statCards.map((item) => {
                const Icon = item.icon

                return (
                  <Card key={item.title} className="p-5">
                    <div className="flex items-center justify-between gap-4">
                      <div>
                        <p className="text-sm font-medium text-gray-500">
                          {item.title}
                        </p>
                        <p className="mt-2 text-3xl font-bold text-gray-900">
                          {item.value}
                        </p>
                      </div>
                      <div className={`rounded-xl p-3 ${item.color}`}>
                        <Icon size={24} />
                      </div>
                    </div>
                  </Card>
                )
              })}
            </div>
          </section>

          <section className="space-y-4">
            <h2 className="text-lg font-semibold text-gray-900">
              Platform Analytics
            </h2>

            <div className="grid gap-5 lg:grid-cols-2">
              {analyticsSections.map((section) => (
                <StatusDistribution
                  key={section.title}
                  title={section.title}
                  data={section.data}
                />
              ))}
            </div>
          </section>

          <Card
            title="Platform Administration"
            description="Use the navigation menu to manage registered users and verify government departments and startups."
          >
            <div className="grid gap-3 sm:grid-cols-2">
              <div className="rounded-lg border border-gray-200 p-4">
                <h3 className="font-semibold text-gray-900">User Management</h3>
                <p className="mt-1 text-sm text-gray-600">
                  View registered users and manage account access.
                </p>
              </div>

              <div className="rounded-lg border border-gray-200 p-4">
                <h3 className="font-semibold text-gray-900">Verifications</h3>
                <p className="mt-1 text-sm text-gray-600">
                  Review organization profiles and approve or reject verification requests.
                </p>
              </div>
            </div>
          </Card>
        </>
      )}
    </div>
  )
}

export default AdminDashboard
