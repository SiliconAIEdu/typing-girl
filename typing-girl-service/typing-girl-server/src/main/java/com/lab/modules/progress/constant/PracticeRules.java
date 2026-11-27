package com.lab.modules.progress.constant;

import java.time.ZoneId;

public final class PracticeRules {
    public static final ZoneId GAME_ZONE = ZoneId.of("Asia/Shanghai");
    public static final int RECENT_LIMIT = 300, TARGET_ACCURACY = 90, INDEPENDENT_RATIO = 5;
    public static final int IME_EFFORT = 3, KEYS_PER_DIAMOND = 10, MIN_REWARD = 5, MAX_REWARD = 30;
    public static final int ACCURACY_BONUS = 5, FIRST_BONUS = 10, DAILY_LESSONS = 3, DAILY_BONUS = 15;
    public static final int MAX_DRAFT_LENGTH = 65536, MAX_LESSONS = 512;
    public static final String UUID_PATTERN = "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";

    private PracticeRules() {
    }
}
