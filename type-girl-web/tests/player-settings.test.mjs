import { test } from 'node:test';
import assert from 'node:assert/strict';
import { loadSettings, settingsPayload } from '../src/player-settings.js';

test('missing device settings use the same defaults as the database', () => {
  assert.deepEqual(settingsPayload({}, false), {
    showFingerHints: true, skipKeyboardPrerequisite: false, keySoundEnabled: true, onboardingCompleted: false,
  });
});
test('migration preserves explicit false and respects another device winning initialization', async () => {
  const old = settingsPayload({ hints: false, confident: true, sfx: false }, true);
  const remote = settingsPayload({}, true);
  assert.equal(await loadSettings(null, old, (path, body) => {
    assert.equal(path, '/initialize');
    assert.deepEqual(body, { showFingerHints: false, skipKeyboardPrerequisite: true, keySoundEnabled: false, onboardingCompleted: true });
    return remote;
  }), remote);
  assert.equal(await loadSettings(remote, old, assert.fail), remote);
  assert.equal(await loadSettings(null, undefined, assert.fail), null);
});
