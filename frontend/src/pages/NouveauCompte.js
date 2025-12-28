import React, { useState } from 'react';
import api from '../services/api';
import './Form.css';

const NouveauCompte = () => {
  const [formData, setFormData] = useState({
    rib: '',
    numeroIdentiteClient: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

  const validateRIB = (rib) => {
    return /^[0-9]{24}$/.test(rib);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value,
    });
    
    // Validation en temps réel pour le RIB
    if (name === 'rib' && value) {
      if (!validateRIB(value)) {
        setError('Le RIB doit contenir exactement 24 chiffres');
      } else {
        setError('');
      }
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await api.post('/agent/comptes', formData);
      setSuccess('Compte bancaire créé avec succès.');
      setFormData({
        rib: '',
        numeroIdentiteClient: '',
      });
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors de la création du compte';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Nouveau compte bancaire</h2>
      <form onSubmit={handleSubmit} className="form">
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-group">
          <label htmlFor="rib">RIB (24 chiffres) *</label>
          <input
            type="text"
            id="rib"
            name="rib"
            value={formData.rib}
            onChange={handleChange}
            required
            pattern="[0-9]{24}"
            maxLength="24"
            placeholder="123456789012345678901234"
            className={formData.rib && !validateRIB(formData.rib) ? 'error-input' : ''}
          />
          {formData.rib && !validateRIB(formData.rib) && (
            <span className="field-error">Le RIB doit contenir exactement 24 chiffres</span>
          )}
        </div>

        <div className="form-group">
          <label htmlFor="numeroIdentiteClient">Numéro d'identité du client *</label>
          <input
            type="text"
            id="numeroIdentiteClient"
            name="numeroIdentiteClient"
            value={formData.numeroIdentiteClient}
            onChange={handleChange}
            required
          />
        </div>

        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? 'Création...' : 'Créer'}
        </button>
      </form>
    </div>
  );
};

export default NouveauCompte;

