# 构建（确保当前目录有 Dockerfile 和 init.sql）

# 整体按 6 步推进：建表 DDL → 实体映射 → application.yml → Repository/Mapper/Service → 初始化数据 → 启动验证


docker build -t erop-mysql:8.0 .


docker run -d \
  --name erop-mysql \
  --restart always \
  -p 3306:3306 \
  -v erop_mysql_data:/var/lib/mysql \
  erop-mysql:8.0