export function settingsPayload(settings, onboarded) {
  const payload = {
    showFingerHints: settings.hints !== false,
    skipKeyboardPrerequisite: settings.confident === true,
    keySoundEnabled: settings.sfx !== false,
    onboardingCompleted: onboarded === true,
  };
  if (typeof settings.sound === 'boolean') payload.readAloudEnabled = settings.sound;
  return payload;
}

// An empty browser must leave the cloud slot available for a legacy device.
export async function loadSettings(stored, legacy, request) {
  if (!legacy || (stored && (stored.readAloudEnabled != null || legacy.readAloudEnabled == null))) return stored;
  return request('/initialize', legacy);
}

export function devicePreferences({ voice, heartVoiceVersion }) {
  return { voice, heartVoiceVersion };
}

export function restoreBackup({ settings, onboarded }) {
  if (!settings || typeof settings.sound !== 'boolean' || typeof settings.hints !== 'boolean') {
    throw Error('设置记录有误。');
  }
  const { sound, hints, confident, sfx } = settings;
  return { settings: { sound, hints, confident, sfx, ...devicePreferences(settings) }, onboarded: onboarded === true };
}
