import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import { getInterviewReport } from '../services/interviewService';

function ReportListCard({ title, items }) {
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

export default function InterviewResultPage() {
  const { interviewId } = useParams();

  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    getInterviewReport(interviewId)
      .then((data) => {
        if (active) setReport(data);
      })
      .catch((err) => {
        if (active) {
          setError(err?.response?.data?.message || 'Unable to load interview evaluation report.');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [interviewId]);

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="panel-row">
          <div>
            <h1 className="section-title" style={{ marginBottom: 4 }}>
              Interview Performance Report
            </h1>
            {report && (
              <p className="section-subtitle">
                {report.jobRoleLabel} · {report.experienceLevelLabel}
              </p>
            )}
          </div>
          <div className="button-group">
            <Link to="/roles" className="btn-primary">
              Start Another Interview
            </Link>
            <Link to="/dashboard" className="btn-secondary">
              Dashboard
            </Link>
          </div>
        </div>

        {loading ? (
          <p className="capability-copy" style={{ marginTop: 28 }}>
            Loading report...
          </p>
        ) : error ? (
          <p className="form-message error" role="alert" style={{ marginTop: 24 }}>
            {error}
          </p>
        ) : report ? (
          <div className="report-layout">
            <section className="panel score-banner">
              <div>
                <div className="meta-line">Overall Interview Score</div>
                <div className="score-value">{report.overallScore} / 100</div>
              </div>
              <div className="score-track">
                <div
                  className="score-fill"
                  style={{ width: `${Math.min(100, Math.max(0, report.overallScore))}%` }}
                />
              </div>
              <p className="capability-copy">{report.overallSummary}</p>
            </section>

            <div className="report-two-col">
              <article className="capability-card">
                <h2 className="capability-title">Technical Knowledge Assessment</h2>
                <p className="capability-copy">{report.technicalKnowledgeAssessment}</p>
              </article>
              <article className="capability-card">
                <h2 className="capability-title">Answer Quality Summary</h2>
                <p className="capability-copy">{report.answerQualitySummary}</p>
              </article>
            </div>

            <div className="report-two-col">
              <ReportListCard title="Strengths" items={report.strengths} />
              <ReportListCard title="Weaknesses" items={report.weaknesses} />
              <ReportListCard title="Areas for Improvement" items={report.areasForImprovement} />
              <ReportListCard title="Recommended Topics to Study" items={report.recommendedTopics} />
            </div>

            <ReportListCard
              title="Personalized Improvement Suggestions"
              items={report.personalizedSuggestions}
            />

            <section>
              <h2 className="section-title" style={{ marginTop: 12 }}>
                Question-Wise Evaluation
              </h2>
              <div className="resume-list">
                {(report.questions || []).map((q) => (
                  <article key={q.id} className="panel">
                    <div className="panel-row">
                      <span className="meta-line">
                        Question {q.questionOrder} · {q.topic}
                      </span>
                      {q.answered && <strong>Score: {q.questionScore}/100</strong>}
                    </div>
                    <h3 className="capability-title" style={{ marginTop: 8 }}>
                      {q.questionText}
                    </h3>
                    {q.answered ? (
                      <>
                        <p className="transcript-text">{q.transcribedText}</p>
                        <div className="rubric-grid">
                          <div>
                            <span className="meta-line">Accuracy</span>
                            <strong>{q.technicalAccuracyScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Relevance</span>
                            <strong>{q.relevanceScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Completeness</span>
                            <strong>{q.completenessScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Clarity</span>
                            <strong>{q.clarityScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Understanding</span>
                            <strong>{q.topicUnderstandingScore}/100</strong>
                          </div>
                        </div>
                        <p className="capability-copy" style={{ marginTop: 12 }}>
                          {q.feedback}
                        </p>
                      </>
                    ) : (
                      <p className="capability-copy">Not answered during this session.</p>
                    )}
                  </article>
                ))}
              </div>
            </section>
          </div>
        ) : null}
      </div>
    </AppLayout>
  );
}
