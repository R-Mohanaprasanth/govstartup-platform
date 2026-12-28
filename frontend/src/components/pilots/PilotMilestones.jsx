import { useCallback, useEffect, useState } from 'react'
import { History, Plus, RefreshCw } from 'lucide-react'
import governmentService from '../../services/governmentService'
import startupService from '../../services/startupService'

function formatDate(value) {
  if (!value) return 'Not available'
  return new Date(value).toLocaleDateString()
}

function PilotMilestones({ pilot, role }) {
  const isGovernment = role === 'GOVERNMENT'
  const service = isGovernment ? governmentService : startupService

  const [milestones, setMilestones] = useState([])
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [workingId, setWorkingId] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [history, setHistory] = useState({})
  const [historyOpen, setHistoryOpen] = useState({})
  const [progress, setProgress] = useState({})
  const [progressComments, setProgressComments] = useState({})
  const [reviewComments, setReviewComments] = useState({})
  const [form, setForm] = useState({
    title: '',
    description: '',
    deliverables: '',
    plannedStartDate: '',
    dueDate: '',
    milestoneOrder: '1',
  })

  const loadMilestones = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await service.getPilotMilestones(pilot.id)
      setMilestones(result.data || [])
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load milestones.')
    } finally {
      setLoading(false)
    }
  }, [pilot.id, service])

  useEffect(() => {
    loadMilestones()
  }, [loadMilestones])

  const createMilestone = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')
    setNotice('')

    try {
      await governmentService.createPilotMilestone(pilot.id, {
        ...form,
        milestoneOrder: Number(form.milestoneOrder),
      })
      setNotice('Milestone created successfully.')
      setForm({
        title: '',
        description: '',
        deliverables: '',
        plannedStartDate: '',
        dueDate: '',
        milestoneOrder: String(milestones.length + 2),
      })
      await loadMilestones()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create milestone.')
    } finally {
      setSaving(false)
    }
  }

  const updateProgress = async (milestone, submitForReview) => {
    setWorkingId(milestone.id)
    setError('')
    setNotice('')

    try {
      await startupService.updatePilotMilestoneProgress(
        pilot.id,
        milestone.id,
        {
          completionPercentage: Number(
            progress[milestone.id] ?? milestone.completionPercentage
          ),
          comments: progressComments[milestone.id] || '',
          submitForReview,
        }
      )
      setNotice(
        submitForReview
          ? 'Milestone submitted for government review.'
          : 'Milestone progress updated.'
      )
      await loadMilestones()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to update milestone progress.')
    } finally {
      setWorkingId('')
    }
  }

  const reviewMilestone = async (milestone, decision) => {
    setWorkingId(milestone.id)
    setError('')
    setNotice('')

    try {
      await governmentService.reviewPilotMilestone(
        pilot.id,
        milestone.id,
        {
          decision,
          comments: reviewComments[milestone.id] || '',
        }
      )
      setNotice(
        decision === 'APPROVED'
          ? 'Milestone approved.'
          : 'Revision requested successfully.'
      )
      await loadMilestones()
      if (historyOpen[milestone.id]) await loadHistory(milestone.id)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to review milestone.')
    } finally {
      setWorkingId('')
    }
  }

  const loadHistory = async (milestoneId) => {
    try {
      const result = await service.getPilotMilestoneHistory(pilot.id, milestoneId)
      setHistory((current) => ({
        ...current,
        [milestoneId]: result.data || [],
      }))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load milestone history.')
    }
  }

  const toggleHistory = async (milestoneId) => {
    const opening = !historyOpen[milestoneId]
    setHistoryOpen((current) => ({
      ...current,
      [milestoneId]: opening,
    }))
    if (opening) await loadHistory(milestoneId)
  }

  return (
    <section className="mt-5 border-t border-gray-100 pt-4">
      <div className="mb-4 flex items-center justify-between">
        <h3 className="font-semibold text-gray-900">
          Milestones ({milestones.length})
        </h3>
        <button
          type="button"
          onClick={loadMilestones}
          disabled={loading}
          className="flex items-center gap-1 rounded-lg border border-gray-300 px-3 py-2 text-xs text-gray-700 hover:bg-gray-50 disabled:opacity-50"
        >
          <RefreshCw size={14} />
          Refresh
        </button>
      </div>

      {error && (
        <div className="mb-3 rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-700">
          {error}
        </div>
      )}

      {notice && (
        <div className="mb-3 rounded-lg border border-green-200 bg-green-50 p-3 text-sm text-green-700">
          {notice}
        </div>
      )}

      {isGovernment && !['COMPLETED', 'CANCELLED'].includes(pilot.status) && (
        <form onSubmit={createMilestone} className="mb-5 space-y-3 rounded-lg bg-blue-50 p-4">
          <h4 className="flex items-center gap-2 text-sm font-semibold text-gray-800">
            <Plus size={16} />
            Create milestone
          </h4>

          <input
            required
            maxLength={200}
            value={form.title}
            onChange={(event) => setForm({ ...form, title: event.target.value })}
            placeholder="Milestone title"
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
          />

          <textarea
            required
            maxLength={10000}
            rows={2}
            value={form.description}
            onChange={(event) => setForm({ ...form, description: event.target.value })}
            placeholder="Milestone description"
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
          />

          <textarea
            maxLength={10000}
            rows={2}
            value={form.deliverables}
            onChange={(event) => setForm({ ...form, deliverables: event.target.value })}
            placeholder="Expected deliverables (optional)"
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
          />

          <div className="grid gap-3 sm:grid-cols-3">
            <div>
              <label className="mb-1 block text-xs font-medium text-gray-600">
                Planned start
              </label>
              <input
                required
                type="date"
                min={pilot.startDate}
                max={pilot.expectedEndDate}
                value={form.plannedStartDate}
                onChange={(event) => setForm({
                  ...form,
                  plannedStartDate: event.target.value,
                })}
                className="w-full rounded-lg border border-gray-300 bg-white px-2 py-2 text-sm"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium text-gray-600">
                Due date
              </label>
              <input
                required
                type="date"
                min={form.plannedStartDate || pilot.startDate}
                max={pilot.expectedEndDate}
                value={form.dueDate}
                onChange={(event) => setForm({
                  ...form,
                  dueDate: event.target.value,
                })}
                className="w-full rounded-lg border border-gray-300 bg-white px-2 py-2 text-sm"
              />
            </div>
            <div>
              <label className="mb-1 block text-xs font-medium text-gray-600">
                Milestone order
              </label>
              <input
                required
                type="number"
                min="1"
                value={form.milestoneOrder}
                onChange={(event) => setForm({
                  ...form,
                  milestoneOrder: event.target.value,
                })}
                className="w-full rounded-lg border border-gray-300 bg-white px-2 py-2 text-sm"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
          >
            {saving ? 'Creating...' : 'Add Milestone'}
          </button>
        </form>
      )}

      {loading ? (
        <p className="py-4 text-sm text-gray-500">Loading milestones...</p>
      ) : milestones.length === 0 ? (
        <p className="rounded-lg bg-gray-50 p-4 text-sm text-gray-500">
          No milestones have been created for this pilot yet.
        </p>
      ) : (
        <div className="space-y-3">
          {milestones.map((milestone) => {
            const editable = ['NOT_STARTED', 'IN_PROGRESS', 'REVISION_REQUIRED']
              .includes(milestone.status)

            return (
              <article
                key={milestone.id}
                className="rounded-lg border border-gray-200 p-4"
              >
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div>
                    <p className="text-xs font-medium text-gray-500">
                      MILESTONE {milestone.milestoneOrder}
                    </p>
                    <h4 className="mt-1 font-semibold text-gray-900">
                      {milestone.title}
                    </h4>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    <span className="rounded-full bg-gray-100 px-3 py-1 text-xs font-semibold text-gray-700">
                      {milestone.status.replaceAll('_', ' ')}
                    </span>
                    {milestone.overdue && (
                      <span className="rounded-full bg-red-100 px-3 py-1 text-xs font-semibold text-red-700">
                        OVERDUE
                      </span>
                    )}
                  </div>
                </div>

                <p className="mt-2 whitespace-pre-line text-sm text-gray-600">
                  {milestone.description}
                </p>

                {milestone.deliverables && (
                  <p className="mt-2 text-sm text-gray-600">
                    <strong>Deliverables:</strong> {milestone.deliverables}
                  </p>
                )}

                <div className="mt-3 grid gap-2 text-xs text-gray-500 sm:grid-cols-3">
                  <p>Planned start: {formatDate(milestone.plannedStartDate)}</p>
                  <p>Due date: {formatDate(milestone.dueDate)}</p>
                  <p>Actual start: {formatDate(milestone.actualStartDate)}</p>
                </div>

                <div className="mt-4">
                  <div className="mb-1 flex justify-between text-xs">
                    <span className="font-medium text-gray-600">Progress</span>
                    <span className="font-semibold text-gray-800">
                      {milestone.completionPercentage}%
                    </span>
                  </div>
                  <div className="h-2 overflow-hidden rounded-full bg-gray-100">
                    <div
                      className="h-full rounded-full bg-blue-600"
                      style={{ width: `${milestone.completionPercentage}%` }}
                    />
                  </div>
                </div>

                {!isGovernment && editable && (
                  <div className="mt-4 space-y-3 rounded-lg bg-gray-50 p-3">
                    <label className="block text-sm font-medium text-gray-700">
                      Update completion percentage
                    </label>
                    <input
                      type="number"
                      min="0"
                      max="100"
                      value={progress[milestone.id] ?? milestone.completionPercentage}
                      onChange={(event) => setProgress((current) => ({
                        ...current,
                        [milestone.id]: event.target.value,
                      }))}
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <textarea
                      rows={2}
                      value={progressComments[milestone.id] || ''}
                      onChange={(event) => setProgressComments((current) => ({
                        ...current,
                        [milestone.id]: event.target.value,
                      }))}
                      placeholder="Progress update comments"
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <div className="flex flex-wrap gap-2">
                      <button
                        type="button"
                        disabled={workingId === milestone.id}
                        onClick={() => updateProgress(milestone, false)}
                        className="rounded-lg border border-blue-600 px-4 py-2 text-sm font-semibold text-blue-700 hover:bg-blue-50 disabled:opacity-50"
                      >
                        Save Progress
                      </button>
                      <button
                        type="button"
                        disabled={
                          workingId === milestone.id ||
                          Number(progress[milestone.id] ?? milestone.completionPercentage) !== 100
                        }
                        onClick={() => updateProgress(milestone, true)}
                        className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
                      >
                        Submit for Review
                      </button>
                    </div>
                  </div>
                )}

                {isGovernment && milestone.status === 'SUBMITTED' && (
                  <div className="mt-4 space-y-3 rounded-lg bg-amber-50 p-3">
                    <label className="block text-sm font-medium text-gray-700">
                      Review comments
                    </label>
                    <textarea
                      rows={2}
                      value={reviewComments[milestone.id] || ''}
                      onChange={(event) => setReviewComments((current) => ({
                        ...current,
                        [milestone.id]: event.target.value,
                      }))}
                      placeholder="Enter review comments"
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <div className="flex flex-wrap gap-2">
                      <button
                        type="button"
                        disabled={workingId === milestone.id}
                        onClick={() => reviewMilestone(milestone, 'APPROVED')}
                        className="rounded-lg bg-green-600 px-4 py-2 text-sm font-semibold text-white hover:bg-green-700 disabled:opacity-50"
                      >
                        Approve
                      </button>
                      <button
                        type="button"
                        disabled={workingId === milestone.id}
                        onClick={() => reviewMilestone(milestone, 'REVISION_REQUIRED')}
                        className="rounded-lg bg-amber-600 px-4 py-2 text-sm font-semibold text-white hover:bg-amber-700 disabled:opacity-50"
                      >
                        Request Revision
                      </button>
                    </div>
                  </div>
                )}

                <div className="mt-4 border-t border-gray-100 pt-3">
                  <button
                    type="button"
                    onClick={() => toggleHistory(milestone.id)}
                    className="flex items-center gap-2 text-sm font-medium text-blue-700 hover:text-blue-800"
                  >
                    <History size={15} />
                    {historyOpen[milestone.id] ? 'Hide milestone history' : 'View milestone history'}
                  </button>

                  {historyOpen[milestone.id] && (
                    <div className="mt-3 space-y-3">
                      {(history[milestone.id] || []).length === 0 ? (
                        <p className="text-sm text-gray-500">No milestone history available.</p>
                      ) : (
                        history[milestone.id].map((entry) => (
                          <div key={entry.id} className="border-l-2 border-blue-200 pl-3">
                            <p className="text-sm font-semibold text-gray-800">
                              {entry.previousStatus || 'Created'} → {entry.newStatus}
                            </p>
                            <p className="text-xs text-gray-500">
                              {entry.changedBy} · {formatDate(entry.createdAt)}
                            </p>
                            <p className="text-xs text-gray-500">
                              Progress: {entry.previousCompletionPercentage ?? 0}% → {entry.newCompletionPercentage}%
                            </p>
                            {entry.comments && (
                              <p className="mt-1 text-sm text-gray-600">{entry.comments}</p>
                            )}
                          </div>
                        ))
                      )}
                    </div>
                  )}
                </div>
              </article>
            )
          })}
        </div>
      )}
    </section>
  )
}

export default PilotMilestones