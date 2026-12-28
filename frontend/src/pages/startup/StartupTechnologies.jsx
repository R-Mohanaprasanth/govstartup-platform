import { useEffect, useState } from 'react'
import startupService from '../../services/startupService'
import Button from '../../components/common/Button'
import Card from '../../components/common/Card'
import EmptyState from '../../components/common/EmptyState'
import ErrorMessage from '../../components/common/ErrorMessage'
import InputField from '../../components/forms/InputField'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'
import SuccessMessage from '../../components/common/SuccessMessage'

function StartupTechnologies() {
  const [technologies, setTechnologies] = useState([])
  const [technologyName, setTechnologyName] = useState('')
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    startupService.getTechnologies()
      .then((response) => setTechnologies(response.data))
      .catch((err) => {
        setError(
          err.response?.data?.message || 'Unable to load technologies.'
        )
      })
      .finally(() => setLoading(false))
  }, [])

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')

    if (!technologyName.trim()) {
      setError('Enter a valid technology name.')
      return
    }

    setSubmitting(true)

    try {
      await startupService.addTechnology({
        technologyName: technologyName.trim(),
      })

      setTechnologyName('')
      setSuccess('Technology added successfully.')

      const response = await startupService.getTechnologies()
      setTechnologies(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to add technology.'
      )
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <Loading message="Loading technologies..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeader
        title="Technologies"
        description="Showcase the technologies and technical capabilities used by your startup."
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
        title="Add Technology"
        description="Add a technology, framework, platform or technical capability."
        className="mb-8"
      >
        <form onSubmit={handleSubmit} className="flex flex-col gap-4 sm:flex-row sm:items-end">
          <div className="flex-1">
            <InputField
              label="Technology Name"
              name="technologyName"
              value={technologyName}
              onChange={(event) => setTechnologyName(event.target.value)}
              placeholder="e.g. Java, Python, Machine Learning"
              required
              maxLength={100}
            />
          </div>

          <Button type="submit" loading={submitting} disabled={submitting}>
            Add Technology
          </Button>
        </form>
      </Card>

      <PageHeader
        title="Your Technologies"
        description={`${technologies.length} technology/technologies registered.`}
      />

      {technologies.length === 0 ? (
        <Card>
          <EmptyState
            title="No technologies added yet"
            description="Add your startup's first technology using the form above."
          />
        </Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {technologies.map((technology) => (
            <Card key={technology.id}>
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-blue-50 text-blue-600">
                  <span className="text-lg font-bold">T</span>
                </div>
                <h3 className="font-semibold text-gray-900">
                  {technology.technologyName}
                </h3>
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}

export default StartupTechnologies
