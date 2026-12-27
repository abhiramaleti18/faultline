
export async function getTopQueries(limit = 10) {
  const response = await fetch(
    `/api/queries/top?limit=${limit}`
  );

  if (!response.ok) {
    throw new Error(`Query API failed: ${response.status}`);
  }

  return response.json();
}
