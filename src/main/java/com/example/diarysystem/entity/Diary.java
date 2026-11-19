package com.example.diarysystem.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("diary_content")
public class Diary { // 日记实体类
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long categoryId;
    private String title;
    private String content;
    private String mood;

    // 配合 application.yml 里的逻辑删除配置
    @TableLogic
    @TableField("is_deleted")
    private Integer isDeleted;

    // 插入时自动填充时间
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 插入和更新时自动填充时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}