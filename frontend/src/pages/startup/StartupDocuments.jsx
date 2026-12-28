import { useCallback, useEffect, useState } from 'react'
import startupService from '../../services/startupService'
import Button from '../../components/common/Button'
import Card from '../../components/common/Card'
import EmptyState from '../../components/common/EmptyState'
import ErrorMessage from '../../components/common/ErrorMessage'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'
import SuccessMessage from '../../components/common/SuccessMessage'
import StatusBadge from '../../components/common/StatusBadge'

const MAX_FILE_SIZE = 5 * 1024 * 1024

const REQUIRED_DOCUMENTS = [
  { value: 'REGISTRATION_CERTIFICATE', label: 'Certificate of Incorporation / Registration' },
  { value: 'COMPANY_PAN', label: 'Company PAN' },
  { value: 'AUTHORIZED_REPRESENTATIVE', label: 'Authorized Representative Letter' },
  { value: 'DIRECTOR_DETAILS', label: 'Director / Partner Details' },
  { value: 'COMPANY_PROFILE', label: 'Company Profile / Pitch Deck' },
]

const OPTIONAL_DOCUMENTS = [
  { value: 'DPIIT_CERTIFICATE', label: 'DPIIT Recognition Certificate' },
  { value: 'MSME_CERTIFICATE', label: 'MSME / Udyam Certificate' },
  { value: 'GST_CERTIFICATE', label: 'GST Certificate' },
  { value: 'PRODUCT_DEMO', label: 'Product Demo / Prototype' },
  { value: 'OTHER', label: 'Additional Supporting Document' },
]

function StartupDocuments() {
  const [documents, setDocuments] = useState([])
  const [selectedFiles, setSelectedFiles] = useState({})
  const [uploadingType, setUploadingType] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadDocuments = useCallback(async () => {
    try {
      const response = await startupService.getDocuments()
      setDocuments(response.data)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load documents.')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadDocuments()
  }, [loadDocuments])

  const getDocument = (type) =>
    documents.find((document) => document.documentType === type)

  const handleFileChange = (type, event) => {
    const file = event.target.files?.[0]
    setError('')
    setSuccess('')

    if (!file) return

    const extension = file.name.split('.').pop()?.toLowerCase()

    if (!['pdf', 'jpg', 'jpeg', 'png'].includes(extension)) {
      setError('Only PDF, JPG and PNG files are allowed.')
      event.target.value = ''
      return
    }

    if (file.size === 0 || file.size > MAX_FILE_SIZE) {
      setError('File must be non-empty and no larger than 5 MB.')
      event.target.value = ''
      return
    }

    setSelectedFiles((previous) => ({
      ...previous,
      [type]: file,
    }))
  }

  const handleUpload = async (type) => {
    if (uploadingType) return
    if (uploadingType) return
    const file = selectedFiles[type]

    if (!file) {
      setError('Please select a document before uploading.')
      return
    }

    setError('')
    setSuccess('')
    setUploadingType(type)

    try {
      const formData = new FormData()
      formData.append('documentType', type)
      formData.append('file', file)

      await startupService.uploadDocument(formData)

      setSelectedFiles((previous) => {
        const updated = { ...previous }
        delete updated[type]
        return updated
      })

      setSuccess('Document uploaded successfully and sent for verification.')
      await loadDocuments()
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to upload document.'
      )
    } finally {
      setUploadingType('')
    }
  }

  const renderDocument = (item, required) => {
    const document = getDocument(item.value)
    const selectedFile = selectedFiles[item.value]
    const status = document?.verificationStatus || 'NOT_UPLOADED'
    const canReplace = status === 'REJECTED'
    const canUpload = !document || canReplace

    return (
      <Card key={item.value} className="h-full">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="min-w-0">
            <h3 className="font-semibold text-gray-900">
              {item.label}
              {required && <span className="ml-1 text-red-600">*</span>}
            </h3>
            <p className="mt-1 text-xs text-gray-500">
              {required ? 'Required document' : 'Optional document'}
            </p>
          </div>

          <StatusBadge status={status} />
        </div>

        {document && (
          <div className="mt-4 rounded-lg bg-gray-50 p-3">
            <p className="break-all text-sm font-medium text-gray-800">
              {document.fileName}
            </p>
            <p className="mt-1 text-xs text-gray-500">
              {document.fileSize
                ? `${(document.fileSize / (1024 * 1024)).toFixed(2)} MB`
                : 'File uploaded'}
            </p>

            {document.verificationRemarks && (
              <div className="mt-3 rounded border border-red-200 bg-red-50 p-3">
                <p className="text-xs font-semibold text-red-800">
                  Admin remarks
                </p>
                <p className="mt-1 text-sm text-red-700">
                  {document.verificationRemarks}
                </p>
              </div>
            )}
          </div>
        )}

        {!document && (
          <p className="mt-3 text-sm text-gray-500">
            Not uploaded yet.
          </p>
        )}

        {canUpload && (
          <div className="mt-4 space-y-3">
            {canReplace && (
              <p className="text-sm text-amber-700">
                This document was rejected. Upload a corrected replacement.
              </p>
            )}

            <input
              type="file"
              accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png"
              disabled={Boolean(uploadingType)}
              onChange={(event) => handleFileChange(item.value, event)}
              className="block w-full text-sm text-gray-600 file:mr-3 file:rounded-lg file:border-0 file:bg-gray-100 file:px-3 file:py-2 file:font-medium hover:file:bg-gray-200"
            />

            {selectedFile && (
              <p className="break-all text-xs text-gray-500">
                Selected: {selectedFile.name}
              </p>
            )}

            <Button
              type="button"
              onClick={() => handleUpload(item.value)}
              loading={uploadingType === item.value}
              disabled={!selectedFile || Boolean(uploadingType)}
            >
              {canReplace ? 'Replace Document' : 'Upload Document'}
            </Button>
          </div>
        )}

        {document && !canUpload && (
          <p className="mt-4 text-sm text-gray-500">
            {status === 'VERIFIED'
              ? 'This document has been verified.'
              : 'Waiting for admin verification.'}
          </p>
        )}
      </Card>
    )
  }

  if (loading) {
    return <Loading message="Loading documents..." fullScreen />
  }

  const requiredUploaded = REQUIRED_DOCUMENTS.filter(
    (item) => getDocument(item.value)
  ).length

  const requiredVerified = REQUIRED_DOCUMENTS.filter(
    (item) => getDocument(item.value)?.verificationStatus === 'VERIFIED'
  ).length

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Startup Documents"
        description="Upload your startup registration and supporting documents for admin verification."
      />

      {error && (
        <ErrorMessage
          message={error}
          onClose={() => setError('')}
          className="mb-6"
        />
      )}

      {success && (
        <SuccessMessage
          message={success}
          onClose={() => setSuccess('')}
          className="mb-6"
        />
      )}

      <Card className="mb-8">
        <h2 className="font-semibold text-gray-900">
          Registration Document Progress
        </h2>

        <p className="mt-2 text-sm text-gray-600">
          {requiredUploaded} of {REQUIRED_DOCUMENTS.length} required documents uploaded.
          {' '}
          {requiredVerified} of {REQUIRED_DOCUMENTS.length} verified.
        </p>

        <div className="mt-3 h-2 overflow-hidden rounded-full bg-gray-200">
          <div
            className="h-full rounded-full bg-blue-600 transition-all"
            style={{
              width: `${(requiredVerified / REQUIRED_DOCUMENTS.length) * 100}%`,
            }}
          />
        </div>

        <p className="mt-3 text-xs text-gray-500">
          All five required documents must be verified before your startup profile can be approved.
          DPIIT and MSME certificates are optional.
        </p>
      </Card>

      <section className="mb-10">
        <PageHeader
          title="Required Documents"
          description="All five documents must be uploaded and individually verified."
        />

        <div className="grid gap-5 md:grid-cols-2">
          {REQUIRED_DOCUMENTS.map((item) =>
            renderDocument(item, true)
          )}
        </div>
      </section>

      <section>
        <PageHeader
          title="Optional Supporting Documents"
          description="These documents can strengthen your startup profile but do not block registration approval."
        />

        <div className="grid gap-5 md:grid-cols-2">
          {OPTIONAL_DOCUMENTS.map((item) =>
            renderDocument(item, false)
          )}
        </div>
      </section>

      <div className="mt-8 rounded-lg border border-blue-200 bg-blue-50 p-4 text-sm text-blue-800">
        Accepted formats: PDF, JPG and PNG. Maximum size: 5 MB per document.
        Uploaded documents are stored privately and are accessible only through authorized review workflows.
      </div>

      {documents.length === 0 && (
        <div className="mt-6">
          <EmptyState
            title="No documents uploaded"
            description="Start by uploading the five required registration documents."
          />
        </div>
      )}
    </div>
  )
}

export default StartupDocuments