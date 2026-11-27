CREATE TABLE IF NOT EXISTS typing_player_settings
(
    player_id
    BIGINT
    NOT
    NULL
    PRIMARY
    KEY,
    show_finger_hints
    BOOLEAN
    NOT
    NULL
    DEFAULT
    TRUE,
    skip_keyboard_prerequisite
    BOOLEAN
    NOT
    NULL
    DEFAULT
    FALSE,
    key_sound_enabled
    BOOLEAN
    NOT
    NULL
    DEFAULT
    TRUE,
    onboarding_completed
    BOOLEAN
    NOT
    NULL
    DEFAULT
    FALSE,
    created_by
    BIGINT
    NOT
    NULL,
    updated_by
    BIGINT
    NOT
    NULL,
    created_at
    DATETIME
(
    3
) NOT NULL,
    updated_at DATETIME
(
    3
) NOT NULL,
    FOREIGN KEY
(
    player_id
) REFERENCES player_account
(
    id
)
    ) ENGINE=InnoDB;

GRANT
SELECT,
INSERT
,
UPDATE
ON kick_key.typing_player_settings TO 'typing-girl'@'%';
