import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './pages/Login';
import AdminDashboard from './pages/AdminDashboard';
import InternDashboard from './pages/InternDashboard';

const ProtectedRoute = ({ children, requireAdmin = false, requireIntern = false }) => {
  const { user, loading, isAdmin, isIntern } = useAuth();

  if (loading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    );
  }

  if (!user) {
    return <Navigate to="/login" />;
  }

  if (requireAdmin && !isAdmin) {
    return <Navigate to="/intern-dashboard" />;
  }

  if (requireIntern && !isIntern) {
    return <Navigate to="/admin-dashboard" />;
  }

  return children;
};

function AppRoutes() {
  const { user, isAdmin, isIntern } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={
          user ? (
            <Navigate to={isAdmin ? "/admin-dashboard" : "/intern-dashboard"} replace />
          ) : (
            <Login />
          )
        }
      />
      <Route
        path="/register"
        element={
          user ? (
            <Navigate to={isAdmin ? "/admin-dashboard" : "/intern-dashboard"} replace />
          ) : (
            <Login mode="register" />
          )
        }
      />
      <Route
        path="/admin-dashboard"
        element={
          <ProtectedRoute requireAdmin>
            <AdminDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/intern-dashboard"
        element={
          <ProtectedRoute requireIntern>
            <InternDashboard />
          </ProtectedRoute>
        }
      />
      <Route
        path="/"
        element={
          user ? (
            isAdmin ? (
              <Navigate to="/admin-dashboard" replace />
            ) : (
              <Navigate to="/intern-dashboard" replace />
            )
          ) : (
            <Navigate to="/login" replace />
          )
        }
      />
    </Routes>
  );
}

function App() {
  return (
    <Router future={{ v7_startTransition: true, v7_relativeSplatPath: true }}>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </Router>
  );
}

export default App;
