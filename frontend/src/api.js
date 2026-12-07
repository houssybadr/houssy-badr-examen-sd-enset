export async function request(path, { method = 'GET', body, allowMissing = false } = {}) {
  const response = await fetch(path, {
    method,
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    }),
  });

  if (response.status === 404 && allowMissing) return null;
  if (response.status === 204) return null;

  const result = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(result?.detail || `La requête a échoué (HTTP ${response.status}).`);
  }
  if (result === null) throw new Error('Le serveur a renvoyé une réponse illisible.');
  return result;
}

export async function waitForProjection(path, isReady) {
  for (let attempt = 0; attempt < 8; attempt += 1) {
    const result = await request(path, { allowMissing: true });
    if (result && isReady(result)) return true;
    await new Promise((resolve) => setTimeout(resolve, 300));
  }
  return false;
}
