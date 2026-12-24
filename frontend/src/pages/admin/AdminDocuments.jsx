import { useCallback, useEffect, useState } from 'react'
import {
  Download,
  Eye,
  RefreshCw,
  ShieldCheck,
  XCircle,
  FileText,
  X,
} from 'lucide-react'

import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import StatusBadge from '../../components/common/StatusBadge'
import adminService from '../../services/adminService'

function AdminDocuments() {
  const [documents, setDocuments] = useState([])
  const [loading, setLoading] = useState(true)
  const [updatingId, setUpdatingId] = useState(null)
  const [previewId, setPreviewId] = useState(null)
  const [previewUrl, setPreviewUrl] = useState('')
  const [previewType, setPreviewType] = useState('')
  const [previewName, setPreviewName] = useState('')
  const [remarks, setRemarks] = useState({})
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [typeFilter, setTypeFilter] = useState('ALL')
  const [statusFilter, setStatusFilter] = useState('PENDING')

  const fetchDocuments = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const response = await adminService.getAllDocuments(
        typeFilter,
        statusFilter
      )
      setDocuments(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to load submitted documents.'
      )
    } finally {
      setLoading(false)
    }
  }, [typeFilter, statusFilter])

  useEffect(() => {
    fetchDocuments()
  }, [fetchDocuments])

  useEffect(() => {
    return () => {
      if (previewUrl) URL.revokeObjectURL(previewUrl)
    }
  }, [previewUrl])

  const closePreview = () => {
    if (previewUrl) URL.revokeObjectURL(previewUrl)
    setPreviewUrl('')
    setPreviewId(null)
    setPreviewType('')
    setPreviewName('')
  }

  const handlePreview = async (item) => {
    closePreview()
    setError('')
    setPreviewId(item.id)

    try {
      const response = await adminService.getDocumentFile(
        item.type,
        item.id,
        false
      )

      const blob = response.data
      const url = URL.createObjectURL(blob)

      setPreviewUrl(url)
      setPreviewType(
        blob.type || item.contentType || 'application/octet-stream'
      )
      setPreviewName(item.fileName)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to preview this document.'
      )
    } finally {
      setPreviewId(null)
    }
  }

  const handleDownload = async (item) => {
    setUpdatingId(item.id)
    setError('')

    try {
      const response = await adminService.getDocumentFile(
        item.type,
        item.id,
        true
      )

      const blob = new Blob([response.data], {
        type: response.data.type || item.contentType,
      })

      const url = URL.createObjectURL(blob)
      const anchor = document.createElement('a')
      anchor.href = url
      anchor.download = item.fileName || 'document'
      document.body.appendChild(anchor)
      anchor.click()
      anchor.remove()
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to download this document.'
      )
    } finally {
      setUpdatingId(null)
    }
  }

  const handleDecision = async (item, status) => {
    const action = status === 'VERIFIED' ? 'verify' : 'reject'
    const itemRemarks = remarks[item.id] || ''

    if (status === 'REJECTED' && !itemRemarks.trim()) {
      setError('Please enter remarks before rejecting a document.')
      return
    }

    if (
      !window.confirm(
        `Are you sure you want to ${action} "${item.fileName}"?`
      )
    ) {
      return
    }

    setUpdatingId(item.id)
    setError('')
    setSuccess('')

    try {
      await adminService.updateDocument(
        item.type,
        item.id,
        status,
        itemRemarks
      )

      setSuccess(`Document ${action}d successfully.`)

      setRemarks((previous) => {
        const updated = { ...previous }
        delete updated[item.id]
        return updated
      })

      await fetchDocuments()
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Unable to ${action} this document.`
      )
    } finally {
      setUpdatingId(null)
    }
  }

  const formatDocumentType = (value) =>
    String(value || '')
      .replaceAll('_', ' ')
      .toLowerCase()
      .replace(/\b\w/g, (letter) => letter.toUpperCase())

  const formatFileSize = (bytes) => {
    if (!bytes) return 'Unknown size'
    return `${(bytes / (1024 * 1024)).toFixed(2)} MB`
  }

  return (
    <div className="space-y-6">
      <PageHeader
        title="Document Review"
        description="Review submitted Government and Startup documents. Verify or reject each document individually."
        action={
          <Button variant="outline" onClick={fetchDocuments}>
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

      <Card title="Document Filters">
        <div className="grid gap-4 sm:grid-cols-2">
          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">
              Organization Type
            </label>
            <select
              value={typeFilter}
              onChange={(event) => setTypeFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="ALL">All Organizations</option>
              <option value="GOVERNMENT">Government Departments</option>
              <option value="STARTUP">Startups</option>
            </select>
          </div>

          <div>
            <label className="mb-1 block text-sm font-medium text-gray-700">
              Document Status
            </label>
            <select
              value={statusFilter}
              onChange={(event) => setStatusFilter(event.target.value)}
              className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm"
            >
              <option value="PENDING">Pending Review</option>
              <option value="VERIFIED">Verified</option>
              <option value="REJECTED">Rejected</option>
              <option value="ALL">All Statuses</option>
            </select>
          </div>
        </div>
      </Card>

      <Card title={`Submitted Documents (${documents.length})`}>
        {loading ? (
          <Loading message="Loading submitted documents..." />
        ) : documents.length === 0 ? (
          <div className="py-10 text-center">
            <FileText size={36} className="mx-auto text-gray-300" />
            <p className="mt-3 text-gray-600">
              No documents found for the selected filters.
            </p>
          </div>
        ) : (
          <div className="space-y-4">
            {documents.map((item) => (
              <div
                key={`${item.type}-${item.id}`}
                className="rounded-xl border border-gray-200 p-5"
              >
                <div className="flex flex-wrap items-start justify-between gap-3">
                  <div className="min-w-0">
                    <span className="text-xs font-semibold uppercase tracking-wide text-blue-700">
                      {item.type === 'GOVERNMENT'
                        ? 'Government Department'
                        : 'Startup'}
                    </span>

                    <h3 className="mt-1 break-words font-semibold text-gray-900">
                      {item.ownerName || 'Unknown organization'}
                    </h3>

                    <p className="text-sm text-gray-500">
                      {item.ownerEmail || 'No email available'}
                    </p>
                  </div>

                  <StatusBadge status={item.verificationStatus} />
                </div>

                <div className="mt-4 rounded-lg bg-gray-50 p-4">
                  <p className="text-xs font-medium uppercase text-gray-500">
                    {formatDocumentType(item.documentType)}
                  </p>

                  <p className="mt-1 break-all text-sm font-semibold text-gray-900">
                    {item.fileName}
                  </p>

                  <p className="mt-1 text-xs text-gray-500">
                    {formatFileSize(item.fileSize)}
                    {item.contentType ? ` · ${item.contentType}` : ''}
                  </p>
                </div>

                {item.verificationRemarks && (
                  <p className="mt-3 text-sm text-gray-600">
                    <span className="font-medium">Previous remarks:</span>{' '}
                    {item.verificationRemarks}
                  </p>
                )}

                <div className="mt-4 flex flex-wrap gap-2">
                  <Button
                    size="small"
                    variant="outline"
                    onClick={() => handlePreview(item)}
                    loading={previewId === item.id}
                    disabled={Boolean(previewId)}
                  >
                    <Eye size={15} className="mr-1" />
                    Preview
                  </Button>

                  <Button
                    size="small"
                    variant="outline"
                    onClick={() => handleDownload(item)}
                    loading={updatingId === item.id}
                    disabled={Boolean(updatingId)}
                  >
                    <Download size={15} className="mr-1" />
                    Download
                  </Button>
                </div>

                {item.verificationStatus !== 'VERIFIED' && (
                  <>
                    <div className="mt-4">
                      <label className="mb-1 block text-sm font-medium text-gray-700">
                        Review Remarks
                      </label>

                      <textarea
                        rows={2}
                        maxLength={2000}
                        value={remarks[item.id] ?? ''}
                        onChange={(event) =>
                          setRemarks((previous) => ({
                            ...previous,
                            [item.id]: event.target.value,
                          }))
                        }
                        placeholder="Enter remarks, especially when rejecting..."
                        className="w-full rounded-lg border border-gray-300 px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                      />
                    </div>

                    <div className="mt-4 flex flex-wrap justify-end gap-2">
                      <Button
                        size="small"
                        variant="danger"
                        disabled={Boolean(updatingId)}
                        loading={updatingId === item.id}
                        onClick={() => handleDecision(item, 'REJECTED')}
                      >
                        <XCircle size={15} className="mr-1" />
                        Reject
                      </Button>

                      <Button
                        size="small"
                        variant="primary"
                        disabled={Boolean(updatingId)}
                        loading={updatingId === item.id}
                        onClick={() => handleDecision(item, 'VERIFIED')}
                      >
                        <ShieldCheck size={15} className="mr-1" />
                        Verify
                      </Button>
                    </div>
                  </>
                )}
              </div>
            ))}
          </div>
        )}
      </Card>

      {previewUrl && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4">
          <div className="flex max-h-[95vh] w-full max-w-5xl flex-col overflow-hidden rounded-xl bg-white shadow-xl">
            <div className="flex items-center justify-between gap-3 border-b p-4">
              <h2 className="truncate font-semibold text-gray-900">
                {previewName}
              </h2>

              <button
                type="button"
                onClick={closePreview}
                className="rounded-lg p-2 text-gray-500 hover:bg-gray-100"
                aria-label="Close preview"
              >
                <X size={20} />
              </button>
            </div>

            <div className="min-h-0 flex-1 overflow-auto bg-gray-100 p-3">
              {previewType === 'application/pdf' ? (
                <iframe
                  title={previewName}
                  src={previewUrl}
                  className="h-[75vh] w-full rounded bg-white"
                />
              ) : previewType === 'image/jpeg' ||
                previewType === 'image/png' ? (
                <img
                  src={previewUrl}
                  alt={previewName}
                  className="mx-auto max-h-[75vh] max-w-full object-contain"
                />
              ) : (
                <p className="p-8 text-center text-gray-600">
                  Preview is unavailable for this file type. Use Download instead.
                </p>
              )}
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminDocuments