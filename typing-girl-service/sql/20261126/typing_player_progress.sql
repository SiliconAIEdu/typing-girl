CREATE TABLE IF NOT EXISTS typing_player_progress
(
    player_id
    BIGINT
    NOT
    NULL
    PRIMARY
    KEY,
    snapshot
    JSON
    NOT
    NULL,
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
) NOT NULL, updated_at DATETIME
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
CREATE TABLE IF NOT EXISTS typing_practice_run
(
    player_id
    BIGINT
    NOT
    NULL,
    run_id
    CHAR
(
    36
) CHARACTER SET ascii NOT NULL,
    record_json JSON NOT NULL, award_json JSON NOT NULL,
    created_by BIGINT NOT NULL, updated_by BIGINT NOT NULL,
    created_at DATETIME
(
    3
) NOT NULL, updated_at DATETIME
(
    3
) NOT NULL,
    PRIMARY KEY
(
    player_id,
    run_id
),
    FOREIGN KEY
(
    player_id
) REFERENCES typing_player_progress
(
    player_id
)
    ) ENGINE=InnoDB;
