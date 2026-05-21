-- Create the Nacos PostgreSQL user and database.
-- This script is intended for the official postgres Docker image
-- and should be mounted into /docker-entrypoint-initdb.d.

-- Create login role: nacos / nacos
SELECT 'CREATE USER nacos WITH LOGIN PASSWORD ''nacos'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles WHERE rolname = 'nacos'
)\gexec

-- Create database: nacos, owned by nacos
SELECT 'CREATE DATABASE nacos OWNER nacos ENCODING ''UTF8'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database WHERE datname = 'nacos'
)\gexec

GRANT ALL PRIVILEGES ON DATABASE nacos TO nacos;
