package com.tcs.snake.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcs.snake.entity.GameRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GameRecordMapper extends BaseMapper<GameRecord> {
    // 获取用户的游戏记录
    List<GameRecord> selectByUserId(@Param("userId") Long userId, @Param("limit") Integer limit);
    
    // 获取全球排行榜
    List<GameRecord> selectGlobalRank(@Param("limit") Integer limit);
    
    // 获取用户的最高分
    GameRecord selectUserHighestScore(@Param("userId") Long userId);
    
    // 获取每日排行榜
    List<GameRecord> selectDailyRank(@Param("date") String date, @Param("limit") Integer limit);
    
    // 获取每周排行榜
    List<GameRecord> selectWeeklyRank(@Param("startDate") String startDate, @Param("endDate") String endDate, @Param("limit") Integer limit);
}