import { useState } from 'react'
import { Outlet } from 'react-router-dom'
import { Menu, X } from 'lucide-react'
import Navbar from '../components/layout/Navbar'
import Sidebar from '../components/layout/Sidebar'

function DashboardLayout() {
  const [sidebarOpen, setSidebarOpen] = useState(false)

  return (
    <div className="flex min-h-screen flex-col bg-gray-50">
      <Navbar />

      <div className="flex flex-1">
        {/* Desktop Sidebar */}
        <div className="hidden md:block">
          <Sidebar />
        </div>

        {/* Mobile Sidebar */}
        {sidebarOpen && (
          <div className="fixed inset-0 z-40 md:hidden">
            <button
              type="button"
              className="absolute inset-0 bg-black/40"
              onClick={() => setSidebarOpen(false)}
              aria-label="Close navigation"
            />

            <div className="absolute inset-y-0 left-0 z-10">
              <div className="flex h-full">
                <Sidebar />
                <button
                  type="button"
                  onClick={() => setSidebarOpen(false)}
                  className="m-3 h-9 rounded-lg bg-white p-2 text-gray-700 shadow"
                  aria-label="Close sidebar"
                >
                  <X size={20} />
                </button>
              </div>
            </div>
          </div>
        )}

        <main className="min-w-0 flex-1 p-5 md:p-8">
          {/* Mobile Menu Button */}
          <button
            type="button"
            onClick={() => setSidebarOpen(true)}
            className="mb-5 inline-flex items-center gap-2 rounded-lg border border-gray-200 bg-white px-3 py-2 text-sm font-medium text-gray-700 md:hidden"
            aria-label="Open navigation menu"
          >
            <Menu size={18} />
            Menu
          </button>

          <Outlet />
        </main>
      </div>
    </div>
  )
}

export default DashboardLayout
