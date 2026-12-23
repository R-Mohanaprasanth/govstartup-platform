import {
  Building2,
  Lightbulb,
  ShieldCheck,
  FileText,
  Users,
  Package,
  Cpu,
  Search,
  ClipboardCheck,
  LockKeyhole,
  ArrowRight,
} from 'lucide-react'
import { Link } from 'react-router-dom'

const governmentFeatures = [
  'Create and publish problem statements',
  'Manage department profile information',
  'Communicate innovation requirements',
  'Review startup-related information',
]

const startupFeatures = [
  'Create and manage startup profiles',
  'Showcase products and solutions',
  'Present technology capabilities',
  'Submit documents for verification',
]

const adminFeatures = [
  'Manage platform users',
  'Review submitted documents',
  'Manage verification workflows',
  'Monitor platform activities',
]

const capabilities = [
  {
    icon: FileText,
    title: 'Problem Statements',
    description:
      'A structured space for government departments to publish challenges and requirements.',
  },
  {
    icon: Package,
    title: 'Product Showcase',
    description:
      'A dedicated area for startups to present their products and innovative solutions.',
  },
  {
    icon: Cpu,
    title: 'Technology Profiles',
    description:
      'Startups can describe their technical expertise and technology capabilities.',
  },
  {
    icon: ClipboardCheck,
    title: 'Document Verification',
    description:
      'Support document submission and administrative verification processes.',
  },
  {
    icon: Search,
    title: 'Discovery and Matching',
    description:
      'Support the discovery of relevant startup capabilities for government requirements.',
  },
  {
    icon: LockKeyhole,
    title: 'Role-Based Access',
    description:
      'Provide separate workspaces and permissions for Government, Startup and Admin users.',
  },
]

function FeatureGroup({ title, icon: Icon, features }) {
  return (
    <div className="rounded-2xl border border-gray-200 bg-white p-7 shadow-sm">
      <div className="flex items-center gap-3">
        <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
          <Icon size={25} />
        </div>

        <h3 className="text-xl font-bold text-gray-900">
          {title}
        </h3>
      </div>

      <ul className="mt-7 space-y-4">
        {features.map((feature) => (
          <li
            key={feature}
            className="flex items-start gap-3 text-sm leading-6 text-gray-600"
          >
            <ShieldCheck
              size={18}
              className="mt-0.5 shrink-0 text-green-600"
            />
            {feature}
          </li>
        ))}
      </ul>
    </div>
  )
}

function FeaturesPage() {
  return (
    <div className="bg-white">
      {/* Hero */}
      <section className="bg-gradient-to-br from-blue-50 to-indigo-100 px-5 py-20 text-center">
        <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
          Platform Features
        </span>

        <h1 className="mx-auto mt-5 max-w-3xl text-4xl font-extrabold tracking-tight text-gray-900 sm:text-5xl">
          Everything Needed to Connect Innovation
        </h1>

        <p className="mx-auto mt-6 max-w-2xl text-base leading-8 text-gray-600">
          Explore the capabilities designed to support
          government departments, startups and platform
          administrators.
        </p>
      </section>

      {/* Role-Based Features */}
      <section className="mx-auto max-w-7xl px-5 py-20 lg:px-8">
        <div className="text-center">
          <h2 className="text-3xl font-bold text-gray-900">
            Features by User Role
          </h2>

          <p className="mt-4 text-gray-600">
            Dedicated capabilities for every participant.
          </p>
        </div>

        <div className="mt-12 grid gap-7 lg:grid-cols-3">
          <FeatureGroup
            title="Government"
            icon={Building2}
            features={governmentFeatures}
          />

          <FeatureGroup
            title="Startup"
            icon={Lightbulb}
            features={startupFeatures}
          />

          <FeatureGroup
            title="Admin"
            icon={Users}
            features={adminFeatures}
          />
        </div>
      </section>

      {/* Platform Capabilities */}
      <section className="bg-gray-50 px-5 py-20 lg:px-8">
        <div className="mx-auto max-w-7xl">
          <div className="text-center">
            <h2 className="text-3xl font-bold text-gray-900">
              Core Platform Capabilities
            </h2>

            <p className="mt-4 text-gray-600">
              The building blocks of the InnovateIndia ecosystem.
            </p>
          </div>

          <div className="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
            {capabilities.map((item) => {
              const Icon = item.icon

              return (
                <div
                  key={item.title}
                  className="rounded-xl border border-gray-200 bg-white p-6 transition hover:shadow-md"
                >
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
                    <Icon size={24} />
                  </div>

                  <h3 className="mt-5 text-lg font-bold text-gray-900">
                    {item.title}
                  </h3>

                  <p className="mt-3 text-sm leading-7 text-gray-600">
                    {item.description}
                  </p>
                </div>
              )
            })}
          </div>
        </div>
      </section>

      {/* CTA */}
      <section className="px-5 py-20 text-center">
        <h2 className="text-3xl font-bold text-gray-900">
          Ready to Explore InnovateIndia?
        </h2>

        <p className="mt-4 text-gray-600">
          Join the platform and become part of the innovation ecosystem.
        </p>

        <Link
          to="/register"
          className="mt-8 inline-flex items-center gap-2 rounded-lg bg-blue-700 px-6 py-3.5 text-sm font-semibold text-white transition hover:bg-blue-800"
        >
          Get Started
          <ArrowRight size={18} />
        </Link>
      </section>
    </div>
  )
}

export default FeaturesPage
