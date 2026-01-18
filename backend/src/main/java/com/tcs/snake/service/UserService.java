package com.tcs.snake.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tcs.snake.entity.User;

public interface UserService extends IService<User> {
    User register(User user);
    User login(String username, String password);
    boolean checkUsernameExist(String username);
}