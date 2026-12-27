# 根据需求选择版本，如 mysql:8.0、mysql:5.7
FROM mysql:8.0

# 设置 root 密码（必填，否则容器无法正常初始化）
ENV MYSQL_ROOT_PASSWORD=erop@1234

# 将初始化 SQL 脚本复制到官方自动执行目录
# 容器首次启动且数据目录为空时自动执行
COPY init.sql /docker-entrypoint-initdb.d/

# 暴露默认端口
EXPOSE 3306