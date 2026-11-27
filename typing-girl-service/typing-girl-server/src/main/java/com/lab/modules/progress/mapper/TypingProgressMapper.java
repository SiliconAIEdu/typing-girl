package com.lab.modules.progress.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab.modules.progress.entity.TypingProgressEntity;
import org.apache.ibatis.annotations.*;

public interface TypingProgressMapper extends BaseMapper<TypingProgressEntity> {
    /**
     * 获取玩家的排他锁，首次写入同时创建存档。
     */
    @Insert("INSERT INTO typing_player_progress VALUES(#{id},JSON_OBJECT(),#{id},#{id},NOW(3),NOW(3)) ON DUPLICATE KEY UPDATE player_id=VALUES(player_id)")
    void lockPlayer(long id);

    /**
     * 返回原结算结果，永久保留去重键。
     */
    @Select("SELECT award_json FROM typing_practice_run WHERE player_id=#{id} AND run_id=#{run}")
    String findAward(@Param("id") long id, @Param("run") String run);

    /**
     * 在奖励事务中写入完整的历史成绩。
     */
    @Insert("INSERT INTO typing_practice_run VALUES(#{id},#{run},#{record},#{award},#{id},#{id},NOW(3),NOW(3))")
    void insertRun(@Param("id") long id, @Param("run") String run, @Param("record") String record, @Param("award") String award);
}
