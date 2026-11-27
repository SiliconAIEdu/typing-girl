export function settingsPayload(settings, onboarded) {
  return { showFingerHints: settings.hints !== false, skipKeyboardPrerequisite: settings.confident === true,
    keySoundEnabled: settings.sfx !== false, onboardingCompleted: onboarded === true };
}

// An empty browser must leave the cloud slot available for a legacy device.
export async function loadSettings(stored, legacy, request) {
  if (stored || !legacy) return stored;
  return request('/initialize', legacy);
}
