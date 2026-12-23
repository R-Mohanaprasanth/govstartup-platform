import { useEffect, useState } from 'react'
import startupService from '../../services/startupService'
import Button from '../../components/common/Button'
import Card from '../../components/common/Card'
import EmptyState from '../../components/common/EmptyState'
import ErrorMessage from '../../components/common/ErrorMessage'
import InputField from '../../components/forms/InputField'
import TextareaField from '../../components/forms/TextareaField'
import Loading from '../../components/common/Loading'
import PageHeader from '../../components/common/PageHeader'
import SelectField from '../../components/forms/SelectField'
import SuccessMessage from '../../components/common/SuccessMessage'
import StatusBadge from '../../components/common/StatusBadge'

function StartupProducts() {
  const [products, setProducts] = useState([])
  const [form, setForm] = useState({
    name: '',
    description: '',
    stage: '',
  })
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const loadProducts = async () => {
    try {
      const response = await startupService.getProducts()
      setProducts(response.data)
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to load startup products.'
      )
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    startupService.getProducts()
      .then((response) => setProducts(response.data))
      .catch((err) => {
        setError(
          err.response?.data?.message || 'Unable to load startup products.'
        )
      })
      .finally(() => setLoading(false))
  }, [])

  const handleChange = (event) => {
    const { name, value } = event.target

    setForm((previous) => ({
      ...previous,
      [name]: value,
    }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()
    setError('')
    setSuccess('')
    setSubmitting(true)

    try {
      await startupService.addProduct({
        name: form.name.trim(),
        description: form.description.trim(),
        stage: form.stage,
      })

      setForm({
        name: '',
        description: '',
        stage: '',
      })

      setSuccess('Product added successfully.')
      await loadProducts()
    } catch (err) {
      setError(
        err.response?.data?.message || 'Unable to add product.'
      )
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return <Loading message="Loading products..." fullScreen />
  }

  return (
    <div className="mx-auto max-w-5xl">
      <PageHeader
        title="Products & Solutions"
        description="Showcase the products and solutions developed by your startup."
      />

      {error && (
        <ErrorMessage
          message={error}
          onClose={() => setError('')}
          className="mb-6"
        />
      )}

      {success && (
        <SuccessMessage
          message={success}
          onClose={() => setSuccess('')}
          className="mb-6"
        />
      )}

      <Card
        title="Add New Product"
        description="Provide details about a product or solution developed by your startup."
        className="mb-8"
      >
        <form onSubmit={handleSubmit} className="space-y-5">
          <InputField
            label="Product Name"
            name="name"
            value={form.name}
            onChange={handleChange}
            placeholder="Enter product name"
            required
            maxLength={150}
          />

          <TextareaField
            label="Product Description"
            name="description"
            value={form.description}
            onChange={handleChange}
            placeholder="Describe what your product does..."
            rows={4}
            required
          />

          <SelectField
            label="Development Stage"
            name="stage"
            value={form.stage}
            onChange={handleChange}
            placeholder="Select development stage"
            options={[
              { value: 'IDEA', label: 'Idea' },
              { value: 'PROTOTYPE', label: 'Prototype' },
              { value: 'MVP', label: 'Minimum Viable Product (MVP)' },
              { value: 'BETA', label: 'Beta' },
              { value: 'PRODUCTION', label: 'Production' },
            ]}
            required
          />

          <div className="flex justify-end">
            <Button type="submit" loading={submitting}>
              Add Product
            </Button>
          </div>
        </form>
      </Card>

      <PageHeader
        title="Your Products"
        description={`${products.length} product(s) registered.`}
      />

      {products.length === 0 ? (
        <Card>
          <EmptyState
            title="No products added yet"
            description="Add your first product using the form above."
          />
        </Card>
      ) : (
        <div className="grid gap-5 md:grid-cols-2">
          {products.map((product) => (
            <Card key={product.id}>
              <div className="flex items-start justify-between gap-3">
                <h3 className="text-lg font-semibold text-gray-900">
                  {product.name}
                </h3>
                <StatusBadge status={product.stage} />
              </div>
              <p className="mt-3 whitespace-pre-wrap text-sm leading-6 text-gray-600">
                {product.description}
              </p>
            </Card>
          ))}
        </div>
      )}
    </div>
  )
}

export default StartupProducts
