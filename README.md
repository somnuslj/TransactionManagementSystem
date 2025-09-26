# 项目名称
    TMS
# 项目介绍
    一个基于 Spring Boot 构建的后端服务项目，用于实现交易记录管理功能。支持 RESTful API 接口，集成数据库、缓存等常用功能。
# 项目功能
    本项目可以新增交易记录
    修改交易记录（只能修改交易记录描述）
    删除交易记录（软删除）
    查询单条交易记录详情
    根据条件分页查询交易记录
# 技术栈
    H2 内存数据库
    Caffeine缓存
    Spring Boot
    MyBatis
    MapStruct
    swagger
# 环境要求
    jdk17
# 打包部署说明
    代码直接启动说明：启动前先编译一下，因为防止mapstrct对应的类没有生成会报错
    jar包：使用jar包部署方式进行部署：java -jar {jar包名称};部署jar包后可以直接使用，没有前端页面
    服务调用地址：http://localhost:10002/
    数据库访问地址：http://localhost:10002/h2-console;JDBC URL:jdbc:h2:mem:testdb;User Name:root;Password:root
    swagger访问地址：http://localhost:10002/swagger-ui.html
# 数据库初始化sql见文件
    schema.sql
# 测试说明
    resources文件件下提供了一个：汇丰接口调试.postman_collection.json 文件，是我自己本地测试的时候使用的


