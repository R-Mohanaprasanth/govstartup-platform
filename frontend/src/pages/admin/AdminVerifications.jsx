import { useCallback, useEffect, useState } from 'react'
import { RefreshCw, ShieldCheck, XCircle } from 'lucide-react'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import SuccessMessage from '../../components/common/SuccessMessage'
import StatusBadge from '../../components/common/StatusBadge'
import adminService from '../../services/adminService'

function AdminVerifications() {
  const [verifications, setVerifications] = useState([])
  const [loading, setLoading] = useState(true)
  const [updatingId, setUpdatingId] = useState(null)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [typeFilter, setTypeFilter] = useState('ALL')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [remarks, setRemarks] = useState({})

  const fetchVerifications = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await adminService.getAllVerifications()
      setVerifications(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to load verification requests.'
      )
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    const timer = setTimeout(() => {fetchVerifications()}, 0)
    return () => clearTimeout(timer)
  }, [fetchVerifications])

  const handleDecision = async (item, status) => {
    const action = status === 'VERIFIED' ? 'approve' : 'reject'
    const itemRemarks = remarks[item.id] || ''

    if (status === 'REJECTED' && !itemRemarks.trim()) {
      setError('Please enter remarks before rejecting a profile.')
      return
    }

    if (!window.confirm(`Are you sure you want to ${action} ${item.name}?`)) {
      return
    }

    setUpdatingId(item.id)
    setError('')
    setSuccess('')

    try {
      await adminService.updateVerification(
        item.type,
        item.id,
        status,
        itemRemarks
      )

      setSuccess(`Profile ${action}d successfully.`)
      await fetchVerifications()
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Unable to ${action} this profile.`
      )
    } finally {
      setUpdatingId(null)
    }
  }

  const filteredVerifications = verifications.filter((item) => {
    const matchesType =
      typeFilter === 'ALL' || item.type === typeFilter

    const matchesStatus =
      statusFilter === 'ALL' || item.verificationStatus === statusFilter

    return matchesType && matchesStatus
  })

  return (
    <div className="space-y-6">
      <PageHeader
        title="Manage Verifications"
        description="Review and manage Government Department and Startup verification requests."
        action={
          <Button
            variant="outline"
            onClick={fetchVerifications}
            disabled={loading || updatingId !== null}
            loading={loading}
          >
            <RefreshCw size={16} className="mr-2" />
            Refresh
          </Button>
        }
      />

      {error && <ErrorMessage message={error} />}
      <SuccessMessage message={success} onClose={() => setSuccess('')} />

      <Card title="Verification Filters">
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">
              Organization Type
            </label>
            <select
              value={typeFilter}
              onChange={(event) => setTypeFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">All Organizations</option>
              <option value="GOVERNMENT">Government Departments</option>
              <option value="STARTUP">Startups</option>
            </select>
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">
              Verification Status
            </label>
            <select
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="ALL">All Statuses</option>
              <option value="PENDING">Pending</option>
              <option value="VERIFIED">Verified</option>
              <option value="REJECTED">Rejected</option>
            </select>
          </div>
        </div>
      </Card>

      <Card title="Organization Requests">
        {loading ? (
          <Loading message="Loading verification requests..." />
        ) : filteredVerifications.length === 0 ? (
          <p className="py-8 text-center text-gray-500">
            No verification requests match these filters.
          </p>
        ) : (
          <div className="space-y-4">
            {filteredVerifications.map((item) => (
              <div
                key={`${item.type}-${item.id}`}
                className="rounded-xl border border-gray-200 p-5"
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div>
                    <span className="text-xs font-semibold uppercase tracking-wide text-blue-700">
                      {item.type === 'GOVERNMENT'
                        ? 'Government Department'
                        : 'Startup'}
                    </span>
                    <h3 className="mt-1 text-lg font-semibold text-gray-900">
                      {item.name}
                    </h3>
                    <p className="text-sm text-gray-500">
                      {item.ownerName} · {item.ownerEmail}
                    </p>
                  </div>

                  <StatusBadge status={item.verificationStatus} />
                </div>

                {item.registrationNumber && (
                  <p className="mt-3 text-sm text-gray-600">
                    <span className="font-medium">Registration Number:</span>{' '}
                    {item.registrationNumber}
                  </p>
                )}

                {item.verificationRemarks && (
                  <p className="mt-2 text-sm text-gray-600">
                    <span className="font-medium">Previous Remarks:</span>{' '}
                    {item.verificationRemarks}
                  </p>
                )}

                <div className="mt-4">
                  <label className="mb-1 block text-sm font-medium text-gray-700">
                    Verification Remarks
                  </label>
                  <textarea
                    rows={2}
                    value={remarks[item.id] ?? ''}
                    onChange={(event) =>
                      setRemarks((previous) => ({
                        ...previous,
                        [item.id]: event.target.value,
                      }))
                    }
                    placeholder="Enter remarks for this organization..."
                    maxLength={2000}
                    className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  />
                </div>

                <div className="mt-4 flex flex-wrap justify-end gap-2">
                  <Button
                    size="small"
                    variant="danger"
                    disabled={
                      updatingId === item.id ||
                      item.verificationStatus === 'REJECTED'
                    }
                    loading={updatingId === item.id}
                    onClick={() => handleDecision(item, 'REJECTED')}
                  >
                    <XCircle size={15} className="mr-1" />
                    Reject
                  </Button>

                  <Button
                    size="small"
                    variant="primary"
                    disabled={
                      updatingId === item.id ||
                      item.verificationStatus === 'VERIFIED'
                    }
                    loading={updatingId === item.id}
                    onClick={() => handleDecision(item, 'VERIFIED')}
                  >
                    <ShieldCheck size={15} className="mr-1" />
                    Approve
                  </Button>
                </div>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  )
}

export default AdminVerifications
