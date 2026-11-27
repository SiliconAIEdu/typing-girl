import { test } from 'node:test';
import assert from 'node:assert/strict';
import { loadSettings, settingsPayload, devicePreferences, restoreBackup } from '../src/player-settings.js';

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

test('only the first device with a saved read-aloud preference migrates it', async () => {
  const legacy = settingsPayload({ sound: false }, true);
  const stored = settingsPayload({ hints: false }, true);
  const migrated = { ...stored, readAloudEnabled: false };
  assert.equal(await loadSettings(stored, legacy, () => migrated), migrated);
  assert.equal(await loadSettings(migrated, settingsPayload({ sound: true }, true), assert.fail), migrated);
});

test('device cache and restore backup discard game assets and unused level from legacy snapshots', () => {
  const old = { diamonds: 90, cards: { cat: {} }, records: [], onboarded: true,
    settings: { companion: 'cat', level: 2, hints: true, sound: false, confident: true, sfx: false, voice: 'heart', heartVoiceVersion: 1 } };
  assert.deepEqual(devicePreferences(old.settings), { voice: 'heart', heartVoiceVersion: 1 });
  const backup = restoreBackup(old);
  assert.deepEqual(backup, { onboarded: true, settings: { hints: true, sound: false, confident: true, sfx: false, voice: 'heart', heartVoiceVersion: 1 } });
  assert.deepEqual(restoreBackup(backup), backup);
});
