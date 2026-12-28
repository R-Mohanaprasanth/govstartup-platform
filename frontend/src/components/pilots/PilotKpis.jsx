import { useCallback, useEffect, useState } from 'react'
import { History, Plus, RefreshCw } from 'lucide-react'
import governmentService from '../../services/governmentService'
import startupService from '../../services/startupService'

function formatDate(value) {
  if (!value) return 'Not available'
  return new Date(value).toLocaleDateString()
}

function PilotKpis({ pilot, role }) {
  const isGovernment = role === 'GOVERNMENT'
  const service = isGovernment ? governmentService : startupService

  const [kpis, setKpis] = useState([])
  const [measurements, setMeasurements] = useState({})
  const [history, setHistory] = useState({})
  const [historyOpen, setHistoryOpen] = useState({})
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [workingId, setWorkingId] = useState('')
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [measurementForms, setMeasurementForms] = useState({})
  const [reviewComments, setReviewComments] = useState({})
  const [form, setForm] = useState({
    name: '',
    description: '',
    unit: '',
    baselineValue: '',
    targetValue: '',
    direction: 'HIGHER_IS_BETTER',
    measurementFrequency: 'MONTHLY',
  })

  const loadKpis = useCallback(async () => {
    setLoading(true)
    setError('')

    try {
      const result = await service.getPilotKpis(pilot.id)
      const items = result.data || []
      setKpis(items)

      const measurementResults = await Promise.all(
        items.map(async (kpi) => {
          try {
            const response = await service.getPilotKpiMeasurements(pilot.id, kpi.id)
            return [kpi.id, response.data || []]
          } catch {
            return [kpi.id, []]
          }
        })
      )

      setMeasurements(Object.fromEntries(measurementResults))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load pilot KPIs.')
    } finally {
      setLoading(false)
    }
  }, [pilot.id, service])

  useEffect(() => {
    loadKpis()
  }, [loadKpis])

  const createKpi = async (event) => {
    event.preventDefault()
    setSaving(true)
    setError('')
    setNotice('')

    try {
      await governmentService.createPilotKpi(pilot.id, {
        ...form,
        baselineValue: Number(form.baselineValue),
        targetValue: Number(form.targetValue),
      })

      setNotice('KPI created successfully.')
      setForm({
        name: '',
        description: '',
        unit: '',
        baselineValue: '',
        targetValue: '',
        direction: 'HIGHER_IS_BETTER',
        measurementFrequency: 'MONTHLY',
      })
      await loadKpis()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to create KPI.')
    } finally {
      setSaving(false)
    }
  }

  const submitMeasurement = async (kpi) => {
    const values = measurementForms[kpi.id] || {}
    setWorkingId(kpi.id)
    setError('')
    setNotice('')

    try {
      await startupService.submitPilotKpiMeasurement(pilot.id, kpi.id, {
        measuredValue: Number(values.measuredValue),
        measurementDate: values.measurementDate,
        comments: values.comments || '',
      })

      setNotice('Measurement submitted for government review.')
      setMeasurementForms((current) => ({
        ...current,
        [kpi.id]: { measuredValue: '', measurementDate: '', comments: '' },
      }))
      await loadKpis()
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to submit measurement.')
    } finally {
      setWorkingId('')
    }
  }

  const reviewMeasurement = async (kpi, measurement, decision) => {
    setWorkingId(measurement.id)
    setError('')
    setNotice('')

    try {
      await governmentService.reviewPilotKpiMeasurement(
        pilot.id,
        kpi.id,
        measurement.id,
        {
          decision,
          comments: reviewComments[measurement.id] || '',
        }
      )

      setNotice(
        decision === 'VERIFIED'
          ? 'Measurement verified successfully.'
          : 'Revision requested successfully.'
      )
      await loadKpis()
      if (historyOpen[measurement.id]) {
        await loadHistory(kpi.id, measurement.id)
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to review measurement.')
    } finally {
      setWorkingId('')
    }
  }

  const loadHistory = async (kpiId, measurementId) => {
    try {
      const result = await service.getPilotKpiMeasurementHistory(
        pilot.id,
        kpiId,
        measurementId
      )
      setHistory((current) => ({
        ...current,
        [measurementId]: result.data || [],
      }))
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to load measurement history.')
    }
  }

  const toggleHistory = async (kpiId, measurementId) => {
    const opening = !historyOpen[measurementId]
    setHistoryOpen((current) => ({
      ...current,
      [measurementId]: opening,
    }))

    if (opening) await loadHistory(kpiId, measurementId)
  }

  const statusStyle = {
    ACHIEVED: 'bg-green-100 text-green-700',
    ON_TRACK: 'bg-blue-100 text-blue-700',
    AT_RISK: 'bg-amber-100 text-amber-700',
    BELOW_TARGET: 'bg-red-100 text-red-700',
    VERIFIED: 'bg-green-100 text-green-700',
    SUBMITTED: 'bg-blue-100 text-blue-700',
    REVISION_REQUIRED: 'bg-amber-100 text-amber-700',
  }

  return (
    <section className="mt-5 border-t border-gray-100 pt-4">
      <div className="mb-4 flex items-center justify-between">
        <h3 className="font-semibold text-gray-900">
          KPI Monitoring ({kpis.length})
        </h3>
        <button
          type="button"
          onClick={loadKpis}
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
        <form onSubmit={createKpi} className="mb-5 space-y-3 rounded-lg bg-blue-50 p-4">
          <h4 className="flex items-center gap-2 text-sm font-semibold text-gray-800">
            <Plus size={16} />
            Define a KPI
          </h4>

          <input
            required
            maxLength={200}
            value={form.name}
            onChange={(event) => setForm({ ...form, name: event.target.value })}
            placeholder="KPI name (e.g. Waste collection efficiency)"
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
          />

          <textarea
            required
            maxLength={5000}
            rows={2}
            value={form.description}
            onChange={(event) => setForm({ ...form, description: event.target.value })}
            placeholder="Describe what this KPI measures"
            className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
          />

          <div className="grid gap-3 sm:grid-cols-2">
            <input
              required
              maxLength={50}
              value={form.unit}
              onChange={(event) => setForm({ ...form, unit: event.target.value })}
              placeholder="Unit (e.g. percentage, tonnes)"
              className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
            />
            <select
              value={form.direction}
              onChange={(event) => setForm({ ...form, direction: event.target.value })}
              className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
            >
              <option value="HIGHER_IS_BETTER">Higher is better</option>
              <option value="LOWER_IS_BETTER">Lower is better</option>
            </select>

            <div>
              <label className="mb-1 block text-xs font-medium text-gray-600">Baseline value</label>
              <input
                required
                type="number"
                step="0.0001"
                value={form.baselineValue}
                onChange={(event) => setForm({ ...form, baselineValue: event.target.value })}
                className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
              />
            </div>

            <div>
              <label className="mb-1 block text-xs font-medium text-gray-600">Target value</label>
              <input
                required
                type="number"
                step="0.0001"
                value={form.targetValue}
                onChange={(event) => setForm({ ...form, targetValue: event.target.value })}
                className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
              />
            </div>

            <div className="sm:col-span-2">
              <label className="mb-1 block text-xs font-medium text-gray-600">Measurement frequency</label>
              <select
                value={form.measurementFrequency}
                onChange={(event) => setForm({ ...form, measurementFrequency: event.target.value })}
                className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
              >
                <option value="WEEKLY">Weekly</option>
                <option value="MONTHLY">Monthly</option>
                <option value="QUARTERLY">Quarterly</option>
                <option value="ONE_TIME">One time</option>
              </select>
            </div>
          </div>

          <button
            type="submit"
            disabled={saving}
            className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
          >
            {saving ? 'Creating...' : 'Create KPI'}
          </button>
        </form>
      )}

      {loading ? (
        <p className="py-4 text-sm text-gray-500">Loading KPIs...</p>
      ) : kpis.length === 0 ? (
        <p className="rounded-lg bg-gray-50 p-4 text-sm text-gray-500">
          No KPIs have been defined for this pilot yet.
        </p>
      ) : (
        <div className="space-y-4">
          {kpis.map((kpi) => {
            const entries = measurements[kpi.id] || []
            const canSubmit = !isGovernment &&
              kpi.active &&
              !['COMPLETED', 'CANCELLED'].includes(pilot.status)

            const achievement = Number(kpi.achievementPercentage || 0)

            return (
              <article key={kpi.id} className="rounded-lg border border-gray-200 p-4">
                <div className="flex flex-wrap items-start justify-between gap-2">
                  <div>
                    <h4 className="font-semibold text-gray-900">{kpi.name}</h4>
                    <p className="mt-1 text-sm text-gray-600">{kpi.description}</p>
                  </div>
                  <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyle[kpi.performanceStatus] || 'bg-gray-100 text-gray-700'}`}>
                    {(kpi.performanceStatus || 'NO DATA').replaceAll('_', ' ')}
                  </span>
                </div>

                <div className="mt-3 grid gap-3 text-sm sm:grid-cols-3">
                  <div>
                    <p className="text-xs text-gray-500">Baseline</p>
                    <p className="font-semibold text-gray-900">{kpi.baselineValue} {kpi.unit}</p>
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">Target</p>
                    <p className="font-semibold text-gray-900">{kpi.targetValue} {kpi.unit}</p>
                  </div>
                  <div>
                    <p className="text-xs text-gray-500">Latest verified value</p>
                    <p className="font-semibold text-gray-900">
                      {kpi.latestVerifiedValue ?? 'No verified data'} {kpi.latestVerifiedValue != null ? kpi.unit : ''}
                    </p>
                  </div>
                </div>

                <div className="mt-4">
                  <div className="mb-1 flex justify-between text-xs">
                    <span className="font-medium text-gray-600">Target achievement</span>
                    <span className="font-semibold text-gray-800">{achievement.toFixed(1)}%</span>
                  </div>
                  <div className="h-2 overflow-hidden rounded-full bg-gray-100">
                    <div
                      className="h-full rounded-full bg-blue-600"
                      style={{ width: `${Math.min(100, Math.max(0, achievement))}%` }}
                    />
                  </div>
                </div>

                <p className="mt-2 text-xs text-gray-500">
                  {kpi.direction.replaceAll('_', ' ')} · {kpi.measurementFrequency} ·
                  {' '}{kpi.verifiedMeasurementCount} verified · {kpi.pendingMeasurementCount} pending
                </p>

                {canSubmit && (
                  <div className="mt-4 space-y-3 rounded-lg bg-gray-50 p-3">
                    <h5 className="text-sm font-semibold text-gray-800">Submit measurement</h5>
                    <input
                      type="number"
                      step="0.0001"
                      value={measurementForms[kpi.id]?.measuredValue || ''}
                      onChange={(event) => setMeasurementForms((current) => ({
                        ...current,
                        [kpi.id]: { ...current[kpi.id], measuredValue: event.target.value },
                      }))}
                      placeholder={`Measured value (${kpi.unit})`}
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <input
                      type="date"
                      min={pilot.startDate}
                      max={pilot.expectedEndDate}
                      value={measurementForms[kpi.id]?.measurementDate || ''}
                      onChange={(event) => setMeasurementForms((current) => ({
                        ...current,
                        [kpi.id]: { ...current[kpi.id], measurementDate: event.target.value },
                      }))}
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <textarea
                      rows={2}
                      value={measurementForms[kpi.id]?.comments || ''}
                      onChange={(event) => setMeasurementForms((current) => ({
                        ...current,
                        [kpi.id]: { ...current[kpi.id], comments: event.target.value },
                      }))}
                      placeholder="Measurement notes or explanation"
                      className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                    />
                    <button
                      type="button"
                      disabled={
                        workingId === kpi.id ||
                        measurementForms[kpi.id]?.measuredValue === '' ||
                        !measurementForms[kpi.id]?.measuredValue ||
                        !measurementForms[kpi.id]?.measurementDate
                      }
                      onClick={() => submitMeasurement(kpi)}
                      className="rounded-lg bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700 disabled:opacity-50"
                    >
                      {workingId === kpi.id ? 'Submitting...' : 'Submit Measurement'}
                    </button>
                  </div>
                )}

                <div className="mt-4 border-t border-gray-100 pt-3">
                  <h5 className="mb-2 text-sm font-semibold text-gray-800">
                    Measurement records ({entries.length})
                  </h5>

                  {entries.length === 0 ? (
                    <p className="text-sm text-gray-500">No measurements submitted yet.</p>
                  ) : (
                    <div className="space-y-3">
                      {entries.map((measurement) => (
                        <div key={measurement.id} className="rounded-lg bg-gray-50 p-3">
                          <div className="flex flex-wrap items-center justify-between gap-2">
                            <p className="text-sm font-semibold text-gray-900">
                              {measurement.measuredValue} {kpi.unit}
                            </p>
                            <span className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyle[measurement.status] || 'bg-gray-100 text-gray-700'}`}>
                              {measurement.status.replaceAll('_', ' ')}
                            </span>
                          </div>

                          <p className="mt-1 text-xs text-gray-500">
                            Measured: {formatDate(measurement.measurementDate)} ·
                            {' '}Submitted by: {measurement.submittedBy || 'Not available'}
                          </p>

                          {measurement.comments && (
                            <p className="mt-2 text-sm text-gray-600">{measurement.comments}</p>
                          )}

                          {measurement.reviewComments && (
                            <p className="mt-2 text-sm text-amber-700">
                              Review: {measurement.reviewComments}
                            </p>
                          )}

                          {isGovernment && measurement.status === 'SUBMITTED' && (
                            <div className="mt-3 space-y-2">
                              <textarea
                                rows={2}
                                value={reviewComments[measurement.id] || ''}
                                onChange={(event) => setReviewComments((current) => ({
                                  ...current,
                                  [measurement.id]: event.target.value,
                                }))}
                                placeholder="Review comments"
                                className="w-full rounded-lg border border-gray-300 bg-white px-3 py-2 text-sm"
                              />
                              <div className="flex flex-wrap gap-2">
                                <button
                                  type="button"
                                  disabled={workingId === measurement.id}
                                  onClick={() => reviewMeasurement(kpi, measurement, 'VERIFIED')}
                                  className="rounded-lg bg-green-600 px-3 py-2 text-xs font-semibold text-white hover:bg-green-700 disabled:opacity-50"
                                >
                                  Verify
                                </button>
                                <button
                                  type="button"
                                  disabled={workingId === measurement.id}
                                  onClick={() => reviewMeasurement(kpi, measurement, 'REVISION_REQUIRED')}
                                  className="rounded-lg bg-amber-600 px-3 py-2 text-xs font-semibold text-white hover:bg-amber-700 disabled:opacity-50"
                                >
                                  Request Revision
                                </button>
                              </div>
                            </div>
                          )}

                          <button
                            type="button"
                            onClick={() => toggleHistory(kpi.id, measurement.id)}
                            className="mt-3 flex items-center gap-2 text-xs font-medium text-blue-700 hover:text-blue-800"
                          >
                            <History size={14} />
                            {historyOpen[measurement.id] ? 'Hide history' : 'View history'}
                          </button>

                          {historyOpen[measurement.id] && (
                            <div className="mt-3 space-y-2">
                              {(history[measurement.id] || []).length === 0 ? (
                                <p className="text-xs text-gray-500">No history available.</p>
                              ) : (
                                history[measurement.id].map((entry) => (
                                  <div key={entry.id} className="border-l-2 border-blue-200 pl-3">
                                    <p className="text-xs font-semibold text-gray-800">
                                      {entry.previousStatus || 'Created'} → {entry.newStatus}
                                    </p>
                                    <p className="text-xs text-gray-500">
                                      Value: {entry.newValue} · {entry.changedBy} · {formatDate(entry.createdAt)}
                                    </p>
                                    {entry.comments && (
                                      <p className="text-xs text-gray-600">{entry.comments}</p>
                                    )}
                                  </div>
                                ))
                              )}
                            </div>
                          )}
                        </div>
                      ))}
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

export default PilotKpis