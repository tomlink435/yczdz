#!/bin/bash
# MySQL密码重置脚本（适用于Homebrew安装的MySQL）

echo "=========================================="
echo "MySQL密码重置脚本"
echo "=========================================="
echo ""

# 停止MySQL服务
echo "1. 停止MySQL服务..."
brew services stop mysql

# 以安全模式启动MySQL（跳过权限检查）
echo "2. 以安全模式启动MySQL..."
mysqld_safe --skip-grant-tables &

# 等待MySQL启动
sleep 3

# 连接MySQL并重置密码
echo "3. 重置root密码..."
mysql -u root <<EOF
FLUSH PRIVILEGES;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
FLUSH PRIVILEGES;
EOF

# 停止安全模式的MySQL
echo "4. 停止安全模式MySQL..."
mysqladmin -u root -proot shutdown

# 正常启动MySQL
echo "5. 正常启动MySQL..."
brew services start mysql

echo ""
echo "=========================================="
echo "密码重置完成！"
echo "新密码: root"
echo "请修改 application.yml 中的密码配置"
echo "=========================================="

