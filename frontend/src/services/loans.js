const apiBase = (import.meta.env.VITE_API_BASE_URL || 'http://127.0.0.1:8081').replace(/\/$/, '');

async function request(path = '', options) {
  let response;
  try {
    response = await fetch(apiBase + '/api/loans' + path, options);
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new Error('Could not reach the loan service. Check that the backend is running on port 8081.');
  }

  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const error = new Error(data?.message || 'The loan service returned an error (' + response.status + ').');
    error.fieldErrors = data?.fieldErrors;
    throw error;
  }
  if (data === null) throw new Error('The loan service returned an unreadable response.');
  return data;
}

export const loans = {
  submit(application) {
    return request('', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(application),
    });
  },
  list(status, signal) {
    return request(status ? '?status=' + encodeURIComponent(status) : '', { signal });
  },
  stats(signal) {
    return request('/stats', { signal });
  },
  get(id, signal) {
    return request('/' + encodeURIComponent(id), { signal });
  },
};
