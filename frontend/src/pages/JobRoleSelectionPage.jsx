import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { useAuth } from '../context/AuthContext';
import { EXPERIENCE_LEVEL_OPTIONS, JOB_ROLE_OPTIONS } from '../constants/options';

const ROLE_DESCRIPTIONS = {
  JAVA_DEVELOPER: 'Core Java, OOP, Collections, multithreading, Spring Boot, and SQL.',
  BACKEND_DEVELOPER: 'REST APIs, databases, authentication, caching, and system design basics.',
  SOFTWARE_ENGINEER: 'Data structures, algorithms, design principles, and problem solving.',
  FULL_STACK_DEVELOPER: 'React, JavaScript, REST APIs, relational databases, and deployment.',
  PYTHON_DEVELOPER: 'Python fundamentals, OOP, APIs, testing, and data handling.',
  DATA_ANALYST: 'SQL queries, data cleaning, statistics, visualization, and reporting.',
};

export default function JobRoleSelectionPage() {
  const { user, updateProfile } = useAuth();
  const navigate = useNavigate();

  const [selectedRole, setSelectedRole] = useState(user?.targetRole || 'JAVA_DEVELOPER');
  const [selectedLevel, setSelectedLevel] = useState(user?.experienceLevel || 'FRESHER');
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');

  async function handleContinue() {
    setError('');
    setSaving(true);
    try {
      await updateProfile({
        fullName: user?.fullName || 'Candidate',
        targetRole: selectedRole,
        experienceLevel: selectedLevel,
        bio: user?.bio || '',
      });
      navigate('/interviews/setup', {
        state: { jobRole: selectedRole, experienceLevel: selectedLevel },
      });
    } catch (err) {
      setError(err?.response?.data?.message || 'Could not save role preference.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="section-header">
          <h1 className="section-title">Select Target Job Role</h1>
          <p className="section-subtitle">
            Your chosen role and experience level guide Gemini when generating interview questions
            and evaluating answers.
          </p>
        </div>

        <div className="capabilities-grid">
          {JOB_ROLE_OPTIONS.map((role) => (
            <button
              key={role.value}
              type="button"
              onClick={() => setSelectedRole(role.value)}
              className={`choice-card ${selectedRole === role.value ? 'selected' : ''}`}
            >
              <h2 className="capability-title">{role.label}</h2>
              <p className="capability-copy">{ROLE_DESCRIPTIONS[role.value]}</p>
            </button>
          ))}
        </div>

        <div className="resume-section">
          <h2 className="capability-title">Experience Level</h2>
          <div className="level-row">
            {EXPERIENCE_LEVEL_OPTIONS.map((level) => (
              <button
                key={level.value}
                type="button"
                onClick={() => setSelectedLevel(level.value)}
                className={`choice-button ${selectedLevel === level.value ? 'selected' : ''}`}
              >
                {level.label}
              </button>
            ))}
          </div>
        </div>

        {error && (
          <p className="form-message error" role="alert" style={{ marginTop: 16 }}>
            {error}
          </p>
        )}

        <div className="hero-actions">
          <button
            type="button"
            className="btn-primary"
            onClick={handleContinue}
            disabled={saving}
          >
            {saving ? 'Saving...' : 'Continue to Interview Setup'}
          </button>
        </div>
      </div>
    </AppLayout>
  );
}
