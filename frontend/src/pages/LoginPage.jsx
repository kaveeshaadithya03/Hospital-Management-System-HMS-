import React, { useState, useEffect, useContext } from 'react';
import { useNavigate } from 'react-router-dom';
import API from '../services/api';
import { AuthContext } from '../context/AuthContext';

export default function LoginPage() {
  const [isRegister, setIsRegister] = useState(false);
  const [departments, setDepartments] = useState([]);
  const [formData, setFormData] = useState({
    username: '',
    password: '',
    fullName: '',
    email: '',
    role: 'DOCTOR',
    specialization: 'General Practice',
    qualifications: 'MBBS, MD',
    experience: '3 Years',
    phone: '',
    departmentId: ''
  });

  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [loading, setLoading] = useState(false);

  const { login } = useContext(AuthContext);
  const navigate = useNavigate();

  useEffect(() => {
    if (isRegister) {
      fetchDepartments();
    }
  }, [isRegister]);

  const fetchDepartments = async () => {
    try {
      const res = await API.get('/departments');
      setDepartments(res.data);
      if (res.data.length > 0) {
        setFormData((prev) => ({ ...prev, departmentId: res.data[0].id }));
      }
    } catch (e) {
      // Ignore if departments fail to load
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setInfo('');
    setLoading(true);

    try {
      if (isRegister) {
        const res = await API.post('/auth/register', formData);
        if (formData.role === 'DOCTOR') {
          setInfo('Your registration request has been submitted! As a Doctor, your account status is Pending administrator approval before you can log in.');
          setIsRegister(false);
        } else {
          login(res.data);
          navigate('/dashboard');
        }
      } else {
        const res = await API.post('/auth/login', {
          username: formData.username,
          password: formData.password
        });
        login(res.data);
        navigate('/dashboard');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Authentication failed. Please check credentials.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-container">
      <div className="login-card">
        <h2 style={{ textAlign: 'center', marginBottom: '8px', color: '#1e293b' }}>
          🏥 Hospital System
        </h2>
        <p style={{ textAlign: 'center', color: '#64748b', marginBottom: '20px' }}>
          {isRegister ? 'Register Account' : 'Sign in to access your dashboard'}
        </p>

        {error && <div className="alert-error" style={{ lineHeight: '1.4' }}>{error}</div>}
        {info && (
          <div style={{ backgroundColor: '#eff6ff', color: '#1d4ed8', padding: '12px', borderRadius: '8px', marginBottom: '16px', fontSize: '0.9rem', lineHeight: '1.4' }}>
            {info}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          {isRegister && (
            <>
              <div className="form-group">
                <label className="form-label">Full Name *</label>
                <input
                  type="text"
                  name="fullName"
                  className="input"
                  value={formData.fullName}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label">Email Address *</label>
                <input
                  type="email"
                  name="email"
                  className="input"
                  value={formData.email}
                  onChange={handleChange}
                  required
                />
              </div>
            </>
          )}

          <div className="form-group">
            <label className="form-label">Username *</label>
            <input
              type="text"
              name="username"
              className="input"
              value={formData.username}
              onChange={handleChange}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Password *</label>
            <input
              type="password"
              name="password"
              className="input"
              value={formData.password}
              onChange={handleChange}
              required
            />
          </div>

          {isRegister && (
            <>
              <div className="form-group">
                <label className="form-label">Role *</label>
                <select
                  name="role"
                  className="select"
                  value={formData.role}
                  onChange={handleChange}
                >
                  <option value="DOCTOR">Doctor (Requires Admin Approval)</option>
                  <option value="RECEPTIONIST">Receptionist</option>
                </select>
              </div>

              {formData.role === 'DOCTOR' && (
                <>
                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                    <div className="form-group">
                      <label className="form-label">Specialization *</label>
                      <input
                        type="text"
                        name="specialization"
                        className="input"
                        value={formData.specialization}
                        onChange={handleChange}
                        placeholder="e.g. Cardiologist"
                        required
                      />
                    </div>

                    <div className="form-group">
                      <label className="form-label">Phone Number *</label>
                      <input
                        type="text"
                        name="phone"
                        className="input"
                        value={formData.phone}
                        onChange={handleChange}
                        placeholder="0771234567"
                        required
                      />
                    </div>
                  </div>

                  <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                    <div className="form-group">
                      <label className="form-label">Qualifications</label>
                      <input
                        type="text"
                        name="qualifications"
                        className="input"
                        value={formData.qualifications}
                        onChange={handleChange}
                        placeholder="MBBS, MD"
                      />
                    </div>

                    <div className="form-group">
                      <label className="form-label">Experience</label>
                      <input
                        type="text"
                        name="experience"
                        className="input"
                        value={formData.experience}
                        onChange={handleChange}
                        placeholder="e.g. 5 Years"
                      />
                    </div>
                  </div>

                  {departments.length > 0 && (
                    <div className="form-group">
                      <label className="form-label">Department *</label>
                      <select
                        name="departmentId"
                        className="select"
                        value={formData.departmentId}
                        onChange={handleChange}
                        required
                      >
                        {departments.map((d) => (
                          <option key={d.id} value={d.id}>{d.name}</option>
                        ))}
                      </select>
                    </div>
                  )}
                </>
              )}
            </>
          )}

          <button
            type="submit"
            className="btn btn-primary"
            style={{ width: '100%', marginTop: '12px', justifyContent: 'center' }}
            disabled={loading}
          >
            {loading ? 'Processing...' : isRegister ? 'Submit Registration' : 'Login'}
          </button>
        </form>

        <div style={{ textAlign: 'center', marginTop: '20px' }}>
          <button
            type="button"
            onClick={() => {
              setIsRegister(!isRegister);
              setError('');
              setInfo('');
            }}
            style={{ background: 'none', border: 'none', color: '#2563eb', cursor: 'pointer', fontWeight: 500 }}
          >
            {isRegister ? 'Already registered? Sign in' : "New User / Doctor? Register here"}
          </button>
        </div>

        {!isRegister && (
          <div style={{ marginTop: '20px', paddingTop: '16px', borderTop: '1px solid #e2e8f0', textAlign: 'center', fontSize: '0.85rem', color: '#64748b' }}>
            🔐 Built-in Admin Credentials: <br />
            <strong>Username:</strong> admin | <strong>Password:</strong> admin123
          </div>
        )}
      </div>
    </div>
  );
}
