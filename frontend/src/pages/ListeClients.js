import React, { useState, useEffect } from 'react';
import api from '../services/api';
import './ListeClients.css';

const ListeClients = () => {
  const [clients, setClients] = useState([]);
  const [filteredClients, setFilteredClients] = useState([]);
  const [searchTerm, setSearchTerm] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    loadClients();
  }, []);

  useEffect(() => {
    if (searchTerm) {
      const filtered = clients.filter(client => 
        client.nom.toLowerCase().includes(searchTerm.toLowerCase()) ||
        client.prenom.toLowerCase().includes(searchTerm.toLowerCase()) ||
        client.numeroIdentite.toLowerCase().includes(searchTerm.toLowerCase()) ||
        client.email.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (client.login && client.login.toLowerCase().includes(searchTerm.toLowerCase()))
      );
      setFilteredClients(filtered);
    } else {
      setFilteredClients(clients);
    }
  }, [searchTerm, clients]);

  const loadClients = async () => {
    try {
      setLoading(true);
      const response = await api.get('/agent/clients');
      setClients(response.data);
      setFilteredClients(response.data);
      setError('');
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors du chargement des clients';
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

  return (
    <div className="liste-clients">
      <div className="header-section">
        <h2>Liste des clients</h2>
        <div className="search-box">
          <input
            type="text"
            placeholder="Rechercher par nom, prénom, numéro d'identité, email ou login..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="search-input"
          />
          <span className="search-icon">🔍</span>
        </div>
      </div>

      <div className="info-bar">
        <span>Total: {filteredClients.length} client(s)</span>
      </div>

      {filteredClients.length > 0 ? (
        <div className="table-container">
          <table className="data-table">
            <thead>
              <tr>
                <th>Nom</th>
                <th>Prénom</th>
                <th>Numéro d'identité</th>
                <th>Date anniversaire</th>
                <th>Email</th>
                <th>Login</th>
                <th>Nombre de comptes</th>
                <th>Total soldes</th>
              </tr>
            </thead>
            <tbody>
              {filteredClients.map((client) => (
                <tr key={client.id}>
                  <td>{client.nom}</td>
                  <td>{client.prenom}</td>
                  <td>{client.numeroIdentite}</td>
                  <td>{new Date(client.dateAnniversaire).toLocaleDateString('fr-FR')}</td>
                  <td>{client.email}</td>
                  <td>{client.login || '-'}</td>
                  <td>
                    <span className="badge">{client.nombreComptes}</span>
                  </td>
                  <td className="amount">
                    {client.totalSoldes ? client.totalSoldes.toFixed(2) : '0.00'} MAD
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="no-data">
          <p>Aucun client trouvé</p>
        </div>
      )}
    </div>
  );
};

export default ListeClients;


