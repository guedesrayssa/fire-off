-- Migration: Add created_at column to allocation_decisions
ALTER TABLE allocation_decisions
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP WITH TIME ZONE DEFAULT now() NOT NULL;