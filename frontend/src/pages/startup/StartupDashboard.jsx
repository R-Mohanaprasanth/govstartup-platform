import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Building2,
  Cpu,
  FileText,
  Package,
  ArrowRight,
} from 'lucide-react'
import startupService from '../../services/startupService'
import Card from '../../components/common/Card'
import ErrorMessage from '../../components/common/ErrorMessage'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'

function StartupDashboard() {
  const [data, setData] = useState({
    profile: null,
    products: [],
    technologies: [],
    documents: [],
    proposals: [],
  })
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      startupService.getMyProfile(),
      startupService.getProducts(),
      startupService.getTechnologies(),
      startupService.getDocuments(),
      startupService.getProposals(),
    ])
      .then(([profile, products, technologies, documents, proposals]) => {
        setData({
          profile: profile.data,
          products: products.data,
          technologies: technologies.data,
          documents: documents.data,
          proposals: proposals.data || [],
        })
      })
      .catch((err) => {
        setError(
          err.response?.data?.message ||
          'Unable to load startup dashboard.'
        )
      })
      .finally(() => setLoading(false))
  }, [])

  if (loading) {
    return <Loading message="Loading startup dashboard..." fullScreen />
  }

  const statistics = [
    {
      label: 'Products',
      value: data.products.length,
      icon: Package,
      color: 'bg-blue-50 text-blue-600',
      path: '/startup/products',
    },
    {
      label: 'Technologies',
      value: data.technologies.length,
      icon: Cpu,
      color: 'bg-purple-50 text-purple-600',
      path: '/startup/technologies',
    },
    {
      label: 'Documents',
      value: data.documents.length,
      icon: FileText,
      color: 'bg-amber-50 text-amber-600',
      path: '/startup/documents',
    },
  ]

  const quickLinks = [
    {
      title: 'Startup Profile',
      description: 'View your organisation information.',
      path: '/startup/profile',
    },
    {
      title: 'Manage Products',
      description: 'Register and showcase your solutions.',
      path: '/startup/products',
    },
    {
      title: 'Manage Technologies',
      description: 'Showcase your technical capabilities.',
      path: '/startup/technologies',
    },
    {
      title: 'Manage Documents',
      description: 'Maintain your supporting document references.',
      path: '/startup/documents',
    },
  ]

  return (
    <div className="mx-auto max-w-6xl">
      <PageHeader
        title="Startup Dashboard"
        description="Overview of your startup profile, products and capabilities."
      />

      {error && (
        <ErrorMessage
          message={error}
          onClose={() => setError('')}
          className="mb-6"
        />
      )}

      {data.profile && (
        <Card className="mb-8">
          <div className="flex items-start gap-4">
            <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
              <Building2 size={24} />
            </div>
            <div className="min-w-0 flex-1">
              <h2 className="text-xl font-bold text-gray-900">
                Welcome, {data.profile.name}
              </h2>
              <p className="mt-1 text-sm text-gray-500">
                {data.profile.sector}
                {data.profile.city ? ` • ${data.profile.city}` : ''}
                {data.profile.state ? `, ${data.profile.state}` : ''}
              </p>
              <Link
                to="/startup/profile"
                className="mt-3 inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:text-blue-700"
              >
                View Startup Profile <ArrowRight size={16} />
              </Link>
            </div>
          </div>
        </Card>
      )}

      <div className="mb-8 grid gap-5 sm:grid-cols-2 lg:grid-cols-3">
        {statistics.map((item) => {
          const Icon = item.icon

          return (
            <Link key={item.label} to={item.path}>
              <Card className="transition-shadow hover:shadow-md">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-gray-500">
                      Total {item.label}
                    </p>
                    <p className="mt-2 text-3xl font-bold text-gray-900">
                      {item.value}
                    </p>
                  </div>
                  <div className={`flex h-12 w-12 items-center justify-center rounded-xl ${item.color}`}>
                    <Icon size={24} />
                  </div>
                </div>
              </Card>
            </Link>
          )
        })}
      </div>

      <Card className="mb-8">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div>
            <h2 className="font-semibold text-gray-900">Proposal Progress</h2>
            <p className="mt-1 text-sm text-gray-500">
              Track submissions and Government review decisions.
            </p>
          </div>
          <Link to="/startup/proposals" className="text-sm font-semibold text-blue-600 hover:text-blue-700">
            View My Proposals <ArrowRight size={15} className="inline" />
          </Link>
        </div>
        <div className="mt-4 grid gap-3 sm:grid-cols-4">
          {[
            ['Submitted', data.proposals.filter((item) => item.status === 'SUBMITTED').length],
            ['Under Review', data.proposals.filter((item) => item.status === 'UNDER_REVIEW').length],
            ['Revision', data.proposals.filter((item) => item.status === 'REVISION_REQUESTED').length],
            ['Accepted', data.proposals.filter((item) => item.status === 'ACCEPTED').length],
          ].map(([label, value]) => (
            <div key={label} className="rounded-lg bg-gray-50 p-3">
              <p className="text-xs text-gray-500">{label}</p>
              <p className="mt-1 text-2xl font-bold text-gray-900">{value}</p>
            </div>
          ))}
        </div>
      </Card>

      <div className="grid gap-6 lg:grid-cols-2">
        <Card title="Recently Added Products">
          {data.products.length === 0 ? (
            <p className="text-sm text-gray-500">
              No products registered yet.
            </p>
          ) : (
            <div className="space-y-4">
              {data.products.slice(-5).reverse().map((product) => (
                <div
                  key={product.id}
                  className="border-b border-gray-100 pb-3 last:border-0 last:pb-0"
                >
                  <p className="font-medium text-gray-900">
                    {product.name}
                  </p>
                  <p className="mt-1 text-sm text-gray-500">
                    {product.stage}
                  </p>
                </div>
              ))}
            </div>
          )}

          <Link
            to="/startup/products"
            className="mt-5 inline-flex items-center gap-2 text-sm font-semibold text-blue-600 hover:text-blue-700"
          >
            View all products <ArrowRight size={16} />
          </Link>
        </Card>

        <Card title="Quick Actions">
          <div className="space-y-4">
            {quickLinks.map((item) => (
              <Link
                key={item.path}
                to={item.path}
                className="flex items-center justify-between gap-3 rounded-lg border border-gray-100 p-3 transition-colors hover:bg-gray-50"
              >
                <div>
                  <p className="font-medium text-gray-900">
                    {item.title}
                  </p>
                  <p className="mt-1 text-sm text-gray-500">
                    {item.description}
                  </p>
                </div>
                <ArrowRight
                  size={18}
                  className="shrink-0 text-gray-400"
                />
              </Link>
            ))}
          </div>
        </Card>
      </div>
    </div>
  )
}

export default StartupDashboard
