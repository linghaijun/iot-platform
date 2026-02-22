-- Add aggregation_type column to device_point table
-- This allows each point to have a custom aggregation type for chart display

ALTER TABLE device_point 
ADD COLUMN aggregation_type VARCHAR(10) DEFAULT 'mean' COMMENT 'Aggregation type: mean/sum/min/max' 
AFTER access_mode;

-- Update existing numeric points to have default aggregation
-- (No action needed as default is 'mean')
