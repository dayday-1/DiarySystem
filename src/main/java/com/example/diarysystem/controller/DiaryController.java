package com.example.diarysystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diarysystem.entity.Diary;
import com.example.diarysystem.service.DiaryService;
import com.example.diarysystem.utils.Result;
import com.example.diarysystem.utils.UserContext;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 日记控制器。日记增删改查、分页搜索与心情筛选
 * 通过 ThreadLocal 获取当前登录用户并做越权校验
 * Redis 做单篇日记缓存和新增接口限流
 */

@RestController //控制器
@RequestMapping("/diary") //定义基础路径
public class DiaryController {

    @Autowired
    private DiaryService diaryService;

    @Autowired
    private StringRedisTemplate redisTemplate; // 👈 注入 Redis 工具类

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    // 1. 增：新增日记
    @PostMapping("/add") //POST请求
    public Result<?> addDiary(@Valid @RequestBody Diary diary) { //解析前端JSON到实体类对象
        Long currentUserId = UserContext.getUserId(); //获取用户ID
        if (currentUserId == null) {
            return Result.error("未登录，请先登录");
        }

        // ================= 🚨 Redis 限流核心逻辑 =================
        // 1. 拼装 Redis 的 Key，按用户隔离（比如：limit:add_diary:2）
        String limitKey = "limit:add_diary:" + currentUserId;

        // 2. 使用 INCR 命令，每次请求进来就自增 1。如果 Key 不存在，会自动创建并初始化为 1。
        Long count = redisTemplate.opsForValue().increment(limitKey);

        // 3. 如果是当天的第一次请求（即 count == 1），给这个 Key 设置 60 秒的过期时间
        if (count != null && count == 1) {
            redisTemplate.expire(limitKey, 60, TimeUnit.SECONDS);
        }

        // 4. 如果自增后的次数大于 5，说明 1 分钟内点了超过 5 次，直接拦截！
        if (count != null && count > 5) {
            return Result.error("手速太快啦！1分钟内只能写5篇日记哦~");
        }

        diary.setId(null);

        diary.setUserId(currentUserId); // 自动绑定作者ID
        boolean success = diaryService.save(diary); //数据持久化到数据库
        return success ? Result.success("新增成功") : Result.error("新增失败"); //三元运算符
    }

    // 2. 删：逻辑删除日记
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteDiary(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();

        // 1. 越权校验
        Diary existDiary = diaryService.getById(id);
        if (existDiary == null || !existDiary.getUserId().equals(currentUserId)) {
            return Result.error("日记不存在或无权删除");
        }

        // 2. 删除数据库记录（逻辑删除）
        boolean success = diaryService.removeById(id);

        // 3. 🚨 关键：如果删除成功，把 Redis 里的缓存也删掉！
        if (success) {
            redisTemplate.delete("diary:" + id);
        }

        // 4. 最后再返回结果
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    // 3. 改：修改日记
    @PutMapping("/update")
    public Result<?> updateDiary(@Valid @RequestBody Diary diary) {
        Long currentUserId = UserContext.getUserId();

        // 越权校验
        Diary existDiary = diaryService.getById(diary.getId());
        if (existDiary == null || !existDiary.getUserId().equals(currentUserId)) {
            return Result.error("日记不存在或无权修改");
        }

        diary.setUserId(currentUserId); // 防止篡改作者
        // 1. 数据库更新成功
        boolean success = diaryService.updateById(diary);

        // 2. 删缓存
        if (success) {
            redisTemplate.delete("diary:" + diary.getId());
        }

        // 3. 返回结果
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    // 4.1 查：根据ID查单条
    // 在类的最上面，注入 ObjectMapper
    @GetMapping("/{id}")
    public Result<Diary> getDiary(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId();
        String redisKey = "diary:" + id;

        // 1. 先去 Redis 里找
        String cachedJson = redisTemplate.opsForValue().get(redisKey);
        if (cachedJson != null) {
            System.out.println("====== 走缓存了！ ======");
            try {
                // 把 JSON 转回对象 (使用 Jackson)
                Diary diary = objectMapper.readValue(cachedJson, Diary.class);

                // 顺便校验一下是不是自己的
                if (diary.getUserId().equals(currentUserId)) {
                    return Result.success(diary);
                }
                return Result.error("无权查看");
            } catch (Exception e) {
                // 如果反序列化失败，为了防止阻塞，直接删掉这个坏缓存
                redisTemplate.delete(redisKey);
            }
        }

        // 2. 缓存里没有，去数据库查
        Diary diary = diaryService.getById(id);
        if (diary == null || !diary.getUserId().equals(currentUserId)) {
            return Result.error("日记不存在或无权查看");
        }

        // 3. 把查出来的结果存进 Redis
        System.out.println("====== 查数据库，并存入缓存 ======");
        try {
            String jsonStr = objectMapper.writeValueAsString(diary);
            redisTemplate.opsForValue().set(redisKey, jsonStr, 10, java.util.concurrent.TimeUnit.MINUTES);
        } catch (Exception e) {
            System.out.println("存入缓存失败");
        }

        return Result.success(diary);
    }

    // 4.2 查：分页查询当前用户的日记列表
    @GetMapping("/list")
    public Result<Page<Diary>> listDiaries(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String mood
    ) {
        Long currentUserId = UserContext.getUserId();

        Page<Diary> page = new Page<>(pageNum, pageSize); //封装页码和每页大小。
        LambdaQueryWrapper<Diary> wrapper = new LambdaQueryWrapper<>();

        // 核心条件：只能查自己的
        wrapper.eq(Diary::getUserId, currentUserId);

        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Diary::getCategoryId, categoryId);
        }

        // 心情分类筛选
        if (mood != null && !mood.trim().isEmpty()) {
            wrapper.eq(Diary::getMood, mood);
        }

        // 关键词搜索（标题或内容）
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Diary::getTitle, keyword)
                    .or()
                    .like(Diary::getContent, keyword));
        }

        // 按时间倒序
        wrapper.orderByDesc(Diary::getCreateTime);

        Page<Diary> resultPage = diaryService.page(page, wrapper);
        return Result.success(resultPage);
    }

    @GetMapping("/statistics/mood")
    public Result<List<Map<String, Object>>> getMoodStatistics() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) return Result.error("未登录");
        return Result.success(diaryService.getMoodStatistics(currentUserId));
    }
}