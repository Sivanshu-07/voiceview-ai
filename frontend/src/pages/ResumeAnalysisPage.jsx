import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { analyzeResume, getResumeAnalysis } from '../services/resumeService';

function ListSection({ title, items, emptyText }) {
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
        <p className="capability-copy">{emptyText}</p>
      )}
    </article>
  );
}

export default function ResumeAnalysisPage() {
  const { resumeId } = useParams();

  const [analysis, setAnalysis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [analyzing, setAnalyzing] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError('');

    getResumeAnalysis(resumeId)
      .then((data) => {
        if (active) setAnalysis(data);
      })
      .catch((err) => {
        if (!active) return;
        if (err?.response?.status !== 404) {
          setError(
            err?.response?.data?.message || 'Could not load resume analysis from the backend.'
          );
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [resumeId]);

  async function handleRunAnalysis() {
    setAnalyzing(true);
    setError('');
    try {
      const result = await analyzeResume(resumeId);
      setAnalysis(result);
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          'Gemini analysis failed. Ensure GEMINI_API_KEY is configured on the Spring Boot backend.'
      );
    } finally {
      setAnalyzing(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="panel-row">
          <div className="section-header" style={{ marginBottom: 0 }}>
            <h1 className="section-title">Resume Analysis Report</h1>
            <p className="section-subtitle">
              {analysis?.originalFilename
                ? `Gemini AI evaluation for ${analysis.originalFilename}`
                : 'Generate a real AI evaluation grounded in your extracted PDF resume text.'}
            </p>
          </div>

          <div className="button-group">
            <Link to="/resumes" className="btn-secondary">
              Back to Resumes
            </Link>
            <button
              type="button"
              className="btn-primary"
              onClick={handleRunAnalysis}
              disabled={analyzing || loading}
            >
              {analyzing
                ? 'Analyzing with Gemini...'
                : analysis
                  ? 'Re-analyze Resume'
                  : 'Run Gemini Analysis'}
            </button>
          </div>
        </div>

        {error && (
          <p className="form-message error" role="alert" style={{ marginTop: 20 }}>
            {error}
          </p>
        )}

        {loading ? (
          <p className="capability-copy" style={{ marginTop: 32 }}>
            Loading analysis report...
          </p>
        ) : !analysis ? (
          <section className="panel" style={{ marginTop: 32 }}>
            <h2 className="capability-title">No analysis generated yet</h2>
            <p className="capability-copy">
              Click <strong>Run Gemini Analysis</strong> to send this resume&apos;s extracted text
              to Google Gemini through the Spring Boot backend and save a structured report in
              MySQL.
            </p>
          </section>
        ) : (
          <div className="report-layout">
            <section className="panel score-banner">
              <div>
                <div className="meta-line">Overall Resume Score</div>
                <div className="score-value">{analysis.overallScore} / 100</div>
              </div>
              <div className="score-track">
                <div
                  className="score-fill"
                  style={{ width: `${Math.min(100, Math.max(0, analysis.overallScore))}%` }}
                />
              </div>
            </section>

            <div className="capabilities-grid">
              <ListSection
                title="Technical Skills"
                items={analysis.technicalSkills}
                emptyText="No technical skills listed."
              />
              <ListSection
                title="Programming Languages"
                items={analysis.programmingLanguages}
                emptyText="No programming languages listed."
              />
              <ListSection
                title="Frameworks & Libraries"
                items={analysis.frameworks}
                emptyText="No frameworks listed."
              />
            </div>

            <div className="capabilities-grid">
              <article className="capability-card">
                <h2 className="capability-title">Projects</h2>
                <p className="capability-copy">{analysis.projectsSummary || 'Not specified.'}</p>
              </article>
              <article className="capability-card">
                <h2 className="capability-title">Education</h2>
                <p className="capability-copy">{analysis.educationSummary || 'Not specified.'}</p>
              </article>
              <article className="capability-card">
                <h2 className="capability-title">Experience</h2>
                <p className="capability-copy">{analysis.experienceSummary || 'Not specified.'}</p>
              </article>
            </div>

            <div className="report-two-col">
              <ListSection
                title="Strengths"
                items={analysis.strengths}
                emptyText="No strengths returned."
              />
              <ListSection
                title="Weaknesses"
                items={analysis.weaknesses}
                emptyText="No weaknesses returned."
              />
              <ListSection
                title="Missing Keywords"
                items={analysis.missingKeywords}
                emptyText="No missing keywords identified."
              />
              <ListSection
                title="Improvement Suggestions"
                items={analysis.improvementSuggestions}
                emptyText="No suggestions returned."
              />
            </div>
          </div>
        )}
      </div>
    </AppLayout>
  );
}
