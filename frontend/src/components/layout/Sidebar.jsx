import { NavLink } from 'react-router-dom'
import {
  LayoutDashboard,
  ClipboardList,
  User,
  FileText,
  PlusCircle,
  Package,
  Cpu,
  FolderOpen,
  Users,
  ShieldCheck,
  GitCompareArrows,
  Handshake,
  ClipboardCheck,
  Rocket,
} from 'lucide-react'
import { useAuth } from '../../context/useAuth'

const navigation = {
  GOVERNMENT: [
    { label: 'Dashboard', path: '/government/dashboard', icon: LayoutDashboard },
    { label: 'My Profile', path: '/government/profile', icon: User },
    { label: 'Documents', path: '/government/documents', icon: FolderOpen },
    { label: 'Problem Statements', path: '/government/problems', icon: FileText },
    { label: 'Create Problem', path: '/government/problems/new', icon: PlusCircle },
    { label: 'Startup Matching', path: '/government/matching', icon: GitCompareArrows },
    { label: 'Proposals & Reviews', path: '/government/proposals', icon: ClipboardCheck },
    { label: 'Pilot Projects', path: '/government/pilots', icon: Rocket },
  ],
  STARTUP: [
    { label: 'Dashboard', path: '/startup/dashboard', icon: LayoutDashboard },
    { label: 'Opportunities & Invitations', path: '/startup/opportunities', icon: Handshake },
    { label: 'My Proposals', path: '/startup/proposals', icon: ClipboardCheck },
    { label: 'My Pilot Projects', path: '/startup/pilots', icon: Rocket },
    { label: 'My Profile', path: '/startup/profile', icon: User },
    { label: 'Products', path: '/startup/products', icon: Package },
    { label: 'Technologies', path: '/startup/technologies', icon: Cpu },
    { label: 'Documents', path: '/startup/documents', icon: FolderOpen },
  ],
  ADMIN: [
    { label: 'Dashboard', path: '/admin/dashboard', icon: LayoutDashboard },
    { label: 'Manage Users', path: '/admin/users', icon: Users },
    { label: 'Verifications', path: '/admin/verifications', icon: ShieldCheck },
    { label: 'Document Review', path: '/admin/documents', icon: FileText },
    { label: 'Government Problems', path: '/admin/problems', icon: FileText },
    { label: 'Platform Proposals', path: '/admin/proposals', icon: ClipboardCheck },
    { label: 'Pilot Projects', path: '/admin/pilots', icon: Rocket },
    { label: 'Audit Logs', path: '/admin/audit-logs', icon: ClipboardList },
  ],
}

function Sidebar() {
  const { role, user } = useAuth()
  const links = navigation[role] || []

  return (
    <aside className="sticky top-0 flex h-screen w-64 shrink-0 flex-col self-start overflow-y-auto border-r border-gray-200 bg-white">
      <div className="border-b border-gray-200 px-6 py-5">
        <p className="text-xs font-semibold uppercase tracking-wider text-gray-400">
          Workspace
        </p>
        <h2 className="mt-1 text-lg font-bold text-gray-900">
          {role ? role.charAt(0) + role.slice(1).toLowerCase() : 'Portal'}
        </h2>
      </div>

      <div className="border-b border-gray-200 px-6 py-4">
        <p className="truncate text-sm font-semibold text-gray-800">
          {user?.fullName || 'User'}
        </p>
        <p className="mt-1 text-xs text-gray-500">
          {user?.email || ''}
        </p>
      </div>

      <nav className="flex-1 space-y-1 px-3 py-5">
        {links.map(({ label, path, icon: Icon }) => (
          <NavLink
            key={path}
            to={path}
            end={path.endsWith('/dashboard')}
            className={({ isActive }) =>
              `flex items-center gap-3 rounded-lg px-3 py-3 text-sm font-medium transition-colors ${
                isActive
                  ? 'bg-blue-50 text-blue-700'
                  : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
              }`
            }
          >
            <Icon size={19} />
            {label}
          </NavLink>
        ))}
      </nav>

      <div className="border-t border-gray-200 px-6 py-4">
        <p className="text-xs text-gray-400">
          GovernmentÃ¢â‚¬â€œStartup Innovation Platform
        </p>
      </div>
    </aside>
  )
}

export default Sidebar