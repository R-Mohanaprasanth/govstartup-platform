import { AlertCircle, X } from 'lucide-react'

function ErrorMessage({
  message,
  onClose,
  className = '',
}) {
  if (!message) return null

  return (
    <div
      role="alert"
      className={`flex items-start justify-between gap-3 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700 ${className}`}
    >
      <div className="flex items-start gap-2">
        <AlertCircle size={18} className="mt-0.5 shrink-0" />
        <p>{message}</p>
      </div>

      {onClose && (
        <button
          type="button"
          onClick={onClose}
          aria-label="Dismiss error"
          className="shrink-0 rounded p-1 hover:bg-red-100"
        >
          <X size={16} />
        </button>
      )}
    </div>
  )
}

export default ErrorMessage
