-- init.sql
CREATE DATABASE IF NOT EXISTS erop_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'erop'@'%' IDENTIFIED BY 'erop@1234';

-- 如果用户已存在，确保密码更新为指定值
ALTER USER 'erop'@'%' IDENTIFIED BY 'erop@1234';

GRANT ALL PRIVILEGES ON erop_db.* TO 'erop'@'%';

FLUSH PRIVILEGES;