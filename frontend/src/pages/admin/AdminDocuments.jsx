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
import SuccessMessage from '../../components/common/SuccessMessage'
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

  // A2 disabled: const [aiDocumentKey, ...] state declaration commented out
  // A2 disabled: const [aiResult, ...] state declaration commented out
  // A2 disabled: const [aiHistory, ...] state declaration commented out
  // A2 disabled: const [aiLoading, ...] state declaration commented out
  // A2 disabled: const [aiError, ...] state declaration commented out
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
    if (updatingId !== null || previewId !== null) return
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
    if (updatingId !== null || previewId !== null) return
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
    if (updatingId !== null || previewId !== null) return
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

  /* A2 AI Document Processing disabled:
  const handleAnalyzeDocument = async (item) => {
    const key = `${item.type}-${item.id}`

    setAiDocumentKey(key)
    setAiLoading(true)
    setAiError('')
    setAiResult(null)
    setAiHistory([])

    try {
      await adminService.analyzeDocument(item.type, item.id)

      const response = await adminService.getDocumentAiAnalysisHistory(
        item.type,
        item.id
      )

      setAiHistory(response.data || [])
      setAiResult(response.data?.[0] || null)
    } catch (err) {
      setAiError(
        err.response?.data?.message ||
        'Unable to analyze this document. Please check that it is a readable text-based PDF.'
      )
    } finally {
      setAiLoading(false)
    }
  }

  const handleLoadAiHistory = async (item) => {
    const key = `${item.type}-${item.id}`

    setAiDocumentKey(key)
    setAiLoading(true)
    setAiError('')
    setAiResult(null)
    setAiHistory([])

    try {
      const response = await adminService.getDocumentAiAnalysisHistory(
        item.type,
        item.id
      )

      setAiHistory(response.data || [])
      setAiResult(response.data?.[0] || null)

      if (!response.data?.length) {
        setAiError('No previous AI analysis is available for this document.')
      }
    } catch (err) {
      setAiError(
        err.response?.data?.message ||
        'Unable to load AI analysis history.'
      )
    } finally {
      setAiLoading(false)
    }
  }

  const renderAiReport = (record) => {
    if (!record) return null

    const classification = record.classification || {}
    const analysis = classification.analysis || {}
    const completeness = record.completeness || {}
    const inconsistency = record.inconsistency || {}

    const renderList = (items, emptyMessage = 'None identified.') => (
      Array.isArray(items) && items.length > 0 ? (
        <ul className="mt-2 list-disc space-y-1 pl-5 text-sm text-gray-700">
          {items.map((entry, index) => (
            <li key={index}>{entry}</li>
          ))}
        </ul>
      ) : (
        <p className="mt-2 text-sm text-gray-500">{emptyMessage}</p>
      )
    )

    return (
      <div className="mt-4 space-y-4">
        <div className="rounded-lg border border-blue-200 bg-blue-50 p-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h4 className="font-semibold text-blue-900">
              AI Document Assessment
            </h4>
            <span className="text-xs text-blue-700">
              Advisory only · No automatic verification
            </span>
          </div>

          <div className="mt-3 grid gap-3 sm:grid-cols-3">
            <div className="rounded-lg bg-white p-3">
              <p className="text-xs text-gray-500">Completeness</p>
              <p className="text-2xl font-bold text-gray-900">
                {completeness.completenessScore ?? '—'}
                {completeness.completenessScore != null ? '/100' : ''}
              </p>
              <p className="text-xs text-gray-600">
                {completeness.completenessStatus || 'Not available'}
              </p>
            </div>

            <div className="rounded-lg bg-white p-3">
              <p className="text-xs text-gray-500">Consistency</p>
              <p className="text-2xl font-bold text-gray-900">
                {inconsistency.consistencyScore ?? '—'}
                {inconsistency.consistencyScore != null ? '/100' : ''}
              </p>
              <p className="text-xs text-gray-600">AI assessment</p>
            </div>

            <div className="rounded-lg bg-white p-3">
              <p className="text-xs text-gray-500">Classification confidence</p>
              <p className="text-2xl font-bold text-gray-900">
                {analysis.classificationConfidence ?? '—'}
                {analysis.classificationConfidence != null ? '%' : ''}
              </p>
              <p className="text-xs text-gray-600">AI classification</p>
            </div>
          </div>
        </div>

        {classification.documentTypeMismatch && (
          <div className="rounded-lg border border-amber-300 bg-amber-50 p-3 text-sm text-amber-900">
            <strong>Document type mismatch:</strong>{' '}
            Expected {formatDocumentType(classification.expectedDocumentType)},
            but AI detected {formatDocumentType(classification.detectedDocumentType)}.
            Please review manually.
          </div>
        )}

        <div className="rounded-lg border border-gray-200 p-4">
          <h5 className="font-semibold text-gray-900">Classification</h5>
          <p className="mt-2 text-sm text-gray-700">
            <strong>Detected type:</strong>{' '}
            {formatDocumentType(classification.detectedDocumentType)}
          </p>
          <p className="mt-2 text-sm text-gray-700">
            {analysis.documentSummary || 'No summary available.'}
          </p>

          <h6 className="mt-4 text-sm font-semibold text-gray-800">
            Extracted information
          </h6>

          {Object.keys(analysis.extractedInformation || {}).length > 0 ? (
            <dl className="mt-2 grid gap-2 sm:grid-cols-2">
              {Object.entries(analysis.extractedInformation).map(
                ([key, value]) => (
                  <div key={key} className="rounded bg-gray-50 p-2">
                    <dt className="text-xs font-medium text-gray-500">
                      {formatDocumentType(key)}
                    </dt>
                    <dd className="break-words text-sm text-gray-800">
                      {value || 'Not provided'}
                    </dd>
                  </div>
                )
              )}
            </dl>
          ) : (
            <p className="mt-2 text-sm text-gray-500">
              No structured information extracted.
            </p>
          )}
        </div>

        <div className="rounded-lg border border-gray-200 p-4">
          <h5 className="font-semibold text-gray-900">
            Completeness Assessment
          </h5>
          <p className="mt-2 text-sm text-gray-700">
            {completeness.assessmentSummary || 'No assessment summary.'}
          </p>

          <h6 className="mt-3 text-sm font-semibold text-gray-800">
            Missing information
          </h6>
          {renderList(completeness.missingInformation)}

          <h6 className="mt-3 text-sm font-semibold text-gray-800">
            Unverifiable information
          </h6>
          {renderList(completeness.unverifiableInformation)}
        </div>

        <div className="rounded-lg border border-gray-200 p-4">
          <h5 className="font-semibold text-gray-900">
            Consistency Assessment
          </h5>
          <p className="mt-2 text-sm text-gray-700">
            {inconsistency.assessmentSummary || 'No assessment summary.'}
          </p>

          <h6 className="mt-3 text-sm font-semibold text-gray-800">
            Inconsistencies
          </h6>
          {renderList(inconsistency.inconsistencies)}

          <h6 className="mt-3 text-sm font-semibold text-gray-800">
            Cross-check warnings
          </h6>
          {renderList(inconsistency.crossCheckWarnings)}
        </div>

        <div className="rounded-lg border border-gray-200 p-4">
          <h5 className="font-semibold text-gray-900">AI Summary</h5>
          <p className="mt-2 text-sm text-gray-700">
            Model: {record.modelName || 'Unknown'}
          </p>
          <p className="text-sm text-gray-700">
            PDF pages: {record.pageCount ?? 'Unknown'}
          </p>
          <p className="text-sm text-gray-700">
            Analyzed: {record.createdAt
              ? new Date(record.createdAt).toLocaleString()
              : 'Date unavailable'}
          </p>
        </div>

        {aiHistory.length > 1 && (
          <div className="rounded-lg border border-gray-200 p-4">
            <h5 className="font-semibold text-gray-900">
              Previous Analysis History ({aiHistory.length})
            </h5>
            <div className="mt-3 space-y-2">
              {aiHistory.slice(1).map((history) => (
                <div
                  key={history.id}
                  className="rounded-lg bg-gray-50 p-3 text-sm"
                >
                  <p className="font-medium text-gray-800">
                    {history.createdAt
                      ? new Date(history.createdAt).toLocaleString()
                      : 'Date unavailable'}
                  </p>
                  <p className="mt-1 text-gray-600">
                    Completeness:{' '}
                    {history.completeness?.completenessScore ?? '—'}/100
                    {' · '}
                    Consistency:{' '}
                    {history.inconsistency?.consistencyScore ?? '—'}/100
                  </p>
                  <p className="text-xs text-gray-500">
                    Model: {history.modelName || 'Unknown'}
                  </p>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    )
  }
  */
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
          <Button
            variant="outline"
            onClick={fetchDocuments}
            disabled={loading || updatingId !== null || previewId !== null}
            loading={loading}
          >
            <RefreshCw size={16} className="mr-2" />
            Refresh
          </Button>
        }
      />

      {error && <ErrorMessage message={error} />}
      <SuccessMessage message={success} onClose={() => setSuccess('')} />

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
                  {/* A2 AI Document Processing disabled */}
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