package com.tcs.snake.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tcs.snake.entity.User;

public interface UserMapper extends BaseMapper<User> {
    User selectByUsername(String username);
}