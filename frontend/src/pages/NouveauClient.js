import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import './Form.css';

const NouveauClient = () => {
  const [formData, setFormData] = useState({
    nom: '',
    prenom: '',
    numeroIdentite: '',
    dateAnniversaire: '',
    email: '',
    adressePostale: '',
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const validateField = (name, value) => {
    const newErrors = { ...errors };
    
    switch (name) {
      case 'email':
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (value && !emailRegex.test(value)) {
          newErrors.email = 'Email invalide';
        } else {
          delete newErrors.email;
        }
        break;
      case 'numeroIdentite':
        if (value && value.length < 3) {
          newErrors.numeroIdentite = 'Le numéro d\'identité doit contenir au moins 3 caractères';
        } else {
          delete newErrors.numeroIdentite;
        }
        break;
      case 'dateAnniversaire':
        if (value) {
          const date = new Date(value);
          const today = new Date();
          if (date > today) {
            newErrors.dateAnniversaire = 'La date ne peut pas être dans le futur';
          } else {
            delete newErrors.dateAnniversaire;
          }
        }
        break;
      default:
        if (value && value.trim().length === 0) {
          newErrors[name] = 'Ce champ est requis';
        } else {
          delete newErrors[name];
        }
    }
    
    setErrors(newErrors);
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData({
      ...formData,
      [name]: value,
    });
    validateField(name, value);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    setLoading(true);

    try {
      await api.post('/agent/clients', formData);
      setSuccess('Client créé avec succès. Les identifiants ont été envoyés par email.');
      setFormData({
        nom: '',
        prenom: '',
        numeroIdentite: '',
        dateAnniversaire: '',
        email: '',
        adressePostale: '',
      });
    } catch (err) {
      const message = err.response?.data?.message || 'Erreur lors de la création du client';
      setError(message.replace(/"/g, ''));
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Ajouter un nouveau client</h2>
      <form onSubmit={handleSubmit} className="form">
        {error && <div className="error-message">{error}</div>}
        {success && <div className="success-message">{success}</div>}
        
        <div className="form-group">
          <label htmlFor="nom">Nom *</label>
          <input
            type="text"
            id="nom"
            name="nom"
            value={formData.nom}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="prenom">Prénom *</label>
          <input
            type="text"
            id="prenom"
            name="prenom"
            value={formData.prenom}
            onChange={handleChange}
            required
          />
        </div>

        <div className="form-group">
          <label htmlFor="numeroIdentite">Numéro d'identité *</label>
          <input
            type="text"
            id="numeroIdentite"
            name="numeroIdentite"
            value={formData.numeroIdentite}
            onChange={handleChange}
            onBlur={(e) => validateField('numeroIdentite', e.target.value)}
            required
            className={errors.numeroIdentite ? 'error-input' : ''}
          />
          {errors.numeroIdentite && <span className="field-error">{errors.numeroIdentite}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="dateAnniversaire">Date d'anniversaire *</label>
          <input
            type="date"
            id="dateAnniversaire"
            name="dateAnniversaire"
            value={formData.dateAnniversaire}
            onChange={handleChange}
            onBlur={(e) => validateField('dateAnniversaire', e.target.value)}
            max={new Date().toISOString().split('T')[0]}
            required
            className={errors.dateAnniversaire ? 'error-input' : ''}
          />
          {errors.dateAnniversaire && <span className="field-error">{errors.dateAnniversaire}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="email">Email *</label>
          <input
            type="email"
            id="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            onBlur={(e) => validateField('email', e.target.value)}
            required
            className={errors.email ? 'error-input' : ''}
          />
          {errors.email && <span className="field-error">{errors.email}</span>}
        </div>

        <div className="form-group">
          <label htmlFor="adressePostale">Adresse postale *</label>
          <textarea
            id="adressePostale"
            name="adressePostale"
            value={formData.adressePostale}
            onChange={handleChange}
            required
            rows="3"
          />
        </div>

        <button type="submit" disabled={loading} className="submit-btn">
          {loading ? 'Création...' : 'Créer'}
        </button>
      </form>
    </div>
  );
};

export default NouveauClient;

