import React, { useState, useEffect } from 'react';
import api from '../services/api';
import './ListeComptes.css';

const ListeComptes = () => {
  const [comptes, setComptes] = useState([]);
  const [filteredComptes, setFilteredComptes] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [filterStatut, setFilterStatut] = useState('TOUS');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadComptes();
  }, []);

  useEffect(() => {
    let filtered = comptes;

    // Filtre par recherche
    if (searchTerm) {
      filtered = filtered.filter(compte => 
        compte.rib.includes(searchTerm) ||
        compte.clientNom.toLowerCase().includes(searchTerm.toLowerCase()) ||
        compte.clientPrenom.toLowerCase().includes(searchTerm.toLowerCase()) ||
        compte.numeroIdentiteClient.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    // Filtre par statut
    if (filterStatut !== 'TOUS') {
      filtered = filtered.filter(compte => compte.statut === filterStatut);
    }

    setFilteredComptes(filtered);
  }, [searchTerm, filterStatut, comptes]);

  const loadComptes = async () => {
    try {
      setLoading(true);
      const response = await api.get('/agent/comptes');
      setComptes(response.data);
      setFilteredComptes(response.data);
      setError('');
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors du chargement des comptes';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  const getStatutCount = (statut) => {
    return comptes.filter(c => c.statut === statut).length;
  };

  if (loading) {
    return <div className="loading">Chargement...</div>;
  }

  if (error) {
    return <div className="error">{error}</div>;
  }

  return (
    <div className="liste-comptes">
      <div className="header-section">
        <h2>Liste des comptes bancaires</h2>
        <div className="filters">
          <div className="search-box">
            <input
              type="text"
              placeholder="Rechercher par RIB, nom client, numéro d'identité..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="search-input"
            />
            <span className="search-icon">🔍</span>
          </div>
          <select
            value={filterStatut}
            onChange={(e) => setFilterStatut(e.target.value)}
            className="filter-select"
          >
            <option value="TOUS">Tous les statuts</option>
            <option value="OUVERT">Ouverts ({getStatutCount('OUVERT')})</option>
            <option value="BLOQUE">Bloqués ({getStatutCount('BLOQUE')})</option>
            <option value="CLOTURE">Clôturés ({getStatutCount('CLOTURE')})</option>
          </select>
        </div>
      </div>

      <div className="info-bar">
        <span>Total: {filteredComptes.length} compte(s)</span>
        <span className="total-soldes">
          Total soldes: {filteredComptes.reduce((sum, c) => sum + parseFloat(c.solde || 0), 0).toFixed(2)} MAD
        </span>
      </div>

      {filteredComptes.length > 0 ? (
        <div className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>RIB</th>
                <th>Client</th>
                <th>Numéro d'identité</th>
                <th>Solde</th>
                <th>Statut</th>
              </tr>
            </thead>
            <tbody>
              {filteredComptes.map((compte) => (
                <tr key={compte.id}>
                  <td className="rib-cell">{compte.rib}</td>
                  <td>{compte.clientPrenom} {compte.clientNom}</td>
                  <td>{compte.numeroIdentiteClient}</td>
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
        <div className="no-data">
          <p>Aucun compte trouvé</p>
        </div>
      )}
    </div>
  );
};

export default ListeComptes;


