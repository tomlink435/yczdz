# 盐城找搭子 Web应用

这是一个基于Spring Boot + React的盐城找搭子Web应用，支持移动端响应式设计。

## 技术栈

### 后端
- **Spring Boot 3.2.0** - Java后端框架
- **MySQL** - 关系型数据库
- **Spring Data JPA** - 数据持久化框架
- **Redis** - 缓存和会话存储
- **RabbitMQ** - 消息队列

### 前端
- **React 18** - 前端框架
- **Axios** - HTTP请求库
- **响应式设计** - 支持移动端和桌面端

## 项目结构

```
jslearn/
├── backend/          # Spring Boot后端项目
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/yancheng/buddyfinder/
│   │       │       ├── config/      # 配置类（Redis、RabbitMQ、CORS）
│   │       │       ├── controller/  # 控制器
│   │       │       ├── service/     # 服务层
│   │       │       └── consumer/    # 消息消费者
│   │       └── resources/
│   │           └── application.yml # 配置文件
│   └── pom.xml      # Maven依赖配置
│
└── frontend/         # React前端项目
    ├── src/
    │   ├── components/  # React组件
    │   ├── services/    # API服务
    │   └── App.js       # 主应用组件
    └── package.json     # NPM依赖配置
```

## 运行前准备

### 1. 安装MySQL
```bash
# macOS (使用Homebrew)
brew install mysql
brew services start mysql

# 或使用Docker
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:8.0
```

**配置MySQL数据库：**
```sql
-- 登录MySQL
mysql -u root -p

-- 创建数据库
CREATE DATABASE buddyfinder DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 或者使用提供的初始化脚本（可选）
-- source backend/src/main/resources/db-init.sql
```

**修改数据库配置：**
编辑 `backend/src/main/resources/application.yml`，根据实际情况修改：
- `username`: MySQL用户名（默认：root）
- `password`: MySQL密码（默认：root）
- `url`: 数据库连接URL（默认：localhost:3306）

### 2. 安装Redis
```bash
# macOS (使用Homebrew)
brew install redis
brew services start redis

# 或使用Docker
docker run -d -p 6379:6379 redis
```

### 3. 安装RabbitMQ
```bash
# macOS (使用Homebrew)
brew install rabbitmq
brew services start rabbitmq

# 或使用Docker
docker run -d -p 5672:5672 -p 15672:15672 rabbitmq:management
```

### 4. 安装Java 17
确保已安装Java 17或更高版本

### 5. 安装Node.js
确保已安装Node.js 16或更高版本

## 运行步骤

### 启动后端服务

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 启动前端服务

```bash
cd frontend
npm install
npm start
```

前端应用将在 `http://localhost:3000` 启动

## 测试接口

- **基础联通测试**: `GET http://localhost:8080/api/test/ping`
- **完整健康检查**: `GET http://localhost:8080/api/test/health`

## 功能说明

1. **基础联通测试**: 测试前后端基本连接
2. **完整健康检查**: 测试Redis和RabbitMQ连接状态
3. **响应式设计**: 支持手机、平板和桌面端访问

