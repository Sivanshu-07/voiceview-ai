import api from './api';

export async function getInterviewOptions() {
  const response = await api.get('/interviews/options');
  return response.data;
}

export async function startInterview(payload) {
  const response = await api.post('/interviews', payload, {
    timeout: 90000,
  });
  return response.data;
}

export async function getMyInterviews() {
  const response = await api.get('/interviews');
  return response.data;
}

export async function getInterviewById(interviewId) {
  const response = await api.get(`/interviews/${interviewId}`);
  return response.data;
}

export async function submitAudioAnswer(interviewId, questionId, audioBlob, durationSeconds) {
  const extension = audioBlob.type?.includes('mp4')
    ? 'mp4'
    : audioBlob.type?.includes('ogg')
      ? 'ogg'
      : 'webm';
  const formData = new FormData();
  formData.append('audio', audioBlob, `answer.${extension}`);
  if (typeof durationSeconds === 'number' && Number.isFinite(durationSeconds)) {
    formData.append('durationSeconds', String(durationSeconds));
  }

  const response = await api.post(
    `/interviews/${interviewId}/questions/${questionId}/answer`,
    formData,
    {
      headers: {
        'Content-Type': undefined,
      },
      timeout: 90000,
    }
  );
  return response.data;
}

export async function completeInterview(interviewId) {
  const response = await api.post(`/interviews/${interviewId}/complete`, null, {
    timeout: 90000,
  });
  return response.data;
}

export async function getInterviewReport(interviewId) {
  const response = await api.get(`/interviews/${interviewId}/report`);
  return response.data;
}
