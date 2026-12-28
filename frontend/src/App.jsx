import { Navigate, Route, Routes } from 'react-router-dom'
import ProtectedRoute from './routes/ProtectedRoute'
import DashboardLayout from './layouts/DashboardLayout'
import PublicLayout from './layouts/PublicLayout'
import PlaceholderPage from './pages/PlaceholderPage'
import HomePage from './pages/public/HomePage'
import AboutPage from './pages/public/AboutPage'
import FeaturesPage from './pages/public/FeaturesPage'
import LoginPage from './pages/public/LoginPage'
import RegisterPage from './pages/public/RegisterPage'
import GovernmentDashboard from './pages/government/GovernmentDashboard'
import GovernmentProfile from './pages/government/GovernmentProfile'
import GovernmentDocuments from './pages/government/GovernmentDocuments'
import CreateProblemPage from './pages/government/CreateProblemPage'
import GovernmentProblemsPage from './pages/government/GovernmentProblemsPage'
import GovernmentMatchingPage from './pages/government/GovernmentMatchingPage'
import GovernmentProposalsPage from './pages/government/GovernmentProposalsPage'
import GovernmentPilotsPage from './pages/government/GovernmentPilotsPage'
import StartupProfile from './pages/startup/StartupProfile'
import StartupProducts from './pages/startup/StartupProducts'
import StartupTechnologies from './pages/startup/StartupTechnologies'
import StartupDocuments from './pages/startup/StartupDocuments'
import StartupDashboard from './pages/startup/StartupDashboard'
import StartupOpportunitiesPage from './pages/startup/StartupOpportunitiesPage'
import StartupProposalsPage from './pages/startup/StartupProposalsPage'
import StartupPilotsPage from './pages/startup/StartupPilotsPage'
import AdminDashboard from './pages/admin/AdminDashboard'
import AdminUsers from './pages/admin/AdminUsers'
import AdminVerifications from './pages/admin/AdminVerifications'
import AdminDocuments from './pages/admin/AdminDocuments'
import AdminPlatformRecords from './pages/admin/AdminPlatformRecords'
import AdminAuditLogs from './pages/admin/AdminAuditLogs'
import NotificationsPage from './pages/common/NotificationsPage'

function App() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<HomePage />} />
        <Route path="/about" element={<AboutPage />} />
        <Route path="/features" element={<FeaturesPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['GOVERNMENT']} />}>
        <Route element={<DashboardLayout />}>
          <Route path="/government/dashboard" element={<GovernmentDashboard />} />
          <Route path="/government/notifications" element={<NotificationsPage />} />
          <Route path="/government/profile" element={<GovernmentProfile />} />
          <Route path="/government/documents" element={<GovernmentDocuments />} />
          <Route path="/government/problems" element={<GovernmentProblemsPage />} />
          <Route path="/government/problems/new" element={<CreateProblemPage />} />
          <Route path="/government/matching" element={<GovernmentMatchingPage />} />
          <Route path="/government/proposals" element={<GovernmentProposalsPage />} />
          <Route path="/government/pilots" element={<GovernmentPilotsPage />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['STARTUP']} />}>
        <Route element={<DashboardLayout />}>
          <Route path="/startup/dashboard" element={<StartupDashboard />} />
          <Route path="/startup/notifications" element={<NotificationsPage />} />
          <Route path="/startup/opportunities" element={<StartupOpportunitiesPage />} />
          <Route path="/startup/proposals" element={<StartupProposalsPage />} />
          <Route path="/startup/pilots" element={<StartupPilotsPage />} />
          <Route path="/startup/profile" element={<StartupProfile />} />
          <Route path="/startup/products" element={<StartupProducts />} />
          <Route path="/startup/technologies" element={<StartupTechnologies />} />
          <Route path="/startup/documents" element={<StartupDocuments />} />
        </Route>
      </Route>

      <Route element={<ProtectedRoute allowedRoles={['ADMIN']} />}>
        <Route element={<DashboardLayout />}>
          <Route path="/admin/dashboard" element={<AdminDashboard />} />
          <Route path="/admin/notifications" element={<NotificationsPage />} />
          <Route path="/admin/users" element={<AdminUsers />} />
          <Route path="/admin/verifications" element={<AdminVerifications />} />
          <Route path="/admin/documents" element={<AdminDocuments />} />
          <Route path="/admin/problems" element={<AdminPlatformRecords type="problems" />} />
          <Route path="/admin/proposals" element={<AdminPlatformRecords type="proposals" />} />
          <Route path="/admin/pilots" element={<AdminPlatformRecords type="pilots" />} />
          <Route path="/admin/audit-logs" element={<AdminAuditLogs />} />
        </Route>
      </Route>

      <Route path="/not-found" element={<PublicLayout />}>
        <Route index element={<PlaceholderPage title="Page Not Found" />} />
      </Route>

      <Route path="*" element={<Navigate to="/not-found" replace />} />
    </Routes>
  )
}

export default App