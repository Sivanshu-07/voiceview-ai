import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { useAuth } from '../context/AuthContext';
import { getMyResumes } from '../services/resumeService';
import { getInterviewOptions, startInterview } from '../services/interviewService';
import { EXPERIENCE_LEVEL_OPTIONS, JOB_ROLE_OPTIONS } from '../constants/options';

export default function InterviewSetupPage() {
  const { user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  const [jobRoles, setJobRoles] = useState(JOB_ROLE_OPTIONS);
  const [experienceLevels, setExperienceLevels] = useState(EXPERIENCE_LEVEL_OPTIONS);
  const [resumes, setResumes] = useState([]);

  const [jobRole, setJobRole] = useState(
    location.state?.jobRole || user?.targetRole || 'JAVA_DEVELOPER'
  );
  const [experienceLevel, setExperienceLevel] = useState(
    location.state?.experienceLevel || user?.experienceLevel || 'FRESHER'
  );
  const [resumeId, setResumeId] = useState('');
  const [starting, setStarting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    Promise.allSettled([getInterviewOptions(), getMyResumes()]).then(
      ([optionsResult, resumesResult]) => {
        if (!active) return;
        if (optionsResult.status === 'fulfilled') {
          setJobRoles(optionsResult.value.jobRoles || JOB_ROLE_OPTIONS);
          setExperienceLevels(optionsResult.value.experienceLevels || EXPERIENCE_LEVEL_OPTIONS);
        }
        if (resumesResult.status === 'fulfilled') {
          setResumes(resumesResult.value || []);
        }
      }
    );

    return () => {
      active = false;
    };
  }, []);

  async function handleStart(event) {
    event.preventDefault();
    setError('');
    setStarting(true);

    try {
      const payload = {
        jobRole,
        experienceLevel,
        resumeId: resumeId ? Number(resumeId) : null,
      };
      const interview = await startInterview(payload);
      navigate(`/interviews/${interview.id}`);
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          'Could not generate interview questions. Ensure GEMINI_API_KEY is configured on Spring Boot.'
      );
    } finally {
      setStarting(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="section-header">
          <h1 className="section-title">Interview Setup</h1>
          <p className="section-subtitle">
            Gemini will dynamically generate 5 tailored technical questions based on your selected
            role, experience level, and optional resume context.
          </p>
        </div>

        <form onSubmit={handleStart} className="panel profile-panel form-stack">
          <div className="field-row">
            <div className="field">
              <label htmlFor="setup-role">Target job role</label>
              <select
                id="setup-role"
                value={jobRole}
                onChange={(event) => setJobRole(event.target.value)}
              >
                {jobRoles.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>

            <div className="field">
              <label htmlFor="setup-level">Experience level</label>
              <select
                id="setup-level"
                value={experienceLevel}
                onChange={(event) => setExperienceLevel(event.target.value)}
              >
                {experienceLevels.map((option) => (
                  <option key={option.value} value={option.value}>
                    {option.label}
                  </option>
                ))}
              </select>
            </div>
          </div>

          <div className="field">
            <label htmlFor="setup-resume">Attach resume for personalized questions (optional)</label>
            <select
              id="setup-resume"
              value={resumeId}
              onChange={(event) => setResumeId(event.target.value)}
            >
              <option value="">No resume attached</option>
              {resumes.map((resume) => (
                <option key={resume.id} value={resume.id}>
                  {resume.originalFilename}
                </option>
              ))}
            </select>
          </div>

          {error && (
            <p className="form-message error" role="alert">
              {error}
            </p>
          )}

          <div className="button-group">
            <button type="submit" className="btn-primary" disabled={starting}>
              {starting ? 'Generating 5 Questions...' : 'Start Mock Interview'}
            </button>
            <Link to="/roles" className="btn-secondary">
              Back to Roles
            </Link>
          </div>
        </form>
      </div>
    </AppLayout>
  );
}
