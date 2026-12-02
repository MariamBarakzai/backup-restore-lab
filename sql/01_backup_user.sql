DROP USER IF EXISTS 'backup_user'@'localhost';
CREATE USER 'backup_user'@'localhost' IDENTIFIED BY 'backup123';

GRANT ALL PRIVILEGES ON `webshop\_search`.* TO 'backup_user'@'localhost';
GRANT ALL PRIVILEGES ON `webshop\_restore\_test`.* TO 'backup_user'@'localhost';