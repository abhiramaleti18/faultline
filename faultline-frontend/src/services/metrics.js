export async function getMetricHistory(databaseId = 3) {
  const response = await fetch(
    `/api/monitoring/history/${databaseId}`
  );

  if (!response.ok) {
    throw new Error(`History API failed: ${response.status}`);
  }

  return response.json();
}