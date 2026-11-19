package com.example.diarysystem.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.diarysystem.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
    // 继承 BaseMapper 后，MyBatis-Plus 会自动写好增删改查
}
