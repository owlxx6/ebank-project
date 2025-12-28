import React, { useState, useEffect } from 'react';
import api from '../services/api';
import './DashboardAgent.css';

const DashboardAgent = () => {
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadDashboard();
  }, []);

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const response = await api.get('/agent/dashboard');
      setDashboard(response.data);
      setError('');
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors du chargement du tableau de bord';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Chargement...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  if (!dashboard) {
    return <div className="error">Aucune donnée disponible</div>;
  }

  return (
    <div className="dashboard-agent">
      <h2>Tableau de bord Agent</h2>
      
      {/* Statistiques principales */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon">👥</div>
          <div className="stat-content">
            <h3>Clients</h3>
            <p className="stat-value">{dashboard.nombreClients}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">💳</div>
          <div className="stat-content">
            <h3>Comptes</h3>
            <p className="stat-value">{dashboard.nombreComptes}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">✅</div>
          <div className="stat-content">
            <h3>Comptes Ouverts</h3>
            <p className="stat-value">{dashboard.nombreComptesOuverts}</p>
          </div>
        </div>
        
        <div className="stat-card">
          <div className="stat-icon">💰</div>
          <div className="stat-content">
            <h3>Total Soldes</h3>
            <p className="stat-value">{dashboard.totalSoldes?.toFixed(2) || '0.00'} MAD</p>
          </div>
        </div>
      </div>

      {/* Derniers clients */}
      <div className="section">
        <h3>Derniers clients créés</h3>
        {dashboard.derniersClients && dashboard.derniersClients.length > 0 ? (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Nom</th>
                  <th>Prénom</th>
                  <th>Numéro d'identité</th>
                  <th>Email</th>
                  <th>Login</th>
                  <th>Comptes</th>
                </tr>
              </thead>
              <tbody>
                {dashboard.derniersClients.map((client) => (
                  <tr key={client.id}>
                    <td>{client.nom}</td>
                    <td>{client.prenom}</td>
                    <td>{client.numeroIdentite}</td>
                    <td>{client.email}</td>
                    <td>{client.login}</td>
                    <td>{client.nombreComptes}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p>Aucun client trouvé</p>
        )}
      </div>

      {/* Derniers comptes */}
      <div className="section">
        <h3>Derniers comptes créés</h3>
        {dashboard.derniersComptes && dashboard.derniersComptes.length > 0 ? (
          <div className="table-container">
            <table className="data-table">
              <thead>
                <tr>
                  <th>RIB</th>
                  <th>Client</th>
                  <th>Solde</th>
                  <th>Statut</th>
                </tr>
              </thead>
              <tbody>
                {dashboard.derniersComptes.map((compte) => (
                  <tr key={compte.id}>
                    <td>{compte.rib}</td>
                    <td>{compte.clientPrenom} {compte.clientNom}</td>
                    <td className={compte.solde >= 0 ? 'positive' : 'negative'}>
                      {compte.solde.toFixed(2)} MAD
                    </td>
                    <td>
                      <span className={`status-badge status-${compte.statut.toLowerCase()}`}>
                        {compte.statut}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p>Aucun compte trouvé</p>
        )}
      </div>
    </div>
  );
};

export default DashboardAgent;


