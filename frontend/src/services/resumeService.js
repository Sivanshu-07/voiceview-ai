import api from './api';

export async function uploadResume(file, onProgress) {
  const formData = new FormData();
  formData.append('file', file);

  const response = await api.post('/resumes', formData, {
    headers: {
      'Content-Type': undefined,
    },
    onUploadProgress: (progressEvent) => {
      if (typeof onProgress === 'function' && progressEvent.total) {
        const percent = Math.round((progressEvent.loaded * 100) / progressEvent.total);
        onProgress(percent);
      }
    },
  });
  return response.data;
}

export async function getMyResumes() {
  const response = await api.get('/resumes');
  return response.data;
}

export async function getResumeById(resumeId) {
  const response = await api.get(`/resumes/${resumeId}`);
  return response.data;
}

export async function deleteResume(resumeId) {
  await api.delete(`/resumes/${resumeId}`);
}

export async function analyzeResume(resumeId) {
  const response = await api.post(`/resumes/${resumeId}/analyze`, null, {
    timeout: 90000,
  });
  return response.data;
}

export async function getResumeAnalysis(resumeId) {
  const response = await api.get(`/resumes/${resumeId}/analysis`);
  return response.data;
}

export async function getLatestResumeAnalysis() {
  const response = await api.get('/resumes/analysis/latest');
  return response.data;
}
