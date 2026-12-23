import { Link } from 'react-router-dom'
import {
  ArrowRight,
  Building2,
  Lightbulb,
  ShieldCheck,
  FileCheck,
  Network,
  Target,
} from 'lucide-react'
import heroImage from '../../assets/hero.png'

const features = [
  {
    icon: Building2,
    title: 'Government Challenges',
    description:
      'Government departments can publish problem statements and communicate their innovation needs.',
  },
  {
    icon: Lightbulb,
    title: 'Startup Innovation',
    description:
      'Startups can showcase their products, technologies and solutions for potential opportunities.',
  },
  {
    icon: Network,
    title: 'Smart Connections',
    description:
      'Bring government requirements and startup capabilities together through a unified platform.',
  },
  {
    icon: ShieldCheck,
    title: 'Verified Participation',
    description:
      'Support a trusted ecosystem through document submission and verification workflows.',
  },
]

function HomePage() {
  return (
    <div className="overflow-hidden bg-white">
      {/* Hero Section */}
      <section className="relative bg-gradient-to-br from-blue-50 via-white to-indigo-50">
        <div className="mx-auto grid max-w-7xl items-center gap-12 px-5 py-16 sm:py-20 lg:grid-cols-2 lg:px-8 lg:py-24">
          <div>
            <span className="inline-flex items-center gap-2 rounded-full border border-blue-200 bg-blue-50 px-4 py-2 text-sm font-semibold text-blue-700">
              <Target size={16} />
              Connecting Innovation with Governance
            </span>

            <h1 className="mt-7 text-4xl font-extrabold leading-tight tracking-tight text-gray-900 sm:text-5xl lg:text-6xl">
              Building a Smarter Future Through{' '}
              <span className="text-blue-700">
                Collaboration
              </span>
            </h1>

            <p className="mt-6 max-w-xl text-base leading-8 text-gray-600 sm:text-lg">
              InnovateIndia connects government departments and
              innovative startups through a unified platform
              designed to discover challenges, showcase solutions
              and encourage meaningful collaboration.
            </p>

            <div className="mt-9 flex flex-col gap-3 sm:flex-row">
              <Link
                to="/register"
                className="inline-flex items-center justify-center gap-2 rounded-lg bg-blue-700 px-6 py-3.5 text-sm font-semibold text-white shadow-lg shadow-blue-700/20 transition hover:bg-blue-800"
              >
                Get Started
                <ArrowRight size={18} />
              </Link>

              <Link
                to="/about"
                className="inline-flex items-center justify-center rounded-lg border border-gray-300 bg-white px-6 py-3.5 text-sm font-semibold text-gray-700 transition hover:bg-gray-50"
              >
                Explore Platform
              </Link>
            </div>

            <div className="mt-10 flex flex-wrap gap-x-8 gap-y-4 text-sm text-gray-600">
              <span className="flex items-center gap-2">
                <ShieldCheck size={18} className="text-blue-700" />
                Structured Verification
              </span>

              <span className="flex items-center gap-2">
                <FileCheck size={18} className="text-blue-700" />
                Centralized Platform
              </span>
            </div>
          </div>

          <div className="relative">
            <div className="absolute -inset-5 rounded-3xl bg-blue-200/30 blur-2xl" />

            <img
              src={heroImage}
              alt="Innovation and collaboration"
              className="relative mx-auto w-full max-w-xl rounded-2xl object-contain"
            />
          </div>
        </div>
      </section>

      {/* Introduction Section */}
      <section className="px-5 py-20 lg:px-8">
        <div className="mx-auto max-w-4xl text-center">
          <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
            About the Platform
          </span>

          <h2 className="mt-4 text-3xl font-bold tracking-tight text-gray-900 sm:text-4xl">
            One Platform. Two Ecosystems. Shared Progress.
          </h2>

          <p className="mt-6 text-base leading-8 text-gray-600">
            Government departments have challenges that need
            innovative solutions. Startups bring technologies,
            products and fresh ideas. InnovateIndia provides a
            common digital space to connect these two ecosystems
            and support the innovation journey.
          </p>
        </div>
      </section>

      {/* Features Section */}
      <section className="bg-gray-50 px-5 py-20 lg:px-8">
        <div className="mx-auto max-w-7xl">
          <div className="mx-auto max-w-2xl text-center">
            <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
              What We Offer
            </span>

            <h2 className="mt-4 text-3xl font-bold text-gray-900 sm:text-4xl">
              Designed for Collaborative Innovation
            </h2>

            <p className="mt-4 leading-7 text-gray-600">
              Essential capabilities to support government
              departments, startups and platform administrators.
            </p>
          </div>

          <div className="mt-12 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {features.map((feature) => {
              const Icon = feature.icon

              return (
                <div
                  key={feature.title}
                  className="rounded-xl border border-gray-200 bg-white p-6 transition hover:-translate-y-1 hover:shadow-lg"
                >
                  <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
                    <Icon size={25} />
                  </div>

                  <h3 className="mt-5 text-lg font-bold text-gray-900">
                    {feature.title}
                  </h3>

                  <p className="mt-3 text-sm leading-7 text-gray-600">
                    {feature.description}
                  </p>
                </div>
              )
            })}
          </div>
        </div>
      </section>

      {/* Call to Action */}
      <section className="px-5 py-20 lg:px-8">
        <div className="mx-auto max-w-5xl rounded-2xl bg-blue-800 px-6 py-14 text-center sm:px-12">
          <h2 className="text-3xl font-bold text-white sm:text-4xl">
            Be Part of the Innovation Journey
          </h2>

          <p className="mx-auto mt-5 max-w-2xl leading-7 text-blue-100">
            Join a collaborative ecosystem where government
            challenges meet startup innovation.
          </p>

          <Link
            to="/register"
            className="mt-8 inline-flex items-center gap-2 rounded-lg bg-white px-6 py-3.5 text-sm font-bold text-blue-800 transition hover:bg-blue-50"
          >
            Create Your Account
            <ArrowRight size={18} />
          </Link>
        </div>
      </section>
    </div>
  )
}

export default HomePage
