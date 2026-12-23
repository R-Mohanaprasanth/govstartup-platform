import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'

import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import InputField from '../../components/forms/InputField'
import TextareaField from '../../components/forms/TextareaField'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import SuccessMessage from '../../components/common/SuccessMessage'

const initialForm = {
  title: '',
  description: '',
  domain: '',
  budgetMin: '',
  budgetMax: '',
  deadline: '',
}

function CreateProblemPage() {
  const navigate = useNavigate()

  const [departmentId, setDepartmentId] = useState('')
  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    let isMounted = true

    async function loadDepartment() {
      try {
        const response = await governmentService.getMyDepartment()

        if (isMounted) {
          setDepartmentId(response.data.id)
        }
      } catch (err) {
        if (isMounted) {
          setError(
            err.response?.data?.message ||
            'Unable to load your department profile.'
          )
        }
      } finally {
        if (isMounted) setLoading(false)
      }
    }

    loadDepartment()

    return () => {
      isMounted = false
    }
  }, [])

  function handleChange(event) {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')

    if (!departmentId) {
      setError('A valid department profile is required.')
      return
    }

    if (
      form.budgetMin !== '' &&
      form.budgetMax !== '' &&
      Number(form.budgetMin) > Number(form.budgetMax)
    ) {
      setError('Minimum budget cannot exceed maximum budget.')
      return
    }

    setSaving(true)

    try {
      const payload = {
        departmentId,
        title: form.title.trim(),
        description: form.description.trim(),
        domain: form.domain.trim(),
        budgetMin: form.budgetMin === '' ? null : Number(form.budgetMin),
        budgetMax: form.budgetMax === '' ? null : Number(form.budgetMax),
        deadline: form.deadline || null,
      }

      await governmentService.createProblem(payload)

      setSuccess('Problem statement published successfully.')

      setTimeout(() => {
        navigate('/government/problems')
      }, 1200)
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to publish problem statement. Please try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <Loading message="Loading department information..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-4xl">
      <PageHeader
        title="Create Problem Statement"
        description="Publish a government challenge for startups to solve."
      />

      {error && <ErrorMessage message={error} />}
      {success && <SuccessMessage message={success} />}

      <Card title="Problem Details">
        <form onSubmit={handleSubmit} className="space-y-5">
          <InputField
            label="Problem Title"
            name="title"
            value={form.title}
            onChange={handleChange}
            placeholder="Enter a clear problem title"
            maxLength={200}
            required
          />

          <TextareaField
            label="Problem Description"
            name="description"
            value={form.description}
            onChange={handleChange}
            placeholder="Describe the challenge, current situation, and expected outcome..."
            rows={6}
            required
          />

          <InputField
            label="Domain"
            name="domain"
            value={form.domain}
            onChange={handleChange}
            placeholder="e.g. Healthcare, Agriculture, Education"
            maxLength={100}
            required
          />

          <div className="grid gap-5 sm:grid-cols-2">
            <InputField
              label="Minimum Budget (₹)"
              name="budgetMin"
              type="number"
              value={form.budgetMin}
              onChange={handleChange}
              placeholder="Optional"
              min="0"
              step="0.01"
            />

            <InputField
              label="Maximum Budget (₹)"
              name="budgetMax"
              type="number"
              value={form.budgetMax}
              onChange={handleChange}
              placeholder="Optional"
              min="0"
              step="0.01"
            />
          </div>

          <InputField
            label="Submission Deadline"
            name="deadline"
            type="date"
            value={form.deadline}
            onChange={handleChange}
            min={new Date().toLocaleDateString('en-CA')}
          />

          <div className="flex justify-end gap-3 border-t border-gray-100 pt-5">
            <Button
              type="button"
              variant="secondary"
              onClick={() => navigate('/government/dashboard')}
            >
              Cancel
            </Button>

            <Button
              type="submit"
              loading={saving}
              disabled={saving || !departmentId}
            >
              Publish Problem
            </Button>
          </div>
        </form>
      </Card>
    </div>
  )
}

export default CreateProblemPage
