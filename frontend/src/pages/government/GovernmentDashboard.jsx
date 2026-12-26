import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  Building2,
  ClipboardList,
  Plus,
  ArrowRight,
  FileText,
} from 'lucide-react'

import governmentService from '../../services/governmentService'
import PageHeader from '../../components/common/PageHeader'
import Card from '../../components/common/Card'
import Loading from '../../components/common/Loading'
import ErrorMessage from '../../components/common/ErrorMessage'
import EmptyState from '../../components/common/EmptyState'
import StatusBadge from '../../components/common/StatusBadge'

function GovernmentDashboard() {
  const [department, setDepartment] = useState(null)
  const [problems, setProblems] = useState([])
  const [proposals, setProposals] = useState([])
  const [loading, setLoading] = useState(true)
  const [profileMissing, setProfileMissing] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    let isMounted = true

    async function loadDashboard() {
      try {
        const departmentResponse =
          await governmentService.getMyDepartment()

        if (!isMounted) return

        setDepartment(departmentResponse.data)

        const problemsResponse =
          await governmentService.getMyProblems()

        if (!isMounted) return

        setProblems(
          Array.isArray(problemsResponse.data)
            ? problemsResponse.data
            : []
        )

        const proposalResponse = await governmentService.getProposals()

        if (!isMounted) return
        setProposals(Array.isArray(proposalResponse.data) ? proposalResponse.data : [])
      } catch (err) {
        if (!isMounted) return

        const message = err.response?.data?.message

        if (
          err.response?.status === 400 &&
          message === 'Create your department profile first.'
        ) {
          setProfileMissing(true)
        } else {
          setError(message || 'Unable to load the government dashboard.')
        }
      } finally {
        if (isMounted) {
          setLoading(false)
        }
      }
    }

    loadDashboard()

    return () => {
      isMounted = false
    }
  }, [])

  if (loading) {
    return <Loading message="Loading government dashboard..." fullScreen />
  }

  return (
    <div>
      <PageHeader
        title="Government Dashboard"
        description="Manage your department and government problem statements."
        action={
          !profileMissing && department ? (
            <Link
              to="/government/problems/new"
              className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
            >
              <Plus size={17} />
              Create Problem
            </Link>
          ) : null
        }
      />

      {error && <ErrorMessage message={error} />}

      {profileMissing ? (
        <Card>
          <EmptyState
            title="Complete your department profile"
            description="Create your government department profile to access the dashboard and publish problem statements."
            action={
              <Link
                to="/government/profile"
                className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
              >
                Create Department Profile
                <ArrowRight size={17} />
              </Link>
            }
          />
        </Card>
      ) : department ? (
        <>
          <Card
            title="Department Overview"
            description="Your registered government department."
            className="mb-6"
            headerAction={
              <Link
                to="/government/profile"
                className="text-sm font-medium text-blue-600 hover:text-blue-700"
              >
                View Profile
              </Link>
            }
          >
            <div className="flex items-start gap-3">
              <div className="rounded-lg bg-blue-50 p-3 text-blue-600">
                <Building2 size={24} />
              </div>
              <div>
                <h2 className="font-semibold text-gray-900">
                  {department.name}
                </h2>
                <p className="mt-1 text-sm text-gray-500">
                  {department.ministry || 'Ministry not specified'}
                </p>
                <p className="mt-1 text-sm text-gray-500">
                  {department.level}
                  {department.state ? ` · ${department.state}` : ''}
                </p>
              </div>
            </div>
          </Card>

          <div className="mb-6 grid gap-4 sm:grid-cols-2">
            <Card>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-500">Total Problems</p>
                  <p className="mt-2 text-3xl font-bold text-gray-900">
                    {problems.length}
                  </p>
                </div>
                <ClipboardList className="text-blue-600" size={28} />
              </div>
            </Card>

            <Card>
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-gray-500">Open Problems</p>
                  <p className="mt-2 text-3xl font-bold text-gray-900">
                    {problems.filter(
                      (problem) => problem.status === 'OPEN'
                    ).length}
                  </p>
                </div>
                <FileText className="text-green-600" size={28} />
              </div>
            </Card>
          </div>

          <Card
            title="Proposal Review Progress"
            description="Track submissions received from invited startups."
            className="mb-6"
            headerAction={
              <Link to="/government/proposals" className="text-sm font-medium text-blue-600 hover:text-blue-700">
                Review Proposals
              </Link>
            }
          >
            <div className="grid gap-3 sm:grid-cols-4">
              {[
                ['Submitted', proposals.filter((item) => item.status === 'SUBMITTED').length],
                ['Under Review', proposals.filter((item) => item.status === 'UNDER_REVIEW').length],
                ['Revision', proposals.filter((item) => item.status === 'REVISION_REQUESTED').length],
                ['Accepted', proposals.filter((item) => item.status === 'ACCEPTED').length],
              ].map(([label, value]) => (
                <div key={label} className="rounded-lg bg-gray-50 p-3">
                  <p className="text-xs text-gray-500">{label}</p>
                  <p className="mt-1 text-2xl font-bold text-gray-900">{value}</p>
                </div>
              ))}
            </div>
          </Card>

          <Card
            title="Your Problem Statements"
            description="Recently published challenges from your department."
            headerAction={
              <Link
                to="/government/problems"
                className="text-sm font-medium text-blue-600 hover:text-blue-700"
              >
                View All
              </Link>
            }
          >
            {problems.length === 0 ? (
              <EmptyState
                title="No problem statements yet"
                description="Publish your first problem statement to invite startup solutions."
                action={
                  <Link
                    to="/government/problems/new"
                    className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                  >
                    <Plus size={17} />
                    Create Problem
                  </Link>
                }
              />
            ) : (
              <div className="divide-y divide-gray-100">
                {problems.slice(0, 5).map((problem) => (
                  <div
                    key={problem.id}
                    className="flex flex-col justify-between gap-3 py-4 sm:flex-row sm:items-center"
                  >
                    <div>
                      <h3 className="font-medium text-gray-900">
                        {problem.title}
                      </h3>
                      <p className="mt-1 text-sm text-gray-500">
                        {problem.domain}
                      </p>
                    </div>
                    <StatusBadge status={problem.status} />
                  </div>
                ))}
              </div>
            )}
          </Card>
        </>
      ) : null}
    </div>
  )
}

export default GovernmentDashboard
