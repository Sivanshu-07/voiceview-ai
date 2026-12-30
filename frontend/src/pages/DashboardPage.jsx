import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { useAuth } from '../context/AuthContext';
import { getDashboardSummary } from '../services/dashboardService';

function formatScore(value) {
  return value === null || value === undefined ? '—' : `${value}/100`;
}

export default function DashboardPage() {
  const { user } = useAuth();
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    getDashboardSummary()
      .then((data) => {
        if (active) setSummary(data);
      })
      .catch((err) => {
        if (active) {
          setError(err?.response?.data?.message || 'Unable to load dashboard summary.');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  const scoredInterviews = (summary?.recentInterviews || []).filter(
    (item) => typeof item.overallScore === 'number'
  );

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="panel-row">
          <div>
            <h1 className="section-title" style={{ marginBottom: 4 }}>
              Welcome, {user?.fullName || 'Candidate'}
            </h1>
            <p className="section-subtitle">
              Track your interview performance, resume score, and prioritized skill improvements.
            </p>
          </div>
          <div className="button-group">
            <Link to="/roles" className="btn-primary">
              Start Mock Interview
            </Link>
            <Link to="/resumes" className="btn-secondary">
              Upload Resume
            </Link>
          </div>
        </div>

        {error && (
          <p className="form-message error" role="alert" style={{ marginTop: 20 }}>
            {error}
          </p>
        )}

        {loading ? (
          <p className="capability-copy" style={{ marginTop: 28 }}>
            Loading dashboard metrics...
          </p>
        ) : (
          <>
            <div className="stats-grid">
              <article className="panel stat-card">
                <span className="meta-line">Completed Interviews</span>
                <strong className="stat-value">
                  {summary?.totalCompletedInterviews ?? 0}
                </strong>
              </article>

              <article className="panel stat-card">
                <span className="meta-line">Average Interview Score</span>
                <strong className="stat-value">
                  {formatScore(summary?.averageInterviewScore)}
                </strong>
              </article>

              <article className="panel stat-card">
                <span className="meta-line">Latest Interview Score</span>
                <strong className="stat-value">
                  {formatScore(summary?.latestInterviewScore)}
                </strong>
              </article>

              <article className="panel stat-card">
                <span className="meta-line">Resume Analysis Score</span>
                <strong className="stat-value">
                  {formatScore(summary?.latestResumeScore)}
                </strong>
                {summary?.latestResumeId && (
                  <Link
                    to={`/resumes/${summary.latestResumeId}/analysis`}
                    className="stat-link"
                  >
                    View Report
                  </Link>
                )}
              </article>
            </div>

            <div className="report-two-col" style={{ marginTop: 24 }}>
              <section className="panel">
                <h2 className="capability-title">Recent Interview Scores</h2>
                {scoredInterviews.length === 0 ? (
                  <p className="capability-copy" style={{ marginTop: 10 }}>
                    Complete a mock interview to see your score progression chart.
                  </p>
                ) : (
                  <div className="bar-chart">
                    {scoredInterviews.map((item) => (
                      <div key={item.id} className="bar-row">
                        <div className="bar-label">
                          <span>{item.jobRoleLabel}</span>
                          <strong>{item.overallScore}/100</strong>
                        </div>
                        <div className="score-track">
                          <div
                            className="score-fill"
                            style={{ width: `${Math.min(100, Math.max(0, item.overallScore))}%` }}
                          />
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </section>

              <section className="panel">
                <h2 className="capability-title">Skill Improvement Suggestions</h2>
                {summary?.skillImprovementSuggestions?.length > 0 ? (
                  <ul className="report-list">
                    {summary.skillImprovementSuggestions.map((tip, idx) => (
                      <li key={idx}>{tip}</li>
                    ))}
                  </ul>
                ) : (
                  <p className="capability-copy" style={{ marginTop: 10 }}>
                    Run a resume analysis or skill gap report to get personalized study suggestions.
                  </p>
                )}
              </section>
            </div>

            <section className="panel" style={{ marginTop: 24 }}>
              <div className="panel-row">
                <h2 className="capability-title" style={{ margin: 0 }}>
                  Recent Interviews
                </h2>
                <Link to="/history" className="btn-secondary">
                  View All History
                </Link>
              </div>

              {(summary?.recentInterviews || []).length === 0 ? (
                <p className="capability-copy" style={{ marginTop: 12 }}>
                  No interviews recorded yet.
                </p>
              ) : (
                <div className="table-wrap">
                  <table className="data-table">
                    <thead>
                      <tr>
                        <th>Role</th>
                        <th>Level</th>
                        <th>Status</th>
                        <th>Score</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {summary.recentInterviews.map((interview) => (
                        <tr key={interview.id}>
                          <td>{interview.jobRoleLabel}</td>
                          <td>{interview.experienceLevelLabel}</td>
                          <td>{interview.status === 'COMPLETED' ? 'Completed' : 'In Progress'}</td>
                          <td className="tabular">{formatScore(interview.overallScore)}</td>
                          <td>
                            <Link
                              to={
                                interview.status === 'COMPLETED'
                                  ? `/interviews/${interview.id}/report`
                                  : `/interviews/${interview.id}`
                              }
                              className="inline-link"
                            >
                              {interview.status === 'COMPLETED' ? 'View Report' : 'Continue'}
                            </Link>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </section>
          </>
        )}
      </div>
    </AppLayout>
  );
}
