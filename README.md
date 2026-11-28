# 日记系统 

## 一. 项目简介
这是一个基于前后端分离架构开发的全栈日记管理系统。实现了日记的全生命周期管理（增删改查、多条件检索）， 后端采用 Spring Boot 3 生态，前端使用 Vue 3 响应式框架，并成功部署至 Linux 服务器， 通过 Nginx 实现动静分离与反向代理，引入 Redis 提升热点数据读取性能。
- 后端：Spring Boot 3.5.16 + MyBatis-Plus（连接数据库） + MySQL（数据库） + Spring Security （加密）+ JWT （token凭证）+ Spring MVC
- 前端：Vue 3 (CDN/Composition API) + 原生 HTML/JS、Fetch API
- 数据库：MySQL
- 缓存：Redis (StringRedisTemplate)
- 服务器：Linux (CentOS) + Nginx 反向代理
- 工程化：全局统一返回体 + 全局异常处理 + CORS 跨域配置

## 二. 数据模型
Diary 实体字段：
- id（主键，自增）
- title（标题）
- content（正文）
- createdAt（创建时间）
- updatedAt（更新时间）
- isDeleted（软删除标记，0/1）

## 三. 已完成的功能
- 页面用户注册（密码加密存储）
- 用户登录（签发 Token）
- 新增日记
- 编辑日记
- 删除日记
- 查询日记（多条件检索）
#

##

## 四. 技术知识
### 1、Spring Boot的核心：“约定优于配置”（开箱即用）
> 作用简化 Spring 应用的初始搭建和开发过程

自动装配、写好配置文件
