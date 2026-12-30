import api from './api';

export async function generateSkillGapReport(payload) {
  const response = await api.post('/skill-gaps', payload, {
    timeout: 90000,
  });
  return response.data;
}

export async function getMySkillGapReports() {
  const response = await api.get('/skill-gaps');
  return response.data;
}

export async function getSkillGapReportById(reportId) {
  const response = await api.get(`/skill-gaps/${reportId}`);
  return response.data;
}
