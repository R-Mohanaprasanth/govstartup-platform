function PageHeader({
  title,
  description,
  action,
  className = '',
}) {
  return (
    <div className={`mb-8 flex flex-col justify-between gap-4 sm:flex-row sm:items-center ${className}`}>
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-gray-900">
          {title}
        </h1>

        {description && (
          <p className="mt-2 text-sm text-gray-500">
            {description}
          </p>
        )}
      </div>

      {action && (
        <div className="shrink-0">
          {action}
        </div>
      )}
    </div>
  )
}

export default PageHeader
