import { useEffect, useState } from 'react'
import startupService from '../../services/startupService'
import Button from '../../components/common/Button'
import Card from '../../components/common/Card'
import ErrorMessage from '../../components/common/ErrorMessage'
import InputField from '../../components/forms/InputField'
import TextareaField from '../../components/forms/TextareaField'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'
import SuccessMessage from '../../components/common/SuccessMessage'

const initialForm = {
  name: '',
  registrationNumber: '',
  dpiitNumber: '',
  sector: '',
  foundedYear: '',
  teamSize: '',
  city: '',
  state: '',
  website: '',
  description: '',
}

const mapProfileToForm = (profile) => ({
  name: profile.name || '',
  registrationNumber: profile.registrationNumber || '',
  dpiitNumber: profile.dpiitNumber || '',
  sector: profile.sector || '',
  foundedYear: profile.foundedYear?.toString() || '',
  teamSize: profile.teamSize?.toString() || '',
  city: profile.city || '',
  state: profile.state || '',
  website: profile.website || '',
  description: profile.description || '',
})

function StartupProfile() {
  const [profile, setProfile] = useState(null)
  const [form, setForm] = useState(initialForm)
  const [editing, setEditing] = useState(false)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  useEffect(() => {
    const loadProfile = async () => {
      try {
        const response = await startupService.getMyProfile()
        setProfile(response.data)
        setForm(mapProfileToForm(response.data))
      } catch (err) {
        const message = err.response?.data?.message || ''

        if (
          err.response?.status === 400 &&
          message.includes('Create your startup profile first')
        ) {
          setProfile(null)
        } else {
          setError(message || 'Unable to load startup profile.')
        }
      } finally {
        setLoading(false)
      }
    }

    loadProfile()
  }, [])

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  const handleEdit = () => {
    setForm(mapProfileToForm(profile))
    setEditing(true)
    setError('')
    setSuccess('')
  }

  const handleCancel = () => {
    setForm(mapProfileToForm(profile))
    setEditing(false)
    setError('')
    setSuccess('')
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')
    setSubmitting(true)

    const payload = {
      ...form,
      name: form.name.trim(),
      registrationNumber: form.registrationNumber.trim(),
      dpiitNumber: form.dpiitNumber.trim() || null,
      sector: form.sector.trim(),
      foundedYear: form.foundedYear ? Number(form.foundedYear) : null,
      teamSize: form.teamSize ? Number(form.teamSize) : null,
      city: form.city.trim() || null,
      state: form.state.trim() || null,
      website: form.website.trim() || null,
      description: form.description.trim(),
    }

    try {
      const response = editing
        ? await startupService.updateProfile(payload)
        : await startupService.createProfile(payload)

      setProfile(response.data)
      setForm(mapProfileToForm(response.data))
      setEditing(false)
      setSuccess(
        editing
          ? 'Startup profile updated successfully.'
          : 'Startup profile created successfully.'
      )
    } catch (err) {
      setError(
        err.response?.data?.message ||
        `Unable to ${editing ? 'update' : 'create'} startup profile. Please check your details.`
      )
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <Loading message="Loading startup profile..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeader
        title="Startup Profile"
        description="Manage your startup registration and organisation details."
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

      {profile && !editing ? (
        <Card title="Startup Information" description="Your registered startup details.">
          <div className="grid gap-6 sm:grid-cols-2">
            {[
              ['Startup Name', profile.name],
              ['Registration Number', profile.registrationNumber],
              ['DPIIT Number', profile.dpiitNumber],
              ['Sector', profile.sector],
              ['Founded Year', profile.foundedYear],
              ['Team Size', profile.teamSize],
              ['City', profile.city],
              ['State', profile.state],
              ['Website', profile.website],
            ].map(([label, value]) => (
              <div key={label}>
                <p className="text-sm text-gray-500">{label}</p>
                <p className="mt-1 font-medium text-gray-900">
                  {value || 'Not provided'}
                </p>
              </div>
            ))}

            <div className="sm:col-span-2">
              <p className="text-sm text-gray-500">Description</p>
              <p className="mt-1 whitespace-pre-wrap text-gray-900">
                {profile.description || 'Not provided'}
              </p>
            </div>
          </div>

          <div className="mt-6 flex justify-end">
            <Button onClick={handleEdit}>Edit Profile</Button>
          </div>
        </Card>
      ) : (
        <Card
          title={profile ? 'Edit Startup Profile' : 'Create Startup Profile'}
          description={
            profile
              ? 'Update your organisation details. Verification information is managed separately.'
              : 'Enter your organisation details to get started.'
          }
        >
          <form onSubmit={handleSubmit} className="space-y-6">
            <div className="grid gap-5 sm:grid-cols-2">
              <InputField
                label="Startup Name"
                name="name"
                value={form.name}
                onChange={handleChange}
                placeholder="Enter startup name"
                required
                maxLength={200}
              />

              <InputField
                label="Registration Number"
                name="registrationNumber"
                value={form.registrationNumber}
                onChange={handleChange}
                placeholder="Enter registration number"
                required
                maxLength={50}
              />

              <InputField
                label="DPIIT Number"
                name="dpiitNumber"
                value={form.dpiitNumber}
                onChange={handleChange}
                placeholder="Enter DPIIT number (optional)"
                maxLength={30}
              />

              <InputField
                label="Sector"
                name="sector"
                value={form.sector}
                onChange={handleChange}
                placeholder="e.g. Artificial Intelligence"
                required
                maxLength={100}
              />

              <InputField
                label="Founded Year"
                name="foundedYear"
                type="number"
                value={form.foundedYear}
                onChange={handleChange}
                placeholder="e.g. 2024"
                min={1900}
                max={2100}
              />

              <InputField
                label="Team Size"
                name="teamSize"
                type="number"
                value={form.teamSize}
                onChange={handleChange}
                placeholder="Number of employees"
                min={1}
              />

              <InputField
                label="City"
                name="city"
                value={form.city}
                onChange={handleChange}
                placeholder="Enter city"
                maxLength={80}
              />

              <InputField
                label="State"
                name="state"
                value={form.state}
                onChange={handleChange}
                placeholder="Enter state"
                maxLength={60}
              />

              <div className="sm:col-span-2">
                <InputField
                  label="Website"
                  name="website"
                  type="url"
                  value={form.website}
                  onChange={handleChange}
                  placeholder="https://example.com"
                  maxLength={255}
                />
              </div>

              <div className="sm:col-span-2">
                <TextareaField
                  label="Startup Description"
                  name="description"
                  value={form.description}
                  onChange={handleChange}
                  placeholder="Describe your startup, its mission and solutions..."
                  rows={5}
                  required
                />
              </div>
            </div>

            <div className="flex justify-end gap-3">
              {editing && (
                <Button
                  type="button"
                  variant="secondary"
                  onClick={handleCancel}
                  disabled={submitting}
                >
                  Cancel
                </Button>
              )}

              <Button type="submit" loading={submitting} disabled={submitting}>
                {editing ? 'Save Changes' : 'Create Startup Profile'}
              </Button>
            </div>
          </form>
        </Card>
      )}
    </div>
  )
}

export default StartupProfile