import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import AppLayout from '../components/AppLayout';
import {
  deleteResume,
  getMyResumes,
  getResumeById,
  uploadResume,
} from '../services/resumeService';

const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024;

function formatFileSize(bytes) {
  if (!bytes || bytes < 1024) return `${bytes || 0} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export default function ResumeUploadPage() {
  const fileInputRef = useRef(null);

  const [resumes, setResumes] = useState([]);
  const [loadingList, setLoadingList] = useState(true);
  const [selectedFile, setSelectedFile] = useState(null);
  const [dragging, setDragging] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [progress, setProgress] = useState(0);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const [activeResume, setActiveResume] = useState(null);
  const [loadingDetail, setLoadingDetail] = useState(false);
  const [confirmDeleteId, setConfirmDeleteId] = useState(null);

  useEffect(() => {
    let active = true;
    getMyResumes()
      .then((data) => {
        if (active) setResumes(data);
      })
      .catch(() => {
        if (active) setError('Could not load uploaded resumes from the backend.');
      })
      .finally(() => {
        if (active) setLoadingList(false);
      });

    return () => {
      active = false;
    };
  }, []);

  function validateAndPickFile(file) {
    setMessage('');
    setError('');
    if (!file) return;

    if (!file.name.toLowerCase().endsWith('.pdf')) {
      setSelectedFile(null);
      setError('Only PDF (.pdf) resume files are supported.');
      return;
    }

    if (file.size > MAX_FILE_SIZE_BYTES) {
      setSelectedFile(null);
      setError('Resume file size must not exceed 5 MB.');
      return;
    }

    setSelectedFile(file);
  }

  function handleDrop(event) {
    event.preventDefault();
    setDragging(false);
    const file = event.dataTransfer.files?.[0];
    validateAndPickFile(file);
  }

  async function handleUpload(event) {
    event.preventDefault();
    if (!selectedFile) {
      setError('Select a PDF resume before uploading.');
      return;
    }

    setUploading(true);
    setProgress(0);
    setMessage('');
    setError('');

    try {
      const uploaded = await uploadResume(selectedFile, setProgress);
      setResumes((prev) => [uploaded, ...prev]);
      setSelectedFile(null);
      if (fileInputRef.current) fileInputRef.current.value = '';
      setMessage('Resume uploaded and text extracted successfully.');
    } catch (err) {
      setError(
        err?.response?.data?.message ||
          'Upload failed. Verify the PDF contains selectable text and try again.'
      );
    } finally {
      setUploading(false);
      setProgress(0);
    }
  }

  async function handleViewExtractedText(resumeId) {
    setError('');
    setLoadingDetail(true);
    try {
      const detail = await getResumeById(resumeId);
      setActiveResume(detail);
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to load resume details.');
    } finally {
      setLoadingDetail(false);
    }
  }

  async function handleDelete(resumeId) {
    setError('');
    try {
      await deleteResume(resumeId);
      setResumes((prev) => prev.filter((item) => item.id !== resumeId));
      if (activeResume?.id === resumeId) {
        setActiveResume(null);
      }
      setConfirmDeleteId(null);
      setMessage('Resume deleted.');
    } catch (err) {
      setError(err?.response?.data?.message || 'Unable to delete resume.');
    }
  }

  return (
    <AppLayout>
      <div className="workspace-page">
        <div className="section-header">
          <h1 className="section-title">Resume Upload</h1>
          <p className="section-subtitle">
            Upload a text-based PDF resume (max 5 MB). Spring Boot validates the file and extracts
            text with Apache PDFBox for upcoming Gemini analysis.
          </p>
        </div>

        <form onSubmit={handleUpload} className="panel upload-panel">
          <div
            className={`dropzone ${dragging ? 'dragging' : ''}`}
            onDragOver={(event) => {
              event.preventDefault();
              setDragging(true);
            }}
            onDragLeave={() => setDragging(false)}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
            role="button"
            tabIndex={0}
            onKeyDown={(event) => {
              if (event.key === 'Enter' || event.key === ' ') {
                event.preventDefault();
                fileInputRef.current?.click();
              }
            }}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept=".pdf,application/pdf"
              hidden
              onChange={(event) => validateAndPickFile(event.target.files?.[0])}
            />
            <strong>
              {selectedFile ? selectedFile.name : 'Choose a PDF file or drag it here'}
            </strong>
            <span className="dropzone-hint">
              {selectedFile
                ? `${formatFileSize(selectedFile.size)} · Ready to upload`
                : 'PDF only · Maximum 5 MB · Text-based document'}
            </span>
          </div>

          {uploading && (
            <div className="progress-track" aria-label={`Uploading ${progress}%`}>
              <div className="progress-fill" style={{ width: `${progress}%` }} />
            </div>
          )}

          {message && <p className="form-message success">{message}</p>}
          {error && (
            <p className="form-message error" role="alert">
              {error}
            </p>
          )}

          <div className="upload-actions">
            <button type="submit" className="btn-primary" disabled={!selectedFile || uploading}>
              {uploading ? `Uploading ${progress}%...` : 'Upload & Extract Text'}
            </button>
          </div>
        </form>

        <div className="resume-section">
          <h2 className="capability-title">Uploaded Resumes</h2>

          {loadingList ? (
            <p className="capability-copy">Loading resumes...</p>
          ) : resumes.length === 0 ? (
            <p className="capability-copy">No resumes uploaded yet.</p>
          ) : (
            <div className="resume-list">
              {resumes.map((resume) => (
                <article key={resume.id} className="panel resume-item">
                  <div className="panel-row">
                    <div>
                      <strong>{resume.originalFilename}</strong>
                      <div className="meta-line">
                        {formatFileSize(resume.fileSizeBytes)} · {resume.characterCount} chars ·{' '}
                        {resume.analyzed ? 'Analyzed' : 'Pending analysis'}
                      </div>
                    </div>

                    <div className="button-group">
                      <Link
                        to={`/resumes/${resume.id}/analysis`}
                        className="btn-primary"
                      >
                        {resume.analyzed ? 'View Analysis' : 'Analyze with AI'}
                      </Link>
                      <button
                        type="button"
                        className="btn-secondary"
                        onClick={() => handleViewExtractedText(resume.id)}
                      >
                        View Text
                      </button>

                      {confirmDeleteId === resume.id ? (
                        <>
                          <button
                            type="button"
                            className="btn-danger"
                            onClick={() => handleDelete(resume.id)}
                          >
                            Confirm Delete
                          </button>
                          <button
                            type="button"
                            className="btn-secondary"
                            onClick={() => setConfirmDeleteId(null)}
                          >
                            Cancel
                          </button>
                        </>
                      ) : (
                        <button
                          type="button"
                          className="btn-secondary"
                          onClick={() => setConfirmDeleteId(resume.id)}
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  </div>
                </article>
              ))}
            </div>
          )}
        </div>

        {(loadingDetail || activeResume) && (
          <section className="panel text-preview-panel">
            <div className="panel-row">
              <strong>
                {loadingDetail
                  ? 'Loading extracted text...'
                  : `Extracted Text — ${activeResume.originalFilename}`}
              </strong>
              {!loadingDetail && (
                <button
                  type="button"
                  className="btn-secondary"
                  onClick={() => setActiveResume(null)}
                >
                  Close
                </button>
              )}
            </div>
            {!loadingDetail && activeResume && (
              <pre className="extracted-text-box">{activeResume.extractedText}</pre>
            )}
          </section>
        )}
      </div>
    </AppLayout>
  );
}
