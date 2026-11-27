import assert from 'node:assert/strict';
import test from 'node:test';
import { recoverDraft } from '../src/practice-draft.js';

test('recover an offline edit or a write whose acknowledgement was lost', () => {
  const cached = { baseVersion: 'v1', sending: 'v2', draft: { offset: 5 } };
  for (const draftVersion of ['v1', 'v2']) {
    assert.deepEqual(recoverDraft({ draftVersion }, cached), { dirty: true, draft: cached.draft });
  }
});
test('prefer newer remote edits and do not revive settled drafts', () => {
  const cached = { baseVersion: 'old', draft: { offset: 1 } };
  for (const draft of [null, { offset: 8 }]) {
    assert.deepEqual(recoverDraft({ draftVersion: 'new', draft }, cached), { dirty: false, draft });
  }
});
test('migrate an unfinished legacy browser draft only into a fresh cloud slot', () => {
  const legacy = { runId: 'legacy', offset: 4 };
  assert.deepEqual(recoverDraft({}, legacy), { dirty: true, draft: legacy });
  assert.equal(recoverDraft({ draftVersion: 'settled' }, legacy).dirty, false);
  assert.equal(recoverDraft({}, { ...legacy, finished: true }).dirty, false);
});
