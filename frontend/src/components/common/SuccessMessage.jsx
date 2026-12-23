import { CheckCircle2, X } from 'lucide-react'

function SuccessMessage({
  message,
  onClose,
  className = '',
}) {
  if (!message) return null

  return (
    <div
      role="status"
      aria-live="polite"
      className={`flex items-start justify-between gap-3 rounded-lg border border-green-200 bg-green-50 p-4 text-sm text-green-700 ${className}`}
    >
      <div className="flex items-start gap-2">
        <CheckCircle2 size={18} className="mt-0.5 shrink-0" />
        <p>{message}</p>
      </div>

      {onClose && (
        <button
          type="button"
          onClick={onClose}
          aria-label="Dismiss success message"
          className="shrink-0 rounded p-1 hover:bg-green-100"
        >
          <X size={16} />
        </button>
      )}
    </div>
  )
}

export default SuccessMessage
