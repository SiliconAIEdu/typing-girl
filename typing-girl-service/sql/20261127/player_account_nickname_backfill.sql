UPDATE player_account
SET nickname = username
WHERE nickname IS NULL OR nickname REGEXP '^[[:space:]]*$';
