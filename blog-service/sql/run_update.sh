#!/bin/bash

# 分类表更新脚本
# 用于添加parent_category_id字段并初始化测试数据

echo "========================================="
echo "  博客分类表更新脚本"
echo "========================================="
echo ""

# 数据库配置 - 根据你的实际情况修改
DB_HOST="localhost"
DB_PORT="3306"
DB_USER="root"
DB_PASS="Admin123"
DB_NAME="personal_blog"

# MySQL客户端路径 - macOS安装版
MYSQL_CLIENT="/usr/local/mysql-8.2.0-macos13-arm64/bin/mysql"

# SQL文件路径
SQL_FILE="$(dirname "$0")/update_category_table.sql"

echo "数据库配置："
echo "  主机: $DB_HOST"
echo "  端口: $DB_PORT"
echo "  用户: $DB_USER"
echo "  数据库: $DB_NAME"
echo "  MySQL客户端: $MYSQL_CLIENT"
echo "  SQL文件: $SQL_FILE"
echo ""

# 检查SQL文件是否存在
if [ ! -f "$SQL_FILE" ]; then
    echo "❌ 错误: SQL文件不存在: $SQL_FILE"
    exit 1
fi

# 检查MySQL客户端是否存在
if [ ! -f "$MYSQL_CLIENT" ]; then
    echo "❌ 错误: MySQL客户端不存在: $MYSQL_CLIENT"
    echo ""
    echo "请安装MySQL客户端，或修改脚本中的MYSQL_CLIENT路径"
    exit 1
fi

echo "开始执行SQL..."
echo ""

# 执行SQL文件
if $MYSQL_CLIENT -h$DB_HOST -P$DB_PORT -u$DB_USER -p$DB_PASS $DB_NAME < "$SQL_FILE"; then
    echo ""
    echo "✅ SQL执行成功！"
    echo ""
    echo "你可以："
    echo "1. 检查数据库更新是否成功"
    echo "2. 访问分类管理页面验证"
    echo ""
else
    echo ""
    echo "❌ SQL执行失败！"
    echo ""
    echo "可能的原因："
    echo "1. MySQL服务未启动"
    echo "2. 数据库用户名/密码错误"
    echo "3. 数据库不存在"
    echo ""
    echo "请手动执行以下SQL文件："
    echo "$SQL_FILE"
    echo ""
    exit 1
fi
