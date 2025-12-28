import React, { useState } from 'react';
import api from '../services/api';
import './Form.css';

const ChangePassword = () => {
  const [formData, setFormData] = useState({
    oldPassword: '',
    newPassword: '',
  });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);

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
      await api.post('/auth/change-password', formData);
      setSuccess('Mot de passe modifié avec succès.');
      setFormData({
        oldPassword: '',
        newPassword: '',
      });
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors de la modification du mot de passe';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Changer le mot de passe</h2>
      <form onSubmit={handleSubmit} className="form">
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-group">
          <label htmlFor="oldPassword">Ancien mot de passe *</label>
          <input
            type="password"
            id="oldPassword"
            name="oldPassword"
            value={formData.oldPassword}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="newPassword">Nouveau mot de passe *</label>
          <input
            type="password"
            id="newPassword"
            name="newPassword"
            value={formData.newPassword}
            onChange={handleChange}
            required
            minLength="6"
          />
        </div>

        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? 'Modification...' : 'Modifier'}
        </button>
      </form>
    </div>
  );
};

export default ChangePassword;

