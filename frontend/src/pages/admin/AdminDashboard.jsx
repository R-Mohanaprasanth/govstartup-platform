import { useEffect, useState } from 'react'
import { Users, Building2, Rocket, ShieldCheck, ClipboardList } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import adminService from '../../services/adminService'

function AdminDashboard() {
  const [stats, setStats] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const fetchStats = async () => {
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
      }
    }

    fetchStats()
  }, [])

  const statCards = [
    {
      title: 'Total Users',
      value: stats?.totalUsers ?? 0,
      icon: Users,
      color: 'bg-blue-100 text-blue-700',
    },
    {
      title: 'Government Departments',
      value: stats?.governmentDepartments ?? 0,
      icon: Building2,
      color: 'bg-purple-100 text-purple-700',
    },
    {
      title: 'Registered Startups',
      value: stats?.startups ?? 0,
      icon: Rocket,
      color: 'bg-green-100 text-green-700',
    },
    {
      title: 'Pending Verifications',
      value: stats?.pendingVerifications ?? 0,
      icon: ShieldCheck,
      color: 'bg-amber-100 text-amber-700',
    },
    {
      title: 'Problem Statements',
      value: stats?.totalProblems ?? 0,
      icon: ClipboardList,
      color: 'bg-indigo-100 text-indigo-700',
    },
  ]

  if (loading) {
    return <Loading message="Loading admin dashboard..." />
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Admin Dashboard"
        description="Monitor platform activity, manage users, and review organization verifications."
      />

      {error && <ErrorMessage message={error} />}

      {!error && (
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
      )}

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
    </div>
  )
}

export default AdminDashboard
