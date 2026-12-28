import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Building2, Save, Pencil } from 'lucide-react'

import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Button from '../../components/common/Button'
import InputField from '../../components/forms/InputField'
import TextareaField from '../../components/forms/TextareaField'
import SelectField from '../../components/forms/SelectField'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import SuccessMessage from '../../components/common/SuccessMessage'

const initialForm = {
  name: '',
  ministry: '',
  level: '',
  state: '',
  contactEmail: '',
  contactPhone: '',
  description: '',
}

const levelOptions = [
  { value: 'CENTRAL', label: 'Central Government' },
  { value: 'STATE', label: 'State Government' },
  { value: 'LOCAL', label: 'Local Government' },
]

function mapDepartmentToForm(department) {
  return {
    name: department.name || '',
    ministry: department.ministry || '',
    level: department.level || '',
    state: department.state || '',
    contactEmail: department.contactEmail || '',
    contactPhone: department.contactPhone || '',
    description: department.description || '',
  }
}

function GovernmentProfile() {
  const navigate = useNavigate()

  const [form, setForm] = useState(initialForm)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [exists, setExists] = useState(false)
  const [editing, setEditing] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    let isMounted = true

    async function loadProfile() {
      try {
        const response = await governmentService.getMyDepartment()

        if (!isMounted) return

        setForm(mapDepartmentToForm(response.data))
        setExists(true)
      } catch (err) {
        if (!isMounted) return

        const message = err.response?.data?.message

        if (
          err.response?.status === 400 &&
          message === 'Create your department profile first.'
        ) {
          setExists(false)
        } else {
          setError(message || 'Unable to load department profile.')
        }
      } finally {
        if (isMounted) setLoading(false)
      }
    }

    loadProfile()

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
function handleEdit() {
    setEditing(true)
    setError('')
    setSuccess('')
  }

  function handleCancel() {
    setEditing(false)
    setError('')
    setSuccess('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setSuccess('')
    setSaving(true)

    const payload = {
      name: form.name.trim(),
      ministry: form.ministry.trim() || null,
      level: form.level,
      state: form.state.trim() || null,
      contactEmail: form.contactEmail.trim(),
      contactPhone: form.contactPhone.trim() || null,
      description: form.description.trim() || null,
    }

    try {
      if (exists && editing) {
        const response = await governmentService.updateDepartment(payload)
        setForm(mapDepartmentToForm(response.data))
        setEditing(false)
        setSuccess('Department profile updated successfully.')
      } else {
        const response = await governmentService.createDepartment(payload)
        setForm(mapDepartmentToForm(response.data))
        setExists(true)
        setSuccess('Department profile created successfully.')

        setTimeout(() => {
          navigate('/government/dashboard')
        }, 1200)
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to save department profile. Please try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return <Loading message="Loading department profile..." fullScreen />
  }

  const fieldsDisabled = exists && !editing

  return (
    <div className="mx-auto max-w-4xl">
      <PageHeader
        title="Department Profile"
        description="Register and manage your government department details."
      />

      {error && <ErrorMessage message={error} />}
      {success && <SuccessMessage message={success} />}

      <Card>
        <div className="mb-6 flex items-center gap-3">
          <div className="rounded-lg bg-blue-50 p-3 text-blue-600">
            <Building2 size={24} />
          </div>
          <div>
            <h2 className="font-semibold text-gray-900">
              Government Department Information
            </h2>
            <p className="text-sm text-gray-500">
              {editing
                ? 'Update your department information. Verification details are managed separately.'
                : 'Fields marked with * are required.'}
            </p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-5">
          <InputField
            label="Department Name"
            name="name"
            value={form.name}
            onChange={handleChange}
            placeholder="Enter department name"
            maxLength={200}
            required
            disabled={fieldsDisabled}
          />

          <InputField
            label="Ministry"
            name="ministry"
            value={form.ministry}
            onChange={handleChange}
            placeholder="Enter ministry name"
            maxLength={200}
            disabled={fieldsDisabled}
          />

          <SelectField
            label="Government Level"
            name="level"
            value={form.level}
            onChange={handleChange}
            options={levelOptions}
            placeholder="Select government level"
            required
            disabled={fieldsDisabled}
          />

          <InputField
            label="State"
            name="state"
            value={form.state}
            onChange={handleChange}
            placeholder="Enter state or union territory"
            maxLength={60}
            disabled={fieldsDisabled}
          />

          <div className="grid gap-5 sm:grid-cols-2">
            <InputField
              label="Contact Email"
              name="contactEmail"
              type="email"
              value={form.contactEmail}
              onChange={handleChange}
              placeholder="department@example.gov.in"
              maxLength={254}
              required
              disabled={fieldsDisabled}
            />

            <InputField
              label="Contact Phone"
              name="contactPhone"
              type="tel"
              value={form.contactPhone}
              onChange={handleChange}
              placeholder="Enter contact number"
              maxLength={20}
              disabled={fieldsDisabled}
            />
          </div>

          <TextareaField
            label="Department Description"
            name="description"
            value={form.description}
            onChange={handleChange}
            placeholder="Describe your department and its responsibilities..."
            rows={5}
            disabled={fieldsDisabled}
          />

          <div className="flex flex-wrap justify-end gap-3 border-t border-gray-100 pt-5">
            {exists && !editing ? (
              <>
                <Button
                  type="button"
                  variant="secondary"
                  onClick={() => navigate('/government/dashboard')}
                >
                  Back to Dashboard
                </Button>

                <button
                  type="button"
                  onClick={handleEdit}
                  className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-700 px-4 py-2 text-sm font-semibold text-white transition-colors hover:bg-blue-800"
                >
                  <Pencil size={17} />
                  Edit Profile
                </button>
              </>
            ) : (
              <>
                {editing && (
                  <Button
                    type="button"
                    variant="secondary"
                    onClick={handleCancel}
                    disabled={saving}
                  >
                    Cancel
                  </Button>
                )}

                <Button type="submit" loading={saving} disabled={saving}>
                  <Save size={17} />
                  {editing ? 'Save Changes' : 'Save Department Profile'}
                </Button>
              </>
            )}
          </div>
        </form>
      </Card>
    </div>
  )
}

export default GovernmentProfile