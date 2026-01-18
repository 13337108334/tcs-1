package com.tcs.snake.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tcs.snake.entity.GameRecord;
import com.tcs.snake.mapper.GameRecordMapper;
import com.tcs.snake.service.GameRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class GameRecordServiceImpl extends ServiceImpl<GameRecordMapper, GameRecord> implements GameRecordService {
    @Autowired
    private GameRecordMapper gameRecordMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // Redis缓存键
    private static final String GLOBAL_RANK_KEY = "snake:rank:global";
    private static final String DAILY_RANK_KEY_PREFIX = "snake:rank:daily:";
    private static final String WEEKLY_RANK_KEY_PREFIX = "snake:rank:weekly:";
    private static final long RANK_CACHE_EXPIRE = 30; // 缓存过期时间（分钟）

    @Override
    public GameRecord saveGameRecord(GameRecord gameRecord) {
        // 设置创建时间
        gameRecord.setCreatedAt(LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        // 保存到数据库
        save(gameRecord);
        
        // 清除相关缓存
        clearRankCache();
        
        return gameRecord;
    }

    @Override
    public List<GameRecord> getUserGameRecords(Long userId, Integer limit) {
        return gameRecordMapper.selectByUserId(userId, limit);
    }

    @Override
    public List<GameRecord> getGlobalRank(Integer limit) {
        // 尝试从Redis获取
        List<GameRecord> rankList = (List<GameRecord>) redisTemplate.opsForValue().get(GLOBAL_RANK_KEY);
        
        // 如果缓存不存在，从数据库获取并缓存
        if (rankList == null) {
            rankList = gameRecordMapper.selectGlobalRank(limit);
            redisTemplate.opsForValue().set(GLOBAL_RANK_KEY, rankList, RANK_CACHE_EXPIRE, TimeUnit.MINUTES);
        }
        
        return rankList;
    }

    @Override
    public GameRecord getUserHighestScore(Long userId) {
        return gameRecordMapper.selectUserHighestScore(userId);
    }

    @Override
    public List<GameRecord> getDailyRank(String date, Integer limit) {
        String cacheKey = DAILY_RANK_KEY_PREFIX + date;
        
        // 尝试从Redis获取
        List<GameRecord> rankList = (List<GameRecord>) redisTemplate.opsForValue().get(cacheKey);
        
        // 如果缓存不存在，从数据库获取并缓存
        if (rankList == null) {
            rankList = gameRecordMapper.selectDailyRank(date, limit);
            redisTemplate.opsForValue().set(cacheKey, rankList, RANK_CACHE_EXPIRE, TimeUnit.MINUTES);
        }
        
        return rankList;
    }

    @Override
    public List<GameRecord> getWeeklyRank(String startDate, String endDate, Integer limit) {
        String cacheKey = WEEKLY_RANK_KEY_PREFIX + startDate + ":" + endDate;
        
        // 尝试从Redis获取
        List<GameRecord> rankList = (List<GameRecord>) redisTemplate.opsForValue().get(cacheKey);
        
        // 如果缓存不存在，从数据库获取并缓存
        if (rankList == null) {
            rankList = gameRecordMapper.selectWeeklyRank(startDate, endDate, limit);
            redisTemplate.opsForValue().set(cacheKey, rankList, RANK_CACHE_EXPIRE, TimeUnit.MINUTES);
        }
        
        return rankList;
    }
    
    // 清除排行榜缓存
    private void clearRankCache() {
        // 清除全球排行榜缓存
        redisTemplate.delete(GLOBAL_RANK_KEY);
        
        // 清除今日排行榜缓存
        String today = LocalDateTime.now().toLocalDate().toString();
        redisTemplate.delete(DAILY_RANK_KEY_PREFIX + today);
        
        // 清除本周排行榜缓存
        String currentWeekStart = LocalDateTime.now().minusDays(LocalDateTime.now().getDayOfWeek().getValue() - 1).toLocalDate().toString();
        String currentWeekEnd = LocalDateTime.now().plusDays(7 - LocalDateTime.now().getDayOfWeek().getValue()).toLocalDate().toString();
        redisTemplate.delete(WEEKLY_RANK_KEY_PREFIX + currentWeekStart + ":" + currentWeekEnd);
    }
}