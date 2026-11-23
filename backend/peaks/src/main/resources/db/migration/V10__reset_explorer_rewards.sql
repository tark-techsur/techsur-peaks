-- Reset accumulated rewards for the mission refresh while preserving profiles.
UPDATE explorers
SET total_miles = 0,
    tickets_balance = 0
WHERE total_miles <> 0 OR tickets_balance <> 0;
