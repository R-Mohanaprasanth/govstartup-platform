import { useCallback, useEffect, useMemo, useState } from 'react'
import { RefreshCw, UserCheck, UserX, Search, Filter } from 'lucide-react'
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
  const [search, setSearch] = useState('')
  const [roleFilter, setRoleFilter] = useState('ALL')
  const [statusFilter, setStatusFilter] = useState('ALL')

  const fetchUsers = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const response = await adminService.getAllUsers()
      setUsers(response.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load users.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timer = setTimeout(() => { fetchUsers() }, 0)
    return () => clearTimeout(timer)
  }, [fetchUsers])

  const filteredUsers = useMemo(() => {
    const term = search.trim().toLowerCase()
    return users.filter((user) => {
      const matchesSearch =
        !term ||
        (user.fullName || '').toLowerCase().includes(term) ||
        (user.email || '').toLowerCase().includes(term)
      const matchesRole = roleFilter === 'ALL' || user.role === roleFilter
      const matchesStatus =
        statusFilter === 'ALL' ||
        (statusFilter === 'ACTIVE' && user.enabled) ||
        (statusFilter === 'INACTIVE' && !user.enabled)
      return matchesSearch && matchesRole && matchesStatus
    })
  }, [users, search, roleFilter, statusFilter])

  const handleStatusChange = async (user) => {
    const action = user.enabled ? 'deactivate' : 'activate'
    if (!window.confirm(`Are you sure you want to ${action} ${user.fullName}'s account?`)) return

    setUpdatingId(user.id)
    setError('')
    setSuccess('')
    try {
      await adminService.updateUserStatus(user.id, !user.enabled)
      setSuccess(`Account ${action}d successfully.`)
      await fetchUsers()
    } catch (err) {
      setError(err.response?.data?.message || `Unable to ${action} account.`)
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
        description="Search registered platform users, filter accounts, and manage access."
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
        <div className="mb-5 grid gap-3 md:grid-cols-3">
          <div className="relative">
            <Search size={17} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input
              type="text"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search name or email..."
              className="w-full rounded-lg border border-gray-300 py-2.5 pl-10 pr-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100"
            />
          </div>

          <div className="relative">
            <Filter size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <select
              value={roleFilter}
              onChange={(event) => setRoleFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 bg-white py-2.5 pl-9 pr-3 text-sm outline-none focus:border-blue-500"
            >
              <option value="ALL">All roles</option>
              <option value="ADMIN">Admin</option>
              <option value="GOVERNMENT">Government</option>
              <option value="STARTUP">Startup</option>
            </select>
          </div>

          <select
            value={statusFilter}
            onChange={(event) => setStatusFilter(event.target.value)}
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2.5 text-sm outline-none focus:border-blue-500"
          >
            <option value="ALL">All account statuses</option>
            <option value="ACTIVE">Active</option>
            <option value="INACTIVE">Disabled</option>
          </select>
        </div>

        <div className="mb-4 flex flex-wrap items-center justify-between gap-2 text-sm text-gray-500">
          <p>
            Showing <span className="font-semibold text-gray-900">{filteredUsers.length}</span> of{' '}
            <span className="font-semibold text-gray-900">{users.length}</span> users
          </p>
          {(search || roleFilter !== 'ALL' || statusFilter !== 'ALL') && (
            <button
              type="button"
              onClick={() => {
                setSearch('')
                setRoleFilter('ALL')
                setStatusFilter('ALL')
              }}
              className="font-medium text-blue-600 hover:text-blue-800"
            >
              Clear filters
            </button>
          )}
        </div>

        {loading && <Loading message="Refreshing users..." />}

        {!loading && filteredUsers.length === 0 ? (
          <p className="py-8 text-center text-gray-500">
            {users.length === 0 ? 'No registered users found.' : 'No users match your search or filters.'}
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[760px] text-left text-sm">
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
                {filteredUsers.map((user) => (
                  <tr key={user.id} className="hover:bg-gray-50">
                    <td className="px-4 py-4">
                      <p className="font-medium text-gray-900">{user.fullName}</p>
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
                      {user.createdAt ? new Date(user.createdAt).toLocaleDateString() : '—'}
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