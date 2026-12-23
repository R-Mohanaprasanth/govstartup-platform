import {
  Target,
  Eye,
  Users,
  Lightbulb,
  Building2,
  ShieldCheck,
} from 'lucide-react'

const objectives = [
  {
    icon: Building2,
    title: 'Empower Government',
    description:
      'Help government departments communicate their challenges and discover potential technology solutions.',
  },
  {
    icon: Lightbulb,
    title: 'Support Startups',
    description:
      'Provide startups with an opportunity to showcase their innovations, products and technical capabilities.',
  },
  {
    icon: Users,
    title: 'Enable Collaboration',
    description:
      'Create a common environment where public-sector requirements and startup expertise can connect.',
  },
  {
    icon: ShieldCheck,
    title: 'Build Trust',
    description:
      'Encourage structured participation through account management and document verification.',
  },
]

function AboutPage() {
  return (
    <div className="bg-white">
      {/* Page Hero */}
      <section className="bg-gradient-to-br from-blue-50 to-indigo-100 px-5 py-20 text-center">
        <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
          About InnovateIndia
        </span>

        <h1 className="mx-auto mt-5 max-w-3xl text-4xl font-extrabold tracking-tight text-gray-900 sm:text-5xl">
          Connecting Public Challenges with Private Innovation
        </h1>

        <p className="mx-auto mt-6 max-w-2xl text-base leading-8 text-gray-600">
          A unified digital platform designed to encourage
          collaboration between government departments and
          innovative startups.
        </p>
      </section>

      {/* Mission and Vision */}
      <section className="mx-auto grid max-w-7xl gap-8 px-5 py-20 md:grid-cols-2 lg:px-8">
        <div className="rounded-2xl border border-gray-200 p-8 shadow-sm">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
            <Target size={26} />
          </div>

          <h2 className="mt-6 text-2xl font-bold text-gray-900">
            Our Mission
          </h2>

          <p className="mt-4 leading-8 text-gray-600">
            To provide an accessible and structured platform
            where government departments can identify
            innovation needs and startups can present
            relevant solutions, helping bridge the gap between
            public challenges and emerging technologies.
          </p>
        </div>

        <div className="rounded-2xl border border-gray-200 p-8 shadow-sm">
          <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-indigo-50 text-indigo-700">
            <Eye size={26} />
          </div>

          <h2 className="mt-6 text-2xl font-bold text-gray-900">
            Our Vision
          </h2>

          <p className="mt-4 leading-8 text-gray-600">
            To contribute to a collaborative innovation
            ecosystem where technology-driven startups and
            public institutions can work together towards
            practical solutions and improved public services.
          </p>
        </div>
      </section>

      {/* Objectives */}
      <section className="bg-gray-50 px-5 py-20 lg:px-8">
        <div className="mx-auto max-w-7xl">
          <div className="text-center">
            <span className="text-sm font-bold uppercase tracking-widest text-blue-700">
              Our Objectives
            </span>

            <h2 className="mt-4 text-3xl font-bold text-gray-900 sm:text-4xl">
              What We Aim to Achieve
            </h2>
          </div>

          <div className="mt-12 grid gap-6 sm:grid-cols-2">
            {objectives.map((item) => {
              const Icon = item.icon

              return (
                <div
                  key={item.title}
                  className="flex gap-5 rounded-xl border border-gray-200 bg-white p-6"
                >
                  <div className="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
                    <Icon size={24} />
                  </div>

                  <div>
                    <h3 className="text-lg font-bold text-gray-900">
                      {item.title}
                    </h3>

                    <p className="mt-2 text-sm leading-7 text-gray-600">
                      {item.description}
                    </p>
                  </div>
                </div>
              )
            })}
          </div>
        </div>
      </section>
    </div>
  )
}

export default AboutPage
