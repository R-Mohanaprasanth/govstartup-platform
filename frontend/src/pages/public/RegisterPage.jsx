import { useState } from 'react'
import { Link } from 'react-router-dom'
import { UserPlus, ArrowRight, ShieldCheck } from 'lucide-react'
import api from '../../services/api'
import InputField from '../../components/forms/InputField'
import SelectField from '../../components/forms/SelectField'
import Button from '../../components/common/Button'
import ErrorMessage from '../../components/common/ErrorMessage'
import SuccessMessage from '../../components/common/SuccessMessage'

const roleOptions = [
  { value: 'GOVERNMENT', label: 'Government Department' },
  { value: 'STARTUP', label: 'Startup' },
]

function RegisterPage() {
  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    password: '',
    role: '',
  })

  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [loading, setLoading] = useState(false)

  const handleChange = (event) => {
    const { name, value } = event.target

    setFormData((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')
    setLoading(true)

    try {
      const response = await api.post('/auth/register', {
        fullName: formData.fullName.trim(),
        email: formData.email.trim(),
        password: formData.password,
        role: formData.role,
      })

      setSuccess(
        `Account created successfully for ${response.data.fullName}. You can now sign in.`
      )

      setFormData({
        fullName: '',
        email: '',
        password: '',
        role: '',
      })
    } catch (err) {
      const message = err.response?.data?.message

      setError(
        message || 'Registration failed. Please check your details and try again.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-[calc(100vh-72px)] items-center justify-center bg-gray-50 px-5 py-12">
      <div className="grid w-full max-w-5xl overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-xl md:grid-cols-2">
        <div className="hidden flex-col justify-center bg-blue-800 p-12 text-white md:flex">
          <div className="flex h-14 w-14 items-center justify-center rounded-xl bg-white/15">
            <UserPlus size={30} />
          </div>

          <h1 className="mt-8 text-3xl font-bold leading-tight">
            Join the InnovateIndia Ecosystem
          </h1>

          <p className="mt-5 leading-8 text-blue-100">
            Connect government requirements with startup innovation.
            Create your account and become part of a collaborative
            innovation platform.
          </p>

          <div className="mt-10 flex items-center gap-3 border-t border-white/20 pt-6">
            <ShieldCheck size={22} />
            <p className="text-sm text-blue-100">
              Separate workspaces for government departments and startups.
            </p>
          </div>
        </div>

        <div className="p-7 sm:p-10 md:p-12">
          <div className="mb-8">
            <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
              Create Account
            </span>
            <h2 className="mt-3 text-3xl font-bold text-gray-900">
              Get Started
            </h2>
            <p className="mt-2 text-sm text-gray-500">
              Enter your details to create an account.
            </p>
          </div>

          {error && (
            <ErrorMessage
              message={error}
              onClose={() => setError('')}
              className="mb-5"
            />
          )}

          {success && (
            <SuccessMessage
              message={success}
              className="mb-5"
            />
          )}

          <form onSubmit={handleSubmit} className="space-y-5">
            <InputField
              label="Full Name"
              name="fullName"
              placeholder="Enter your full name"
              value={formData.fullName}
              onChange={handleChange}
              required
              maxLength={120}
              autoComplete="name"
            />

            <InputField
              label="Email Address"
              name="email"
              type="email"
              placeholder="you@example.com"
              value={formData.email}
              onChange={handleChange}
              required
              maxLength={254}
              autoComplete="email"
            />

            <InputField
              label="Password"
              name="password"
              type="password"
              placeholder="Create a password"
              value={formData.password}
              onChange={handleChange}
              required
              minLength={8}
              maxLength={72}
              autoComplete="new-password"
            />

            <p className="-mt-3 text-xs text-gray-500">
              Password must contain 8 to 72 characters.
            </p>

            <SelectField
              label="Account Type"
              name="role"
              value={formData.role}
              onChange={handleChange}
              options={roleOptions}
              placeholder="Select your account type"
              required
            />

            <Button
              type="submit"
              loading={loading}
              disabled={loading}
              className="w-full"
              size="large"
            >
              Create Account
              {!loading && <ArrowRight size={18} />}
            </Button>
          </form>

          <p className="mt-8 text-center text-sm text-gray-600">
            Already have an account?{' '}
            <Link
              to="/login"
              className="font-semibold text-blue-700 hover:text-blue-800"
            >
              Sign in
            </Link>
          </p>
        </div>
      </div>
    </div>
  )
}

export default RegisterPage
