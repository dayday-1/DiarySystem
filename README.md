# 日记系统 交接说明

## 1. 项目概况
- 技术栈：Spring Boot 3.5.16 + MyBatis-Plus（连接数据库） + MySQL（数据库） + Spring Security （加密）+ JWT （token凭证）+ Spring MVC+ javascript（前端）
- 构建：Maven
- 启动方式：运行 DiarySystemApplication
- 数据库：MySQL，库名  diary_db，表名 diary_content、diary_category、sys_user

## 2. 数据模型
Diary 实体字段：
- id（主键，自增）
- title（标题）
- content（正文）
- createdAt（创建时间）
- updatedAt（更新时间）
- isDeleted（软删除标记，0/1）

## 3. 已完成的功能
- 前后端
- 页面用户注册
- 用户登录
- 新增日记
- 编辑日记
- 删除日记
- 查询日记
#

##

## 4. 目录结构
C:.
├─.idea
├─.mvn
│  └─wrapper
├─src
│  ├─main
│  │  ├─java
│  │  │  └─com
│  │  │      └─example
│  │  │          └─diarysystem
│  │  │              ├─config
│  │  │              ├─controller
│  │  │              ├─entity
│  │  │              ├─mapper
│  │  │              ├─service
│  │  │              │  └─impl
│  │  │              └─utils
│  │  └─resources
│  │      ├─static
│  │      └─templates
│  └─test
│      └─java
│          └─com
│              └─example
│                  └─diarysystem
└─target
    ├─classes
    │  ├─com
    │  │  └─example
    │  │      └─diarysystem
    │  │          ├─config
    │  │          ├─controller
    │  │          ├─entity
    │  │          ├─mapper
    │  │          ├─service
    │  │          │  └─impl
    │  │          └─utils
    │  └─static
    ├─generated-sources
    │  └─annotations
    ├─generated-test-sources
    │  └─test-annotations
    ├─maven-status
    │  └─maven-compiler-plugin
    │      └─compile
    │          └─default-compile
    └─test-classes
        └─com
            └─example
                └─diarysystem