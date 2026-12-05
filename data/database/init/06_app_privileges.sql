REVOKE ALL PRIVILEGES ON gameHub.* FROM 'gamehub_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON gameHub.* TO 'gamehub_app'@'%';
