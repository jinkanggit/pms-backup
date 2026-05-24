# 分类表更新说明

## 问题
分类管理页面打开时报404，提示"获取目录树数据错误"。

## 原因
数据库表 `person_category` 缺少 `parent_category_id` 字段，后端也没有对应的树形结构接口。

## 解决方案 - 方案2（完善后端树形结构）

### 已完成的工作
- ✅ 修改数据库表结构，添加 `parent_category_id` 字段（需要执行SQL）
- ✅ 更新后端实体类、Model、Service、Controller
- ✅ 新增树形结构DTO和构建逻辑
- ✅ 新增 `/category/getCategoryTree` 和 `/category/findAllCategory` 接口

### 需要执行的SQL

#### 方法一：使用自动化脚本（推荐）
```bash
cd /path/to/personal-blog/personal-multi-blog/blog-service/sql
./run_update.sh
```

#### 方法二：手动执行SQL
```bash
mysql -uroot -pAdmin123 personal_blog < update_category_table.sql
```

#### 方法三：使用MySQL客户端
在你喜欢的MySQL客户端（如Navicat、DBeaver等）中直接执行 `update_category_table.sql` 文件中的内容。

## SQL文件说明

### update_category_table.sql
包含以下操作：
1. 添加 `parent_category_id` 字段到 `person_category` 表
2. 更新默认分类的 `parent_category_id` 为 0
3. （可选）插入测试分类数据

### run_update.sh
自动化执行SQL的脚本，包含：
- 数据库连接配置
- 错误处理和提示
- 友好的输出信息

## 验证

执行完SQL后，访问分类管理页面，应该能看到：
- 树形目录结构正常显示
- 可以添加子分类
- 可以编辑和删除分类

## 数据库配置

如果需要修改数据库连接信息，请编辑 `run_update.sh` 文件：
```bash
DB_HOST="localhost"
DB_PORT="3306"
DB_USER="root"
DB_PASS="Admin123"
DB_NAME="personal_blog"
```
