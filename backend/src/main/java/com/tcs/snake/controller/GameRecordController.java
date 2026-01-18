package com.tcs.snake.controller;

import com.tcs.snake.entity.GameRecord;
import com.tcs.snake.service.GameRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/game")
public class GameRecordController {
    @Autowired
    private GameRecordService gameRecordService;

    // 保存游戏记录
    @PostMapping("/save")
    public ResponseEntity<?> saveGameRecord(@RequestBody GameRecord gameRecord, Authentication authentication) {
        try {
            // 设置用户名（从认证信息中获取或使用匿名用户）
            if (authentication != null) {
                String username = authentication.getName();
                gameRecord.setUsername(username);
            } else {
                // 未登录用户使用默认用户名
                gameRecord.setUsername("anonymous");
            }
            
            // 保存游戏记录
            GameRecord savedRecord = gameRecordService.saveGameRecord(gameRecord);
            return ResponseEntity.ok(savedRecord);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 获取用户的游戏记录
    @GetMapping("/history")
    public ResponseEntity<?> getUserGameHistory(@RequestParam Long userId, @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<GameRecord> records = gameRecordService.getUserGameRecords(userId, limit);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 获取用户的最高分
    @GetMapping("/highest")
    public ResponseEntity<?> getUserHighestScore(@RequestParam Long userId) {
        try {
            GameRecord highestScore = gameRecordService.getUserHighestScore(userId);
            return ResponseEntity.ok(highestScore);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 获取排行榜
    @GetMapping("/rank")
    public ResponseEntity<?> getRank(@RequestParam String type, @RequestParam(defaultValue = "10") Integer limit) {
        try {
            List<GameRecord> rankList;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            switch (type) {
                case "global":
                    rankList = gameRecordService.getGlobalRank(limit);
                    break;
                case "daily":
                    String today = LocalDate.now().format(formatter);
                    rankList = gameRecordService.getDailyRank(today, limit);
                    break;
                case "weekly":
                    LocalDate now = LocalDate.now();
                    LocalDate startDate = now.minusDays(now.getDayOfWeek().getValue() - 1);
                    LocalDate endDate = now.plusDays(7 - now.getDayOfWeek().getValue());
                    rankList = gameRecordService.getWeeklyRank(startDate.format(formatter), endDate.format(formatter), limit);
                    break;
                default:
                    return ResponseEntity.badRequest().body("无效的排行榜类型");
            }
            
            return ResponseEntity.ok(rankList);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}