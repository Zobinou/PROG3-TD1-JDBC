 
 -- 1. Create database--
CREATE DATABASE product_management_db;

 --2. Create user (non-admin)--
CREATE USER product_manager_user WITH PASSWORD '123456';

-- 3. Grant privileges on database --
GRANT ALL PRIVILEGES ON DATABASE product_management_db TO product_manager_user;
