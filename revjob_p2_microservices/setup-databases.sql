-- RevJobs Microservices - Database Setup Script
-- Run this script to create all required databases

-- Create databases
CREATE DATABASE IF NOT EXISTS revjobs_users;
CREATE DATABASE IF NOT EXISTS revjobs_jobs;
CREATE DATABASE IF NOT EXISTS revjobs_applications;
CREATE DATABASE IF NOT EXISTS revjobs_messages;
CREATE DATABASE IF NOT EXISTS revjobs_notifications;

-- Show created databases
SHOW DATABASES LIKE 'revjobs%';

-- Success message
SELECT 'All RevJobs databases created successfully!' AS Status;






