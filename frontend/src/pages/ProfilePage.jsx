import { useEffect, useState } from 'react';
import AppLayout from '../components/AppLayout';
import { useAuth } from '../context/AuthContext';
import { EXPERIENCE_LEVEL_OPTIONS, JOB_ROLE_OPTIONS } from '../constants/options';

export default function ProfilePage() {
  const { user, refreshProfile, updateProfile } = useAuth();

  const [fullName, setFullName] = useState(user?.fullName || '');
  const [targetRole, setTargetRole] = useState(user?.targetRole || 'JAVA_DEVELOPER');
  const [experienceLevel, setExperienceLevel] = useState(user?.experienceLevel || 'FRESHER');
  const [bio, setBio] = useState(user?.bio || '');
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    refreshProfile()
      .then((profile) => {
        if (!active) return;
        setFullName(profile.fullName || '');
        setTargetRole(profile.targetRole || 'JAVA_DEVELOPER');
        setExperienceLevel(profile.experienceLevel || 'FRESHER');
        setBio(profile.bio || '');
      })
      .catch(() => {
        if (!active) return;
        setError('Could not load profile from the backend.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [refreshProfile]);

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage('');
    setError('');

    if (fullName.trim().length < 2) {
      setError('Full name must be at least 2 characters.');
      return;
    }

    setSaving(true);
    try {
      await updateProfile({
        fullName: fullName.trim(),
        targetRole,
        experienceLevel,
        bio: bio.trim(),
      });
      setMessage('Profile updated successfully.');
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to update profile.');
    } finally {
      setSaving(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="section-header">
          <h1 className="section-title">User Profile</h1>
          <p className="section-subtitle">
            Manage your account details and interview preparation preferences.
          </p>
        </div>

        <section className="panel profile-panel">
          {loading ? (
            <p className="capability-copy">Loading profile...</p>
          ) : (
            <form onSubmit={handleSubmit} className="form-stack" noValidate>
              <div className="field">
                <label htmlFor="profile-email">Email address</label>
                <input id="profile-email" type="email" value={user?.email || ''} disabled />
              </div>

              <div className="field">
                <label htmlFor="profile-name">Full name</label>
                <input
                  id="profile-name"
                  type="text"
                  value={fullName}
                  onChange={(event) => setFullName(event.target.value)}
                  required
                />
              </div>

              <div className="field-row">
                <div className="field">
                  <label htmlFor="profile-role">Target job role</label>
                  <select
                    id="profile-role"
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
                  <label htmlFor="profile-level">Experience level</label>
                  <select
                    id="profile-level"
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

              <div className="field">
                <label htmlFor="profile-bio">Short bio</label>
                <textarea
                  id="profile-bio"
                  rows={4}
                  maxLength={500}
                  value={bio}
                  onChange={(event) => setBio(event.target.value)}
                  placeholder="Share your background or upcoming interview goals."
                />
              </div>

              {message && <p className="form-message success">{message}</p>}
              {error && (
                <p className="form-message error" role="alert">
                  {error}
                </p>
              )}

              <div>
                <button type="submit" className="btn-primary" disabled={saving}>
                  {saving ? 'Saving...' : 'Save Changes'}
                </button>
              </div>
            </form>
          )}
        </section>
      </div>
    </AppLayout>
  );
}
