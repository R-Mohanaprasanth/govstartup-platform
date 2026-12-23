const statusStyles = {
  approved: 'bg-green-100 text-green-700',
  verified: 'bg-green-100 text-green-700',
  active: 'bg-green-100 text-green-700',
  pending: 'bg-yellow-100 text-yellow-700',
  'under review': 'bg-blue-100 text-blue-700',
  rejected: 'bg-red-100 text-red-700',
  inactive: 'bg-gray-100 text-gray-600',
  default: 'bg-gray-100 text-gray-700',
}

function StatusBadge({ status = 'Unknown', className = '' }) {
  const normalizedStatus = String(status).toLowerCase()
  const style = statusStyles[normalizedStatus] || statusStyles.default

  return (
    <span
      className={`inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold capitalize ${style} ${className}`}
    >
      {status}
    </span>
  )
}

export default StatusBadge
