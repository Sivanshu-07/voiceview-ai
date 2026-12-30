import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { useAuth } from '../context/AuthContext';
import { EXPERIENCE_LEVEL_OPTIONS, JOB_ROLE_OPTIONS } from '../constants/options';

export default function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();

  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [targetRole, setTargetRole] = useState('JAVA_DEVELOPER');
  const [experienceLevel, setExperienceLevel] = useState('FRESHER');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const [fieldErrors, setFieldErrors] = useState({});

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setFieldErrors({});

    const nextFieldErrors = {};
    if (fullName.trim().length < 2) {
      nextFieldErrors.fullName = 'Full name must be at least 2 characters.';
    }
    if (!email.trim().includes('@')) {
      nextFieldErrors.email = 'Enter a valid email address.';
    }
    if (password.length < 8) {
      nextFieldErrors.password = 'Password must be at least 8 characters.';
    }

    if (Object.keys(nextFieldErrors).length > 0) {
      setFieldErrors(nextFieldErrors);
      return;
    }

    setSubmitting(true);
    try {
      await register({
        fullName: fullName.trim(),
        email: email.trim(),
        password,
        targetRole,
        experienceLevel,
      });
      navigate('/dashboard', { replace: true });
    } catch (err) {
      const responseData = err?.response?.data;
      if (responseData?.fieldErrors) {
        setFieldErrors(responseData.fieldErrors);
      }
      setError(
        responseData?.message ||
          'Unable to create account. Ensure the Spring Boot backend is running.'
      );
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="page-shell">
      <Navbar />
      <main className="container auth-main">
        <section className="auth-card">
          <h1 className="auth-title">Create your account</h1>
          <p className="auth-subtitle">
            Set your target role and experience level to personalize interview preparation.
          </p>

          <form onSubmit={handleSubmit} className="form-stack" noValidate>
            <div className="field">
              <label htmlFor="register-name">Full name</label>
              <input
                id="register-name"
                type="text"
                autoComplete="name"
                value={fullName}
                onChange={(event) => setFullName(event.target.value)}
                placeholder="Your full name"
                required
              />
              {fieldErrors.fullName && (
                <span className="field-error">{fieldErrors.fullName}</span>
              )}
            </div>

            <div className="field">
              <label htmlFor="register-email">Email address</label>
              <input
                id="register-email"
                type="email"
                autoComplete="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="you@example.com"
                required
              />
              {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
            </div>

            <div className="field">
              <label htmlFor="register-password">Password</label>
              <input
                id="register-password"
                type="password"
                autoComplete="new-password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                placeholder="Minimum 8 characters"
                required
              />
              {fieldErrors.password && (
                <span className="field-error">{fieldErrors.password}</span>
              )}
            </div>

            <div className="field-row">
              <div className="field">
                <label htmlFor="register-role">Target job role</label>
                <select
                  id="register-role"
                  value={targetRole}
                  onChange={(event) => setTargetRole(event.target.value)}
                >
                  {JOB_ROLE_OPTIONS.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="field">
                <label htmlFor="register-level">Experience level</label>
                <select
                  id="register-level"
                  value={experienceLevel}
                  onChange={(event) => setExperienceLevel(event.target.value)}
                >
                  {EXPERIENCE_LEVEL_OPTIONS.map((option) => (
                    <option key={option.value} value={option.value}>
                      {option.label}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            {error && (
              <p className="form-message error" role="alert">
                {error}
              </p>
            )}

            <button type="submit" className="btn-primary full-width" disabled={submitting}>
              {submitting ? 'Creating account...' : 'Create Account'}
            </button>
          </form>

          <p className="auth-footer-link">
            Already have an account? <Link to="/login">Sign in</Link>
          </p>
        </section>
      </main>
      <Footer />
    </div>
  );
}
