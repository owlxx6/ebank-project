import React, { useState, useEffect } from 'react';
import api from '../services/api';
import './Dashboard.css';

const Dashboard = () => {
  const [dashboard, setDashboard] = useState(null);
  const [selectedCompte, setSelectedCompte] = useState(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadDashboard();
  }, [selectedCompte, page]);

  const loadDashboard = async () => {
    try {
      setLoading(true);
      const response = await api.get('/client/dashboard', {
        params: {
          compteId: selectedCompte,
          page: page,
          size: 10,
        },
      });
      setDashboard(response.data);
      setError('');
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors du chargement du tableau de bord';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  const handleCompteChange = (e) => {
    const compteId = e.target.value ? parseInt(e.target.value) : null;
    setSelectedCompte(compteId);
    setPage(0);
  };

  if (loading && !dashboard) {
    return <div className="loading">Chargement...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  if (!dashboard) {
    return <div className="error">Aucune donnée disponible</div>;
  }

  return (
    <div className="dashboard">
      <h2>Tableau de bord</h2>
      
      {dashboard.comptes && dashboard.comptes.length > 1 && (
        <div className="compte-selector">
          <label htmlFor="compte-select">Sélectionner un compte :</label>
          <select
            id="compte-select"
            value={selectedCompte || ''}
            onChange={handleCompteChange}
          >
            <option value="">Compte par défaut</option>
            {dashboard.comptes.map((compte) => (
              <option key={compte.id} value={compte.id}>
                {compte.rib} - {compte.statut}
              </option>
            ))}
          </select>
        </div>
      )}

      <div className="dashboard-info">
        <div className="info-card">
          <h3>RIB</h3>
          <p className="rib-value">{dashboard.rib}</p>
        </div>
        <div className="info-card">
          <h3>Solde</h3>
          <p className="solde-value">{dashboard.solde.toFixed(2)} MAD</p>
        </div>
      </div>

      <div className="operations-section">
        <h3>Dernières opérations</h3>
        {dashboard.operations && dashboard.operations.length > 0 ? (
          <>
            <table className="operations-table">
              <thead>
                <tr>
                  <th>Intitulé</th>
                  <th>Type</th>
                  <th>Date</th>
                  <th>Montant</th>
                </tr>
              </thead>
              <tbody>
                {dashboard.operations.map((operation) => (
                  <tr key={operation.id}>
                    <td>{operation.intitule}</td>
                    <td>
                      <span className={`type-badge ${operation.type.toLowerCase()}`}>
                        {operation.type}
                      </span>
                    </td>
                    <td>{new Date(operation.dateOperation).toLocaleString('fr-FR')}</td>
                    <td className={operation.type === 'DEBIT' ? 'debit' : 'credit'}>
                      {operation.type === 'DEBIT' ? '-' : '+'}
                      {operation.montant.toFixed(2)} MAD
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <div className="pagination">
              <button
                onClick={() => setPage(page - 1)}
                disabled={page === 0}
              >
                Précédent
              </button>
              <span>Page {page + 1}</span>
              <button
                onClick={() => setPage(page + 1)}
                disabled={dashboard.operations.length < 10}
              >
                Suivant
              </button>
            </div>
          </>
        ) : (
          <p>Aucune opération disponible</p>
        )}
      </div>
    </div>
  );
};

export default Dashboard;

