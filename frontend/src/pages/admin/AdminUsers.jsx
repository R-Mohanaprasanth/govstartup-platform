import { useCallback, useEffect, useState } from 'react'
import { RefreshCw, UserCheck, UserX } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import StatusBadge from '../../components/common/StatusBadge'
import adminService from '../../services/adminService'

function AdminUsers() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)
  const [updatingId, setUpdatingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const fetchUsers = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await adminService.getAllUsers()
      setUsers(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to load users.'
      )
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timer = setTimeout(() => {fetchUsers()}, 0)
    return () => clearTimeout(timer)
  }, [fetchUsers])

  const handleStatusChange = async (user) => {
    const action = user.enabled ? 'deactivate' : 'activate'

    if (!window.confirm(`Are you sure you want to ${action} ${user.fullName}'s account?`)) {
      return
    }

    setUpdatingId(user.id)
    setError('')
    setSuccess('')

    try {
      await adminService.updateUserStatus(user.id, !user.enabled)
      setSuccess(`Account ${action}d successfully.`)
      await fetchUsers()
    } catch (err) {
      setError(
        err.response?.data?.message || `Unable to ${action} account.`
      )
    } finally {
      setUpdatingId(null)
    }
  }

  if (loading && users.length === 0) {
    return <Loading message="Loading registered users..." />
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Manage Users"
        description="View registered platform users and manage their account access."
        action={
          <Button variant="outline" onClick={fetchUsers}>
            <RefreshCw size={16} className="mr-2" />
            Refresh
          </Button>
        }
      />

      {error && <ErrorMessage message={error} />}
      {success && (
        <div className="rounded-lg border border-green-200 bg-green-50 p-3 text-sm text-green-800">
          {success}
        </div>
      )}

      <Card>
        {loading && <Loading message="Refreshing users..." />}

        {!loading && users.length === 0 ? (
          <p className="py-8 text-center text-gray-500">
            No registered users found.
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="border-b bg-gray-50 text-gray-600">
                <tr>
                  <th className="px-4 py-3 font-semibold">User</th>
                  <th className="px-4 py-3 font-semibold">Role</th>
                  <th className="px-4 py-3 font-semibold">Status</th>
                  <th className="px-4 py-3 font-semibold">Created</th>
                  <th className="px-4 py-3 text-right font-semibold">Action</th>
                </tr>
              </thead>

              <tbody className="divide-y divide-gray-100">
                {users.map((user) => (
                  <tr key={user.id} className="hover:bg-gray-50">
                    <td className="px-4 py-4">
                      <p className="font-medium text-gray-900">
                        {user.fullName}
                      </p>
                      <p className="text-gray-500">{user.email}</p>
                    </td>

                    <td className="px-4 py-4">
                      <span className="rounded-full bg-gray-100 px-3 py-1 text-xs font-medium text-gray-700">
                        {user.role}
                      </span>
                    </td>

                    <td className="px-4 py-4">
                      <StatusBadge status={user.enabled ? 'ACTIVE' : 'INACTIVE'} />
                    </td>

                    <td className="px-4 py-4 text-gray-600">
                      {user.createdAt
                        ? new Date(user.createdAt).toLocaleDateString()
                        : '—'}
                    </td>

                    <td className="px-4 py-4 text-right">
                      <Button
                        size="small"
                        variant={user.enabled ? 'danger' : 'secondary'}
                        disabled={updatingId === user.id || user.role === 'ADMIN'}
                        loading={updatingId === user.id}
                        onClick={() => handleStatusChange(user)}
                      >
                        {user.enabled ? (
                          <>
                            <UserX size={15} className="mr-1" />
                            Deactivate
                          </>
                        ) : (
                          <>
                            <UserCheck size={15} className="mr-1" />
                            Activate
                          </>
                        )}
                      </Button>
                    </td>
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

export default AdminUsers
