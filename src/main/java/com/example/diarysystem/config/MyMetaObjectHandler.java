package com.example.diarysystem.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

/**
 * 自动填充处理器。插入、更新时自动填充时间
 * */

@Component
public class MyMetaObjectHandler implements MetaObjectHandler { //自动填充处理器

    // 插入时自动填充
    @Override
    public void insertFill(MetaObject metaObject) {
        // 当实体类里标注了 fill = FieldFill.INSERT 时，自动填入当前时间
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    // 更新时自动填充
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}