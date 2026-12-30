export const JOB_ROLE_OPTIONS = [
  { value: 'JAVA_DEVELOPER', label: 'Java Developer' },
  { value: 'BACKEND_DEVELOPER', label: 'Backend Developer' },
  { value: 'SOFTWARE_ENGINEER', label: 'Software Engineer' },
  { value: 'FULL_STACK_DEVELOPER', label: 'Full Stack Developer' },
  { value: 'PYTHON_DEVELOPER', label: 'Python Developer' },
  { value: 'DATA_ANALYST', label: 'Data Analyst' },
];

export const EXPERIENCE_LEVEL_OPTIONS = [
  { value: 'FRESHER', label: 'Fresher' },
  { value: 'BEGINNER', label: 'Beginner' },
  { value: 'INTERMEDIATE', label: 'Intermediate' },
];

export function formatEnumLabel(value, options) {
  const match = options.find((item) => item.value === value);
  return match ? match.label : 'Not set';
}
