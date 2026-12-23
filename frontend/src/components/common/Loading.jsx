import { LoaderCircle } from 'lucide-react'

function Loading({
  message = 'Loading...',
  fullScreen = false,
}) {
  return (
    <div
      className={`flex flex-col items-center justify-center gap-3 ${
        fullScreen ? 'min-h-screen' : 'min-h-40'
      }`}
      role="status"
      aria-live="polite"
    >
      <LoaderCircle
        size={32}
        className="animate-spin text-blue-700"
      />

      <p className="text-sm font-medium text-gray-600">
        {message}
      </p>
    </div>
  )
}

export default Loading
