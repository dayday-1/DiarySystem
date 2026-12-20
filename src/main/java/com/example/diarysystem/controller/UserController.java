package com.example.diarysystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.diarysystem.entity.User;
import com.example.diarysystem.service.UserService;
import com.example.diarysystem.utils.JwtUtils;
import com.example.diarysystem.utils.Result;
import com.example.diarysystem.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器。用户注册：校验用户名是否重复，BCrypt 加密密码后入库
 * 用户登录：校验用户名和密码，生成 JWT Token 返回前端
 */

@RestController //使类中所有方法的返回值都能自动序列化为 JSON 或 XML 等格式，并直接写入 HTTP 响应体
@RequestMapping("/user") // 映射路径为 /user
public class UserController {

    @Autowired
    private UserService userService;

    // 1. 用户注册接口
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) { //Spring MVC 会自动将前端发送的 JSON 格式的请求体，反序列化为一个 User 对象。
        // 1. 检查用户名是否已存在
        long count = userService.count(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));

        if (count > 0) {
            return Result.error("注册失败，用户名已存在！");
        }

        try {
            // 2. 密码加密
            user.setPassword(SecurityUtils.encodePassword(user.getPassword()));
            // 3. 保存到数据库
            userService.save(user);

            // 4. 返回标准成功格式
            return Result.success("注册成功！");
        } catch (Exception e) {
            // 防止数据库异常导致报错
            return Result.error("注册失败，系统异常！");
        }
    }

    // 2. 用户登录接口
    @PostMapping("/login")
    public Result<?> login(@RequestBody User loginUser) {
        // 根据用户名查询用户
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginUser.getUsername()));

        // 校验用户是否存在
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 校验密码
        if (!SecurityUtils.matches(loginUser.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        // 密码正确，生成 JWT Token
        String token = JwtUtils.generateToken(user.getId(), user.getUsername());

        return Result.success(token);
    }
}
