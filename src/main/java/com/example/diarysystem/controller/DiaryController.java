package com.example.diarysystem.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.diarysystem.entity.Diary;
import com.example.diarysystem.service.DiaryService;
import com.example.diarysystem.utils.Result;
import com.example.diarysystem.utils.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController //控制器
@RequestMapping("/diary") //定义基础路径
public class DiaryController {

    @Autowired
    private DiaryService diaryService;

    // 1. 增：新增日记
    @PostMapping("/add") //POST请求
    public Result<?> addDiary(@RequestBody Diary diary) { //解析前端JSON到实体类对象
        Long currentUserId = UserContext.getUserId(); //获取用户ID
        if (currentUserId == null) {
            return Result.error("未登录，请先登录");
        }

        diary.setUserId(currentUserId); // 自动绑定作者ID
        boolean success = diaryService.save(diary); //数据持久化到数据库
        return success ? Result.success("新增成功") : Result.error("新增失败"); //三元运算符
    }

    // 2. 删：逻辑删除日记
    @DeleteMapping("/delete/{id}") //监听 HTTP DELETE 请求
    public Result<?> deleteDiary(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId(); // 获取当前登录用户的 ID

        // 越权校验
        Diary existDiary = diaryService.getById(id);
        if (existDiary == null || !existDiary.getUserId().equals(currentUserId)) { //判断这条日记的作者是不是当前登录的用户。
            return Result.error("日记不存在或无权删除");
        }

        // 因为有 @TableLogic，这里是软删除
        boolean success = diaryService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    // 3. 改：修改日记
    @PutMapping("/update")
    public Result<?> updateDiary(@RequestBody Diary diary) {
        Long currentUserId = UserContext.getUserId();

        // 越权校验
        Diary existDiary = diaryService.getById(diary.getId());
        if (existDiary == null || !existDiary.getUserId().equals(currentUserId)) {
            return Result.error("日记不存在或无权修改");
        }

        diary.setUserId(currentUserId); // 防止篡改作者
        boolean success = diaryService.updateById(diary);
        return success ? Result.success("修改成功") : Result.error("修改失败");
    }

    // 4.1 查：根据ID查单条
    @GetMapping("/{id}")
    public Result<Diary> getDiary(@PathVariable Long id) {
        Long currentUserId = UserContext.getUserId(); //从线程上下文（ThreadLocal）中获取当前登录用户的 ID。
        Diary diary = diaryService.getById(id);

        if (diary == null || !diary.getUserId().equals(currentUserId)) {
            return Result.error("日记不存在或无权查看");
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
}