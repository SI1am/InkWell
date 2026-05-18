CREATE DATABASE IF NOT EXISTS inkwell_auth_db;
CREATE DATABASE IF NOT EXISTS inkwell_post_db;
CREATE DATABASE IF NOT EXISTS inkwell_comment_db;

GRANT ALL PRIVILEGES ON inkwell_auth_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON inkwell_post_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON inkwell_comment_db.* TO 'root'@'%';

FLUSH PRIVILEGES;
