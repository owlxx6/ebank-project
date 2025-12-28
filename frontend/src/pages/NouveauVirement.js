import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import './Form.css';

const NouveauVirement = () => {
  const [formData, setFormData] = useState({
    ribSource: '',
    ribDestinataire: '',
    montant: '',
    motif: '',
  });
  const [comptes, setComptes] = useState([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    loadComptes();
  }, []);

  const loadComptes = async () => {
    try {
      const response = await api.get('/client/dashboard', {
        params: { page: 0, size: 10 },
      });
      if (response.data.comptes && response.data.comptes.length > 0) {
        setComptes(response.data.comptes);
        if (response.data.rib) {
          setFormData((prev) => ({
            ...prev,
            ribSource: response.data.rib,
          }));
        }
      }
    } catch (err) {
      console.error('Erreur lors du chargement des comptes:', err);
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await api.post('/client/virement', {
        ...formData,
        montant: parseFloat(formData.montant),
      });
      setSuccess('Virement effectué avec succès. Redirection...');
      // Rediriger après un court délai pour voir le message de succès
      setTimeout(() => {
        navigate('/dashboard', { replace: true });
      }, 1500);
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors du virement';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Nouveau virement</h2>
      <form onSubmit={handleSubmit} className="form">
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-group">
          <label htmlFor="ribSource">RIB source *</label>
          {comptes.length > 1 ? (
            <select
              id="ribSource"
              name="ribSource"
              value={formData.ribSource}
              onChange={handleChange}
              required
            >
              <option value="">Sélectionner un compte</option>
              {comptes.map((compte) => (
                <option key={compte.id} value={compte.rib}>
                  {compte.rib}
                </option>
              ))}
            </select>
          ) : (
            <input
              type="text"
              id="ribSource"
              name="ribSource"
              value={formData.ribSource}
              onChange={handleChange}
              required
              readOnly={comptes.length === 1}
              style={comptes.length === 1 ? { backgroundColor: '#f5f5f5' } : {}}
            />
          )}
        </div>

        <div className="form-group">
          <label htmlFor="ribDestinataire">RIB destinataire *</label>
          <input
            type="text"
            id="ribDestinataire"
            name="ribDestinataire"
            value={formData.ribDestinataire}
            onChange={handleChange}
            required
            placeholder="RIB du compte destinataire (24 chiffres)"
            pattern="[0-9]{24}"
            maxLength="24"
          />
        </div>

        <div className="form-group">
          <label htmlFor="montant">Montant (MAD) *</label>
          <input
            type="number"
            id="montant"
            name="montant"
            value={formData.montant}
            onChange={handleChange}
            required
            min="0.01"
            step="0.01"
            placeholder="0.00"
          />
        </div>

        <div className="form-group">
          <label htmlFor="motif">Motif</label>
          <textarea
            id="motif"
            name="motif"
            value={formData.motif}
            onChange={handleChange}
            rows="3"
            placeholder="Raison du virement (optionnel)"
          />
        </div>

        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? 'Traitement...' : 'Valider'}
        </button>
      </form>
    </div>
  );
};

export default NouveauVirement;

