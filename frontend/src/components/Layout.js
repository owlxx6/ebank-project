import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Layout.css';

const Layout = ({ children }) => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const getMenuItems = () => {
    if (!user) return [];

    if (user.role === 'AGENT_GUICHET') {
      return [
        { path: '/agent/dashboard', label: 'Tableau de bord' },
        { path: '/agent/clients', label: 'Liste des clients' },
        { path: '/agent/comptes', label: 'Liste des comptes' },
        { path: '/nouveau-client', label: 'Nouveau client' },
        { path: '/nouveau-compte', label: 'Nouveau compte' },
      ];
    } else if (user.role === 'CLIENT') {
      return [
        { path: '/dashboard', label: 'Tableau de bord' },
        { path: '/nouveau-virement', label: 'Nouveau virement' },
      ];
    }

    return [];
  };

  return (
    <div className="layout">
      <header className="header">
        <div className="header-content">
          <h1 className="bank-name">Rajae&TahaYassine.bank</h1>
          <nav className="nav">
            {getMenuItems().map((item) => (
              <Link key={item.path} to={item.path} className="nav-link">
                {item.label}
              </Link>
            ))}
            <Link to="/change-password" className="nav-link">
              Changer mot de passe
            </Link>
            <button onClick={handleLogout} className="logout-btn">
              Déconnexion
            </button>
          </nav>
        </div>
      </header>
      <main className="main-content">
        {children}
      </main>
    </div>
  );
};

export default Layout;

