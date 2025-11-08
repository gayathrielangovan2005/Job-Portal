-- SQL script to fix the users table structure
-- Run this in your MySQL database to fix the schema mismatch

USE job_portal;

-- Option 1: Drop and recreate the table (WARNING: This will delete all existing user data)
-- DROP TABLE IF EXISTS users;

-- Option 2: Fix the existing table by removing the 'name' column if it exists
-- and ensuring the correct columns are present
ALTER TABLE users 
DROP COLUMN IF EXISTS name;

-- Ensure all required columns exist with correct names
ALTER TABLE users 
MODIFY COLUMN first_name VARCHAR(255) NOT NULL,
MODIFY COLUMN last_name VARCHAR(255) NOT NULL;

-- Verify the table structure
DESCRIBE users;

