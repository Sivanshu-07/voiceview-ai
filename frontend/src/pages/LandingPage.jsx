import { useState } from 'react';
import Navbar from '../components/Navbar';
import Footer from '../components/Footer';
import { checkBackendHealth } from '../services/healthService';

const CAPABILITIES = [
  {
    title: '01. Structured Resume Analysis',
    description:
      'Upcoming module will send uploaded resumes through Spring Boot to evaluate skill coverage, formatting clarity, and role alignment.',
    wide: true,
  },
  {
    title: '02. Voice-First Mock Interviews',
    description:
      'Upcoming Whisper speech-to-text integration orchestrated exclusively on the backend to preserve API key security.',
    wide: false,
  },
  {
    title: '03. Layered Spring Boot API',
    description:
      'Clean separation across controllers, services, service implementations, DTOs, entities, repositories, and configuration.',
    wide: false,
  },
  {
    title: '04. Evaluation & Follow-Up Prompts',
    description:
      'Planned Gemini API integration on the server side will generate tailored technical questions and concise feedback reports.',
    wide: true,
  },
];

export default function LandingPage() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  async function handleHealthCheck() {
    setLoading(true);
    setError('');
    setResult(null);

    try {
      const data = await checkBackendHealth();
      setResult(data);
    } catch (err) {
      setError(
        err?.response
          ? `Backend returned HTTP ${err.response.status}.`
          : 'Could not reach Spring Boot at GET /api/health. Ensure the backend is running on port 8080.'
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div id="top">
      <Navbar />

      <main>
        <section className="hero">
          <div className="container">
            <p className="hero-kicker">
              Final-Year B.Tech Project · Initial Architecture Scaffold
            </p>
            <h1 className="hero-title">
              Prepare resumes and practice technical interviews with structured feedback.
            </h1>
            <p className="hero-lead">
              VoiceView AI pairs a React and Vite frontend with a dedicated Spring Boot 3 REST
              backend backed by MySQL. AI services remain strictly server-side so credentials are
              never exposed in browser code.
            </p>
            <div className="hero-actions">
              <a href="#api-check" className="btn-primary">
                Test Health Endpoint
              </a>
              <a href="#architecture" className="btn-secondary">
                View Stack Details
              </a>
            </div>
          </div>
        </section>

        <section id="capabilities" className="section">
          <div className="container">
            <div className="section-header">
              <h2 className="section-title">Planned Platform Capabilities</h2>
              <p className="section-subtitle">
                Initial foundation is ready. Authentication, resume parsing, Gemini, and Whisper
                modules will be added incrementally inside the Spring Boot layers.
              </p>
            </div>

            <div className="capabilities-grid">
              {CAPABILITIES.map((item) => (
                <article
                  key={item.title}
                  className={`capability-card ${item.wide ? 'wide' : ''}`}
                >
                  <h3 className="capability-title">{item.title}</h3>
                  <p className="capability-copy">{item.description}</p>
                </article>
              ))}
            </div>
          </div>
        </section>

        <section id="architecture" className="section">
          <div className="container">
            <div className="section-header">
              <h2 className="section-title">Technology Stack</h2>
              <p className="section-subtitle">
                Frontend communicates exclusively with Spring Boot over JSON REST APIs.
              </p>
            </div>

            <div className="capabilities-grid">
              <article className="capability-card">
                <h3 className="capability-title">Frontend</h3>
                <p className="capability-copy">
                  React · Vite · JavaScript · CSS · Axios · React Router
                </p>
              </article>
              <article className="capability-card">
                <h3 className="capability-title">Backend</h3>
                <p className="capability-copy">
                  Java 17 · Spring Boot 3 · Maven · Spring Data JPA · Spring Security · JWT · MySQL
                </p>
              </article>
              <article className="capability-card">
                <h3 className="capability-title">Planned AI Layer</h3>
                <p className="capability-copy">
                  Google Gemini API · OpenAI Whisper API (server-side only)
                </p>
              </article>
            </div>
          </div>
        </section>

        <section id="api-check" className="section">
          <div className="container">
            <div className="section-header">
              <h2 className="section-title">Backend Health Verification</h2>
              <p className="section-subtitle">
                Calls GET /api/health via the shared Axios client to confirm frontend-to-backend
                connectivity.
              </p>
            </div>

            <div className="panel">
              <div className="panel-row">
                <div>
                  <strong>GET /api/health</strong>
                  <div style={{ fontSize: '0.9rem', color: 'var(--text-muted)' }}>
                    Spring Boot HealthController → HealthServiceImpl
                  </div>
                </div>
                <button
                  type="button"
                  className="btn-primary"
                  onClick={handleHealthCheck}
                  disabled={loading}
                >
                  {loading ? 'Checking...' : 'Run Health Check'}
                </button>
              </div>

              {result && (
                <>
                  <p className="status-note ok">Connected to Spring Boot backend.</p>
                  <pre className="code-block">{JSON.stringify(result, null, 2)}</pre>
                </>
              )}

              {error && <p className="status-note err">{error}</p>}
            </div>
          </div>
        </section>
      </main>

      <Footer />
    </div>
  );
}
