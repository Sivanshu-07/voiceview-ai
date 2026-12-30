import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { getMyInterviews } from '../services/interviewService';

export default function InterviewHistoryPage() {
  const [interviews, setInterviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    getMyInterviews()
      .then((data) => {
        if (active) setInterviews(data || []);
      })
      .catch((err) => {
        if (active) {
          setError(err?.response?.data?.message || 'Could not load interview history.');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, []);

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="panel-row">
          <div>
            <h1 className="section-title" style={{ marginBottom: 4 }}>
              Interview History
            </h1>
            <p className="section-subtitle">
              Review all past mock interviews, resume scores, and generated evaluation reports.
            </p>
          </div>
          <Link to="/roles" className="btn-primary">
            New Mock Interview
          </Link>
        </div>

        {error && (
          <p className="form-message error" role="alert" style={{ marginTop: 20 }}>
            {error}
          </p>
        )}

        <section className="panel" style={{ marginTop: 24 }}>
          {loading ? (
            <p className="capability-copy">Loading history...</p>
          ) : interviews.length === 0 ? (
            <p className="capability-copy">No mock interviews completed yet.</p>
          ) : (
            <div className="table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Job Role</th>
                    <th>Experience</th>
                    <th>Answered</th>
                    <th>Status</th>
                    <th>Overall Score</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {interviews.map((item) => (
                    <tr key={item.id}>
                      <td>{item.jobRoleLabel}</td>
                      <td>{item.experienceLevelLabel}</td>
                      <td className="tabular">
                        {item.answeredQuestions}/{item.totalQuestions}
                      </td>
                      <td>{item.status === 'COMPLETED' ? 'Completed' : 'In Progress'}</td>
                      <td className="tabular">
                        {item.overallScore !== null && item.overallScore !== undefined
                          ? `${item.overallScore}/100`
                          : '—'}
                      </td>
                      <td>
                        <Link
                          to={
                            item.status === 'COMPLETED'
                              ? `/interviews/${item.id}/report`
                              : `/interviews/${item.id}`
                          }
                          className="inline-link"
                        >
                          {item.status === 'COMPLETED' ? 'View Report' : 'Resume Interview'}
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </AppLayout>
  );
}
