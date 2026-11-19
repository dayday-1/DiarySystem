package com.example.diarysystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.diarysystem.entity.User;
import com.example.diarysystem.service.UserService;
import com.example.diarysystem.utils.JwtUtils;
import com.example.diarysystem.utils.Result;
import com.example.diarysystem.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController //使类中所有方法的返回值都能自动序列化为 JSON 或 XML 等格式，并直接写入 HTTP 响应体
@RequestMapping("/user") // 映射路径为 /user
public class UserController {

    @Autowired
    private UserService userService;

    // 测试接口：查询数据库里所有用户
    @GetMapping("/list") //处理 HTTP 的 GET 请求。
    public List<User> listUsers() {
        return userService.list();
    }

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
    public Map<String, Object> login(@RequestBody User loginUser) {
        Map<String, Object> result = new HashMap<>();

        // 根据用户名查询用户
        User user = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, loginUser.getUsername()));

        if (user == null) {
            result.put("msg", "用户不存在");
            result.put("code", 400);
            return result;
        }

        // 校验密码
        if (!SecurityUtils.matches(loginUser.getPassword(), user.getPassword())) {
            result.put("msg", "密码错误");
            result.put("code", 400);
            return result;
        }

        // 密码正确，生成 JWT Token
        String token = JwtUtils.generateToken(user.getId(), user.getUsername());

        result.put("code", 200); // 业务状态码，200 表示请求成功
        result.put("msg", "登录成功");
        result.put("token", token); // 把这个 token 返回给前端，以后前端每次请求都要带上它
        return result;
    }
}
