-- Add task queue and runtime duration fields for the remote task monitor.
-- Run this once before testing the duration fields with Apifox.

ALTER TABLE mod_tasks
    ADD COLUMN queue_time DATETIME DEFAULT NULL COMMENT 'Remote scheduling queue enter time' AFTER progress,
    ADD COLUMN wait_duration_seconds BIGINT DEFAULT NULL COMMENT 'Queue waiting duration in seconds' AFTER end_time,
    ADD COLUMN run_duration_seconds BIGINT DEFAULT NULL COMMENT 'Task running duration in seconds' AFTER wait_duration_seconds;

