package com.tcs.snake.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tcs.snake.entity.GameRecord;

import java.util.List;

public interface GameRecordService extends IService<GameRecord> {
    // 保存游戏记录
    GameRecord saveGameRecord(GameRecord gameRecord);
    
    // 获取用户的游戏记录
    List<GameRecord> getUserGameRecords(Long userId, Integer limit);
    
    // 获取全球排行榜
    List<GameRecord> getGlobalRank(Integer limit);
    
    // 获取用户的最高分
    GameRecord getUserHighestScore(Long userId);
    
    // 获取每日排行榜
    List<GameRecord> getDailyRank(String date, Integer limit);
    
    // 获取每周排行榜
    List<GameRecord> getWeeklyRank(String startDate, String endDate, Integer limit);
}