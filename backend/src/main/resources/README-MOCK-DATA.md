# 模拟数据导入说明

## 数据内容

`mock-data.sql` 文件包含了以下模拟数据：

### 1. 用户数据（10个用户）
- 用户名：zhangsan, lisi, wangwu 等
- 密码：统一为 `123456`（实际项目中应该加密存储）
- 包含不同性别、年龄、地区的用户
- 每个用户都有个人简介和联系方式

### 2. 找搭子需求（15个需求）
- **运动类**：篮球、夜跑
- **游戏类**：王者荣耀、LOL
- **旅游类**：大纵湖、博物馆
- **美食类**：火锅、烧烤
- **电影类**：新电影、经典电影
- **其他类**：学习、摄影、骑行、志愿者、桌游

### 3. 申请数据（20个申请）
- 包含不同状态的申请：PENDING（待审核）、ACCEPTED（已通过）
- 多个用户申请同一个需求
- 自动更新需求的当前人数

### 4. 消息数据（15条消息）
- 系统通知：申请通知、状态变更通知
- 用户聊天：用户之间的交流消息

## 导入方法

### 方法1：使用MySQL命令行（推荐）

```bash
# 1. 登录MySQL
mysql -u root -p

# 2. 选择数据库
USE buddyfinder;

# 3. 导入数据
SOURCE /Users/teresa/Program/jslearn/backend/src/main/resources/mock-data.sql;
```

或者一行命令：

```bash
mysql -u root -p buddyfinder < /Users/teresa/Program/jslearn/backend/src/main/resources/mock-data.sql
```

### 方法2：使用MySQL客户端工具

1. 打开 MySQL Workbench 或其他客户端工具
2. 连接到数据库
3. 打开 `mock-data.sql` 文件
4. 执行脚本

### 方法3：在应用启动时自动导入（可选）

如果需要每次启动都导入数据，可以创建一个 `CommandLineRunner` 类。

## 测试账号

导入数据后，可以使用以下账号登录（如果实现了登录功能）：

| 用户名 | 密码 | 昵称 |
|--------|------|------|
| zhangsan | 123456 | 张三 |
| lisi | 123456 | 李四 |
| wangwu | 123456 | 王五 |
| zhaoliu | 123456 | 赵六 |
| sunqi | 123456 | 孙七 |

## 注意事项

1. **密码安全**：模拟数据中的密码都是明文 `123456`，实际项目中应该使用加密存储
2. **数据清理**：脚本开头有清空数据的SQL（已注释），如需清空数据可取消注释
3. **时间字段**：活动时间都是基于当前时间的未来时间，使用 `DATE_ADD(NOW(), INTERVAL X DAY)`
4. **外键约束**：确保先导入用户数据，再导入其他关联数据

## 验证数据

导入后可以执行以下SQL验证：

```sql
-- 查看用户数量
SELECT COUNT(*) FROM users;

-- 查看找搭子需求
SELECT * FROM buddy_requests;

-- 查看申请
SELECT * FROM applications;

-- 查看消息
SELECT * FROM messages;
```

## 清空数据（谨慎使用）

如果需要清空所有数据重新导入：

```sql
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE messages;
TRUNCATE TABLE applications;
TRUNCATE TABLE buddy_requests;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;
```

