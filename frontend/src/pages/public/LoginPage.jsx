import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { LockKeyhole, ArrowRight } from 'lucide-react'
import { useAuth } from '../../context/useAuth'
import Button from '../../components/common/Button'
import InputField from '../../components/forms/InputField'
import ErrorMessage from '../../components/common/ErrorMessage'

const roleDashboard = {
  GOVERNMENT: '/government/dashboard',
  STARTUP: '/startup/dashboard',
  ADMIN: '/admin/dashboard',
}

function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()

  const [formData, setFormData] = useState({
    email: '',
    password: '',
  })

  const [error, setError] = useState('')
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
    setLoading(true)

    try {
      const user = await login({
        email: formData.email.trim(),
        password: formData.password,
      })

      const dashboard = roleDashboard[user.role]

      if (!dashboard) {
        setError('Your account has an unsupported role. Please contact the administrator.')
        return
      }

      const requestedPath = location.state?.from?.pathname

      if (
        requestedPath &&
        requestedPath.startsWith('/') &&
        !requestedPath.startsWith('//')
      ) {
        const rolePrefix = `/${user.role.toLowerCase()}`

        if (requestedPath.startsWith(`${rolePrefix}/`) || requestedPath === rolePrefix) {
          navigate(requestedPath, { replace: true })
          return
        }
      }

      navigate(dashboard, { replace: true })
    } catch (err) {
      const message = err.response?.data?.message

      setError(
        message || 'Login failed. Please check your email and password.'
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="flex min-h-[calc(100vh-72px)] items-center justify-center bg-gray-50 px-5 py-12">
      <div className="grid w-full max-w-5xl overflow-hidden rounded-2xl border border-gray-200 bg-white shadow-xl md:grid-cols-2">

        {/* Login Information */}
        <div className="hidden flex-col justify-center bg-blue-800 p-12 text-white md:flex">
          <div className="flex h-14 w-14 items-center justify-center rounded-xl bg-white/15">
            <LockKeyhole size={30} />
          </div>

          <h1 className="mt-8 text-3xl font-bold leading-tight">
            Welcome Back to InnovateIndia
          </h1>

          <p className="mt-5 leading-8 text-blue-100">
            Sign in to access your workspace, manage your
            activities and participate in the government–startup
            innovation ecosystem.
          </p>

          <div className="mt-10 border-t border-white/20 pt-6">
            <p className="text-sm text-blue-100">
              One platform connecting government requirements
              with startup innovation.
            </p>
          </div>
        </div>

        {/* Login Form */}
        <div className="p-7 sm:p-10 md:p-12">
          <div className="mb-8">
            <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
              Account Login
            </span>

            <h2 className="mt-3 text-3xl font-bold text-gray-900">
              Sign In
            </h2>

            <p className="mt-2 text-sm text-gray-500">
              Enter your registered email and password.
            </p>
          </div>

          {error && (
            <ErrorMessage
              message={error}
              onClose={() => setError('')}
              className="mb-6"
            />
          )}

          <form onSubmit={handleSubmit} className="space-y-6">
            <InputField
              label="Email Address"
              name="email"
              type="email"
              placeholder="you@example.com"
              value={formData.email}
              onChange={handleChange}
              required
              autoComplete="email"
            />

            <InputField
              label="Password"
              name="password"
              type="password"
              placeholder="Enter your password"
              value={formData.password}
              onChange={handleChange}
              required
              autoComplete="current-password"
            />

            <Button
              type="submit"
              loading={loading}
              disabled={loading}
              className="w-full"
              size="large"
            >
              Sign In
              {!loading && <ArrowRight size={18} />}
            </Button>
          </form>

          <p className="mt-8 text-center text-sm text-gray-600">
            Don't have an account?{' '}
            <Link
              to="/register"
              className="font-semibold text-blue-700 hover:text-blue-800"
            >
              Create an account
            </Link>
          </p>
        </div>
      </div>
    </div>
  )
}

export default LoginPage
