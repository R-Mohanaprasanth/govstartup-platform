import { useEffect, useState } from 'react'
import startupService from '../../services/startupService'
import Button from '../../components/common/Button'
import Card from '../../components/common/Card'
import EmptyState from '../../components/common/EmptyState'
import ErrorMessage from '../../components/common/ErrorMessage'
import InputField from '../../components/forms/InputField'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'
import SelectField from '../../components/forms/SelectField'
import SuccessMessage from '../../components/common/SuccessMessage'

function StartupDocuments() {
  const [documents, setDocuments] = useState([])
  const [form, setForm] = useState({
    documentType: '',
    fileName: '',
    fileUrl: '',
  })
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    startupService.getDocuments()
      .then((response) => setDocuments(response.data))
      .catch((err) => {
        setError(
          err.response?.data?.message || 'Unable to load documents.'
        )
      })
      .finally(() => setLoading(false))
  }, [])

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')
    setSubmitting(true)

    try {
      await startupService.addDocument({
        documentType: form.documentType,
        fileName: form.fileName.trim(),
        fileUrl: form.fileUrl.trim(),
      })

      setForm({
        documentType: '',
        fileName: '',
        fileUrl: '',
      })

      setSuccess('Document details registered successfully.')

      const response = await startupService.getDocuments()
      setDocuments(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to register document details.'
      )
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <Loading message="Loading documents..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeader
        title="Documents"
        description="Maintain references to your startup's registration and supporting documents."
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

      <Card
        title="Register Document Details"
        description="Provide the document type, file name and a URL where the document can be accessed."
        className="mb-8"
      >
        <div className="mb-5 rounded-lg border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
          This feature currently stores document metadata and links only. It does not upload or store actual files.
        </div>

        <form onSubmit={handleSubmit} className="space-y-5">
          <SelectField
            label="Document Type"
            name="documentType"
            value={form.documentType}
            onChange={handleChange}
            placeholder="Select document type"
            options={[
              { value: 'CERTIFICATE', label: 'Certificate of Incorporation' },
              { value: 'DPIIT', label: 'DPIIT Recognition Certificate' },
              { value: 'PAN', label: 'PAN Card' },
              { value: 'GST', label: 'GST Certificate' },
              { value: 'PITCH_DECK', label: 'Pitch Deck' },
              { value: 'OTHER', label: 'Other Supporting Document' },
            ]}
            required
          />

          <InputField
            label="File Name"
            name="fileName"
            value={form.fileName}
            onChange={handleChange}
            placeholder="e.g. incorporation-certificate.pdf"
            required
            maxLength={255}
          />

          <InputField
            label="Document URL"
            name="fileUrl"
            type="url"
            value={form.fileUrl}
            onChange={handleChange}
            placeholder="https://example.com/document.pdf"
            required
            maxLength={500}
          />

          <div className="flex justify-end">
            <Button type="submit" loading={submitting}>
              Register Document
            </Button>
          </div>
        </form>
      </Card>

      <PageHeader
        title="Your Documents"
        description={`${documents.length} document(s) registered.`}
      />

      {documents.length === 0 ? (
        <Card>
          <EmptyState
            title="No documents registered yet"
            description="Register your first document using the form above."
          />
        </Card>
      ) : (
        <div className="grid gap-4 md:grid-cols-2">
          {documents.map((document) => (
            <Card key={document.id}>
              <h3 className="font-semibold text-gray-900">
                {document.fileName}
              </h3>
              <p className="mt-2 text-sm text-gray-500">
                Type: {document.documentType}
              </p>
              <a
                href={document.fileUrl}
                target="_blank"
                rel="noreferrer"
                className="mt-3 inline-block break-all text-sm font-medium text-blue-600 hover:text-blue-700"
              >
                View document link
              </a>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}

export default StartupDocuments
