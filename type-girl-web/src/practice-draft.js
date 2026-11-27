// A local checkpoint also carries the server revision it was based on.
export function recoverDraft(snapshot, cached) {
  const version = snapshot.draftVersion ?? null;
  if (!cached || typeof cached !== 'object' || Array.isArray(cached)) return { draft: snapshot.draft, dirty: false };
  if (!('baseVersion' in cached)) {
    return version === null && !cached.finished
      ? { draft: cached, dirty: true }
      : { draft: snapshot.draft, dirty: false };
  }
  if (cached.baseVersion === version || (cached.sending && cached.sending === version)) {
    return { draft: cached.draft, dirty: true };
  }
  return { draft: snapshot.draft, dirty: false };
}
