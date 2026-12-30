import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import {
  completeInterview,
  getInterviewById,
  submitAudioAnswer,
} from '../services/interviewService';

function formatTimer(seconds) {
  const mins = Math.floor(seconds / 60);
  const secs = seconds % 60;
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
}

function getSupportedAudioMimeType() {
  if (typeof MediaRecorder === 'undefined') return '';
  const candidates = ['audio/webm;codecs=opus', 'audio/webm', 'audio/mp4', 'audio/ogg'];
  return candidates.find((type) => MediaRecorder.isTypeSupported(type)) || '';
}

export default function InterviewSessionPage() {
  const { interviewId } = useParams();
  const navigate = useNavigate();

  const videoRef = useRef(null);
  const cameraStreamRef = useRef(null);
  const micStreamRef = useRef(null);
  const mediaRecorderRef = useRef(null);
  const chunksRef = useRef([]);
  const timerRef = useRef(null);
  const previewUrlRef = useRef('');

  const [interview, setInterview] = useState(null);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  // Webcam state
  const [cameraEnabled, setCameraEnabled] = useState(false);
  const [cameraError, setCameraError] = useState('');

  // Microphone recording state
  const [recording, setRecording] = useState(false);
  const [recordingSeconds, setRecordingSeconds] = useState(0);
  const [recordedBlob, setRecordedBlob] = useState(null);
  const [audioPreviewUrl, setAudioPreviewUrl] = useState('');
  const [submittingAnswer, setSubmittingAnswer] = useState(false);
  const [completing, setCompleting] = useState(false);
  const [actionMessage, setActionMessage] = useState('');

  useEffect(() => {
    let active = true;
    setLoading(true);
    getInterviewById(interviewId)
      .then((data) => {
        if (active) setInterview(data);
      })
      .catch((err) => {
        if (active) {
          setError(err?.response?.data?.message || 'Unable to load interview session.');
        }
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [interviewId]);

  useEffect(() => {
    return () => {
      stopCamera();
      stopMicStream();
      clearInterval(timerRef.current);
      if (previewUrlRef.current) {
        URL.revokeObjectURL(previewUrlRef.current);
      }
    };
  }, []);

  useEffect(() => {
    // Reset unsaved recording when moving between questions
    resetRecording();
    setActionMessage('');
    setError('');
  }, [currentIndex]);

  function stopCamera() {
    if (cameraStreamRef.current) {
      cameraStreamRef.current.getTracks().forEach((track) => track.stop());
      cameraStreamRef.current = null;
    }
    if (videoRef.current) {
      videoRef.current.srcObject = null;
    }
    setCameraEnabled(false);
  }

  async function toggleCamera() {
    setCameraError('');
    if (cameraEnabled) {
      stopCamera();
      return;
    }

    if (!navigator.mediaDevices?.getUserMedia) {
      setCameraError('Webcam is not supported in this browser.');
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ video: true, audio: false });
      cameraStreamRef.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
      }
      setCameraEnabled(true);
    } catch {
      setCameraError('Camera permission denied or no camera available.');
    }
  }

  function stopMicStream() {
    if (micStreamRef.current) {
      micStreamRef.current.getTracks().forEach((track) => track.stop());
      micStreamRef.current = null;
    }
  }

  function resetRecording() {
    if (recording && mediaRecorderRef.current?.state === 'recording') {
      mediaRecorderRef.current.stop();
    }
    stopMicStream();
    clearInterval(timerRef.current);
    setRecording(false);
    setRecordingSeconds(0);
    setRecordedBlob(null);
    if (previewUrlRef.current) {
      URL.revokeObjectURL(previewUrlRef.current);
      previewUrlRef.current = '';
    }
    setAudioPreviewUrl('');
  }

  async function handleStartRecording() {
    setError('');
    setActionMessage('');
    resetRecording();

    if (!navigator.mediaDevices?.getUserMedia || typeof MediaRecorder === 'undefined') {
      setError('Audio recording is not supported in this browser.');
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      micStreamRef.current = stream;

      const mimeType = getSupportedAudioMimeType();
      const recorder = mimeType
        ? new MediaRecorder(stream, { mimeType })
        : new MediaRecorder(stream);

      chunksRef.current = [];
      recorder.ondataavailable = (event) => {
        if (event.data && event.data.size > 0) {
          chunksRef.current.push(event.data);
        }
      };
      recorder.onstop = () => {
        const blob = new Blob(chunksRef.current, { type: mimeType || 'audio/webm' });
        setRecordedBlob(blob);
        const url = URL.createObjectURL(blob);
        previewUrlRef.current = url;
        setAudioPreviewUrl(url);
        stopMicStream();
        clearInterval(timerRef.current);
        setRecording(false);
      };

      mediaRecorderRef.current = recorder;
      recorder.start();
      setRecording(true);
      setRecordingSeconds(0);
      timerRef.current = window.setInterval(() => {
        setRecordingSeconds((sec) => sec + 1);
      }, 1000);
    } catch {
      setError('Microphone permission denied or no microphone detected.');
    }
  }

  function handleStopRecording() {
    if (mediaRecorderRef.current && mediaRecorderRef.current.state === 'recording') {
      mediaRecorderRef.current.stop();
    }
  }

  const questions = interview?.questions || [];
  const currentQuestion = questions[currentIndex];
  const answeredCount = questions.filter((q) => q.answered).length;
  const progressPercent =
    questions.length > 0 ? Math.round(((currentIndex + 1) / questions.length) * 100) : 0;

  async function handleSubmitAnswer() {
    if (!recordedBlob || !currentQuestion) return;

    setSubmittingAnswer(true);
    setError('');
    setActionMessage('');

    try {
      const result = await submitAudioAnswer(
        interview.id,
        currentQuestion.id,
        recordedBlob,
        recordingSeconds
      );

      setInterview((prev) => ({
        ...prev,
        questions: prev.questions.map((q) =>
          q.id === currentQuestion.id
            ? {
                ...q,
                answered: true,
                transcribedText: result.transcribedText,
                technicalAccuracyScore: result.technicalAccuracyScore,
                relevanceScore: result.relevanceScore,
                completenessScore: result.completenessScore,
                clarityScore: result.clarityScore,
                topicUnderstandingScore: result.topicUnderstandingScore,
                questionScore: result.questionScore,
                feedback: result.feedback,
              }
            : q
        ),
      }));
      resetRecording();
      setActionMessage('Answer transcribed with Whisper and evaluated with Gemini.');
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          'Answer submission failed. Ensure OPENAI_API_KEY and GEMINI_API_KEY are set on Spring Boot.'
      );
    } finally {
      setSubmittingAnswer(false);
    }
  }

  async function handleFinishInterview() {
    if (answeredCount === 0) {
      setError('Record and submit at least one answer before generating the final report.');
      return;
    }
    setCompleting(true);
    setError('');
    try {
      await completeInterview(interview.id);
      stopCamera();
      navigate(`/interviews/${interview.id}/report`);
    } catch (err) {
      setError(
        err?.response?.data?.message || 'Unable to generate final interview evaluation report.'
      );
    } finally {
      setCompleting(false);
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        {loading ? (
          <p className="capability-copy">Loading interview room...</p>
        ) : !interview ? (
          <p className="form-message error" role="alert">
            {error || 'Interview not found.'}
          </p>
        ) : (
          <>
            <div className="panel-row">
              <div>
                <h1 className="section-title" style={{ marginBottom: 4 }}>
                  {interview.jobRoleLabel} Mock Interview
                </h1>
                <p className="section-subtitle">
                  {interview.experienceLevelLabel} · Question {currentIndex + 1} of{' '}
                  {questions.length} · {answeredCount} answered
                </p>
              </div>
              <div className="button-group">
                {interview.status === 'COMPLETED' && (
                  <Link to={`/interviews/${interview.id}/report`} className="btn-secondary">
                    View Final Report
                  </Link>
                )}
                <Link to="/dashboard" className="btn-secondary">
                  Exit
                </Link>
              </div>
            </div>

            <div className="progress-track" style={{ marginTop: 20 }}>
              <div className="progress-fill" style={{ width: `${progressPercent}%` }} />
            </div>

            <div className="interview-room-grid">
              {/* Left: Question + Microphone + Transcript + Feedback */}
              <div className="interview-main-col">
                {currentQuestion && (
                  <section className="panel">
                    <div className="meta-line">
                      {currentQuestion.topic} · {currentQuestion.difficulty}
                    </div>
                    <h2 className="interview-question-text">{currentQuestion.questionText}</h2>

                    {/* Audio Controls */}
                    <div className="recorder-box">
                      <div className="button-group">
                        {!recording ? (
                          <button
                            type="button"
                            className="btn-primary"
                            onClick={handleStartRecording}
                            disabled={submittingAnswer}
                          >
                            {recordedBlob ? 'Re-record Answer' : 'Start Recording'}
                          </button>
                        ) : (
                          <button
                            type="button"
                            className="btn-danger"
                            onClick={handleStopRecording}
                          >
                            Stop Recording ({formatTimer(recordingSeconds)})
                          </button>
                        )}

                        {recordedBlob && !recording && (
                          <button
                            type="button"
                            className="btn-primary"
                            onClick={handleSubmitAnswer}
                            disabled={submittingAnswer}
                          >
                            {submittingAnswer
                              ? 'Transcribing & Evaluating...'
                              : 'Submit Answer'}
                          </button>
                        )}
                      </div>

                      <p className="meta-line">
                        {recording
                          ? 'Recording in progress...'
                          : recordedBlob
                            ? `Recorded ${formatTimer(recordingSeconds)}. Review audio or click Submit Answer.`
                            : 'Use your microphone to answer clearly in 1 to 2 minutes.'}
                      </p>

                      {audioPreviewUrl && (
                        <audio controls src={audioPreviewUrl} className="audio-player" />
                      )}
                    </div>

                    {actionMessage && <p className="form-message success">{actionMessage}</p>}
                    {error && (
                      <p className="form-message error" role="alert" style={{ marginTop: 12 }}>
                        {error}
                      </p>
                    )}

                    {/* Transcribed Answer & Per-Question Evaluation */}
                    {currentQuestion.answered && (
                      <div className="answer-review-box">
                        <div className="meta-line">Transcribed Answer (OpenAI Whisper)</div>
                        <p className="transcript-text">{currentQuestion.transcribedText}</p>

                        <div className="rubric-grid">
                          <div>
                            <span className="meta-line">Overall</span>
                            <strong>{currentQuestion.questionScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Accuracy</span>
                            <strong>{currentQuestion.technicalAccuracyScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Relevance</span>
                            <strong>{currentQuestion.relevanceScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Completeness</span>
                            <strong>{currentQuestion.completenessScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Clarity</span>
                            <strong>{currentQuestion.clarityScore}/100</strong>
                          </div>
                          <div>
                            <span className="meta-line">Understanding</span>
                            <strong>{currentQuestion.topicUnderstandingScore}/100</strong>
                          </div>
                        </div>

                        {currentQuestion.feedback && (
                          <div style={{ marginTop: 14 }}>
                            <div className="meta-line">AI Feedback (Gemini)</div>
                            <p className="capability-copy" style={{ marginTop: 4 }}>
                              {currentQuestion.feedback}
                            </p>
                          </div>
                        )}
                      </div>
                    )}

                    <div className="hero-actions">
                      <button
                        type="button"
                        className="btn-secondary"
                        disabled={currentIndex === 0 || recording}
                        onClick={() => setCurrentIndex((idx) => Math.max(0, idx - 1))}
                      >
                        Previous
                      </button>

                      {currentIndex < questions.length - 1 ? (
                        <button
                          type="button"
                          className="btn-primary"
                          disabled={recording}
                          onClick={() =>
                            setCurrentIndex((idx) => Math.min(questions.length - 1, idx + 1))
                          }
                        >
                          Next Question
                        </button>
                      ) : (
                        <button
                          type="button"
                          className="btn-primary"
                          disabled={recording || completing || answeredCount === 0}
                          onClick={handleFinishInterview}
                        >
                          {completing ? 'Generating Final Report...' : 'Finish & View Report'}
                        </button>
                      )}
                    </div>
                  </section>
                )}
              </div>

              {/* Right: Live Webcam Preview */}
              <aside className="panel webcam-panel">
                <div className="panel-row">
                  <strong>Live Camera Preview</strong>
                  <button type="button" className="btn-secondary" onClick={toggleCamera}>
                    {cameraEnabled ? 'Disable Camera' : 'Enable Camera'}
                  </button>
                </div>

                <div className="webcam-frame">
                  <video
                    ref={videoRef}
                    autoPlay
                    playsInline
                    muted
                    className={`webcam-video ${cameraEnabled ? 'visible' : ''}`}
                  />
                  {!cameraEnabled && (
                    <span className="webcam-placeholder">Camera is currently off</span>
                  )}
                </div>

                {cameraError && (
                  <p className="form-message error" role="alert">
                    {cameraError}
                  </p>
                )}

                <p className="meta-line">
                  For live interview practice only. Webcam video is never recorded, analyzed for
                  emotions, or uploaded to the server.
                </p>
              </aside>
            </div>
          </>
        )}
      </div>
    </AppLayout>
  );
}
