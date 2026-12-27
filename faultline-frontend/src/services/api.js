const API_BASE_URL = '/api';

export async function getDatabaseHealth() {
  const response = await fetch(
    `${API_BASE_URL}/monitoring/health`
  );

  if (!response.ok) {
    throw new Error(`API request failed: ${response.status}`);
  }

  return response.json();
}