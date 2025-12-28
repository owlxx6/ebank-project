import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Login from './pages/Login';
import Dashboard from './pages/Dashboard';
import DashboardAgent from './pages/DashboardAgent';
import ListeClients from './pages/ListeClients';
import ListeComptes from './pages/ListeComptes';
import NouveauClient from './pages/NouveauClient';
import NouveauCompte from './pages/NouveauCompte';
import NouveauVirement from './pages/NouveauVirement';
import ChangePassword from './pages/ChangePassword';
import Layout from './components/Layout';

const PrivateRoute = ({ children, requiredRole }) => {
  const { user, loading } = useAuth();

  if (loading) {
    return <div>Chargement...</div>;
  }

  if (!user) {
    return <Navigate to="/login" />;
  }

  if (requiredRole && user.role !== requiredRole) {
    return <Navigate to="/login" />;
  }

  return children;
};

const AppRoutes = () => {
  const { user } = useAuth();

  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        path="/dashboard"
        element={
          <PrivateRoute requiredRole="CLIENT">
            <Layout>
              <Dashboard />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/agent/dashboard"
        element={
          <PrivateRoute requiredRole="AGENT_GUICHET">
            <Layout>
              <DashboardAgent />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/agent/clients"
        element={
          <PrivateRoute requiredRole="AGENT_GUICHET">
            <Layout>
              <ListeClients />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/agent/comptes"
        element={
          <PrivateRoute requiredRole="AGENT_GUICHET">
            <Layout>
              <ListeComptes />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/nouveau-client"
        element={
          <PrivateRoute requiredRole="AGENT_GUICHET">
            <Layout>
              <NouveauClient />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/nouveau-compte"
        element={
          <PrivateRoute requiredRole="AGENT_GUICHET">
            <Layout>
              <NouveauCompte />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/nouveau-virement"
        element={
          <PrivateRoute requiredRole="CLIENT">
            <Layout>
              <NouveauVirement />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route
        path="/change-password"
        element={
          <PrivateRoute>
            <Layout>
              <ChangePassword />
            </Layout>
          </PrivateRoute>
        }
      />
      <Route path="/" element={<Navigate to={user ? (user.role === 'CLIENT' ? '/dashboard' : '/agent/dashboard') : '/login'} />} />
    </Routes>
  );
};

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppRoutes />
      </Router>
    </AuthProvider>
  );
}

export default App;

