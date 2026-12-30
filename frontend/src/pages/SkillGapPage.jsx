import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { useAuth } from '../context/AuthContext';
import { getMyResumes } from '../services/resumeService';
import {
  generateSkillGapReport,
  getMySkillGapReports,
} from '../services/skillGapService';
import { EXPERIENCE_LEVEL_OPTIONS, JOB_ROLE_OPTIONS } from '../constants/options';

function SkillListCard({ title, items }) {
  return (
    <article className="capability-card">
      <h2 className="capability-title">{title}</h2>
      {items && items.length > 0 ? (
        <ul className="report-list">
          {items.map((item, idx) => (
            <li key={`${title}-${idx}`}>{item}</li>
          ))}
        </ul>
      ) : (
        <p className="capability-copy">None listed.</p>
      )}
    </article>
  );
}

export default function SkillGapPage() {
  const { user } = useAuth();

  const [resumes, setResumes] = useState([]);
  const [reports, setReports] = useState([]);
  const [selectedReport, setSelectedReport] = useState(null);

  const [resumeId, setResumeId] = useState('');
  const [targetJobRole, setTargetJobRole] = useState(user?.targetRole || 'JAVA_DEVELOPER');
  const [experienceLevel, setExperienceLevel] = useState(user?.experienceLevel || 'FRESHER');

  const [loading, setLoading] = useState(true);
  const [generating, setGenerating] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    Promise.allSettled([getMyResumes(), getMySkillGapReports()])
      .then(([resumesResult, reportsResult]) => {
        if (!active) return;
        if (resumesResult.status === 'fulfilled') {
          const list = resumesResult.value || [];
          setResumes(list);
          if (list.length > 0) setResumeId(String(list[0].id));
        }
        if (reportsResult.status === 'fulfilled') {
          const list = reportsResult.value || [];
          setReports(list);
          if (list.length > 0) setSelectedReport(list[0]);
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  async function handleGenerate(event) {
    event.preventDefault();
    if (!resumeId) {
      setError('Upload a PDF resume before running skill gap analysis.');
      return;
    }

    setGenerating(true);
    setError('');
    try {
      const report = await generateSkillGapReport({
        resumeId: Number(resumeId),
        targetJobRole,
        experienceLevel,
      });
      setReports((prev) => [report, ...prev]);
      setSelectedReport(report);
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          'Skill gap generation failed. Ensure GEMINI_API_KEY is configured on Spring Boot.'
      );
    } finally {
      setGenerating(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="section-header">
          <h1 className="section-title">Skill Gap Analysis</h1>
          <p className="section-subtitle">
            Compare your uploaded resume against target job role expectations and generate a
            prioritized learning roadmap using Gemini.
          </p>
        </div>

        {loading ? (
          <p className="capability-copy">Loading resumes and previous reports...</p>
        ) : resumes.length === 0 ? (
          <section className="panel">
            <p className="capability-copy">
              You need at least one uploaded resume to compare against a job role.
            </p>
            <div className="hero-actions">
              <Link to="/resumes" className="btn-primary">
                Upload Resume
              </Link>
            </div>
          </section>
        ) : (
          <>
            <form onSubmit={handleGenerate} className="panel form-stack">
              <div className="field-row">
                <div className="field">
                  <label htmlFor="gap-resume">Resume</label>
                  <select
                    id="gap-resume"
                    value={resumeId}
                    onChange={(event) => setResumeId(event.target.value)}
                  >
                    {resumes.map((resume) => (
                      <option key={resume.id} value={resume.id}>
                        {resume.originalFilename}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="field">
                  <label htmlFor="gap-role">Target job role</label>
                  <select
                    id="gap-role"
                    value={targetJobRole}
                    onChange={(event) => setTargetJobRole(event.target.value)}
                  >
                    {JOB_ROLE_OPTIONS.map((option) => (
                      <option key={option.value} value={option.value}>
                        {option.label}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="field">
                  <label htmlFor="gap-level">Experience level</label>
                  <select
                    id="gap-level"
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

              <div>
                <button type="submit" className="btn-primary" disabled={generating}>
                  {generating ? 'Analyzing Skill Gaps...' : 'Generate Skill Gap Report'}
                </button>
              </div>
            </form>

            {selectedReport && (
              <div className="report-layout">
                <section className="panel score-banner">
                  <div className="panel-row">
                    <div>
                      <div className="meta-line">
                        {selectedReport.targetJobRoleLabel} · {selectedReport.experienceLevelLabel}{' '}
                        · {selectedReport.resumeFilename}
                      </div>
                      <div className="score-value">{selectedReport.matchPercentage}% Match</div>
                    </div>
                  </div>
                  <div className="score-track">
                    <div
                      className="score-fill"
                      style={{
                        width: `${Math.min(100, Math.max(0, selectedReport.matchPercentage))}%`,
                      }}
                    />
                  </div>
                </section>

                <div className="report-two-col">
                  <SkillListCard title="Existing Skills" items={selectedReport.existingSkills} />
                  <SkillListCard title="Missing Skills" items={selectedReport.missingSkills} />
                  <SkillListCard
                    title="Skills Requiring Improvement"
                    items={selectedReport.skillsToImprove}
                  />
                  <SkillListCard
                    title="Recommended Technologies"
                    items={selectedReport.recommendedTechnologies}
                  />
                </div>

                <SkillListCard
                  title="Suggested Learning Roadmap"
                  items={selectedReport.learningRoadmap}
                />
              </div>
            )}

            {reports.length > 1 && (
              <section className="panel" style={{ marginTop: 28 }}>
                <h2 className="capability-title">Saved Reports</h2>
                <div className="resume-list">
                  {reports.map((report) => (
                    <div key={report.id} className="panel-row">
                      <span>
                        {report.targetJobRoleLabel} · {report.experienceLevelLabel} ·{' '}
                        {report.matchPercentage}%
                      </span>
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => setSelectedReport(report)}
                      >
                        View
                      </button>
                    </div>
                  ))}
                </div>
              </section>
            )}
          </>
        )}
      </div>
    </AppLayout>
  );
}
