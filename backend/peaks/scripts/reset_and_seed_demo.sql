-- DESTRUCTIVE: replace all Peaks application data with fictional demonstration data.
-- Use only on a dedicated development database after all Flyway migrations have run.
-- This does not clear Neon Auth accounts, Flyway history, or object-storage files.
-- Existing sign-in accounts will need to create new Explorer profiles afterward.
-- Run manually with psql -v ON_ERROR_STOP=1; never include this script in Flyway.
BEGIN;

DELETE FROM marketplace_purchases;
DELETE FROM mission_rewards;
DELETE FROM featured_journey_masteries;
DELETE FROM mission_participants;
DELETE FROM mission_assignments;
DELETE FROM explorer_labels;
DELETE FROM missions;
DELETE FROM marketplace_items;
DELETE FROM explorers;
DELETE FROM labels;

CREATE TEMPORARY TABLE refresh_missions (
    title TEXT PRIMARY KEY, description TEXT NOT NULL, difficulty TEXT NOT NULL,
    miles_reward INTEGER NOT NULL, tickets_reward INTEGER NOT NULL, label_names TEXT NOT NULL,
    mission_type TEXT NOT NULL
) ON COMMIT DROP;

INSERT INTO refresh_missions VALUES
    ('Build an Accessible Navigation Menu', 'Create a keyboard-friendly navigation menu and verify its behavior with a screen reader.', 'BEGINNER', 50, 10, 'React|UI', 'SOLO'),
    ('Implement a Theme Switcher', 'Add a light and dark theme switcher that remembers the selected preference.', 'INTERMEDIATE', 200, 40, 'React|UI', 'SOLO'),
    ('Develop a Multi-Step Form', 'Build a multi-step form that preserves input and validates each step.', 'INTERMEDIATE', 150, 30, 'React|UI', 'SOLO'),
    ('Create a Reusable Toast System', 'Work together with fellow Explorers to build notification messages with accessible announcements and dismissal controls.', 'ADVANCED', 350, 70, 'React|UI', 'EXPEDITION'),
    ('Audit a Page for Accessibility', 'Work together with fellow Explorers to identify and fix accessibility issues on a page, then document the results.', 'ADVANCED', 250, 50, 'React|UI', 'EXPEDITION'),
    ('Create a Paginated API Endpoint', 'Add a paginated endpoint with documented query parameters and stable ordering.', 'BEGINNER', 50, 10, 'Backend|API', 'SOLO'),
    ('Design an API Filtering Feature', 'Add composable filters to a list endpoint and test their combinations.', 'INTERMEDIATE', 200, 40, 'Backend|API', 'SOLO'),
    ('Document an Existing REST API', 'Describe endpoint inputs, outputs, error cases, and practical examples.', 'INTERMEDIATE', 150, 30, 'Backend|API', 'SOLO'),
    ('Review API Pagination Performance', 'Work together with fellow Explorers to inspect a list endpoint for inefficient queries and document improvements.', 'ADVANCED', 350, 70, 'Backend|API', 'EXPEDITION'),
    ('Introduce Versioned API Responses', 'Work together with fellow Explorers to design a versioning approach and implement a compatible example endpoint.', 'ADVANCED', 250, 50, 'Backend|API', 'EXPEDITION'),
    ('Create a Spring Boot Health Check', 'Expose a health indicator for an application dependency and document its output.', 'BEGINNER', 50, 10, 'Java|Spring Boot', 'SOLO'),
    ('Write Parameterized Java Tests', 'Use parameterized tests to cover several meaningful input and output cases.', 'INTERMEDIATE', 200, 40, 'Java|Spring Boot', 'SOLO'),
    ('Configure Environment-Based Settings', 'Move environment-specific settings to configuration and document required values.', 'INTERMEDIATE', 150, 30, 'Java|Spring Boot', 'SOLO'),
    ('Handle a Concurrent Update', 'Work together with fellow Explorers to protect a shared record from conflicting updates and test the chosen approach.', 'ADVANCED', 350, 70, 'Java|Spring Boot', 'EXPEDITION'),
    ('Upgrade a Java Dependency', 'Evaluate and update a dependency, run relevant tests, and record compatibility changes.', 'ADVANCED', 250, 50, 'Java|Spring Boot', 'SOLO'),
    ('Map an Application Deployment', 'Diagram the path from source code to a running application and identify its dependencies.', 'BEGINNER', 50, 10, 'Infrastructure|DevOps', 'SOLO'),
    ('Build a Container Image', 'Containerize a sample service and explain how to run it locally.', 'INTERMEDIATE', 200, 40, 'Infrastructure|DevOps', 'SOLO'),
    ('Create a Deployment Checklist', 'Write a practical checklist for deployment, verification, and rollback.', 'INTERMEDIATE', 150, 30, 'Infrastructure|DevOps', 'SOLO'),
    ('Review Service Observability', 'Work together with fellow Explorers to identify gaps in logs, metrics, and alerts for an application workflow.', 'ADVANCED', 350, 70, 'Infrastructure|DevOps', 'EXPEDITION'),
    ('Practice an Incident Retrospective', 'Facilitate a blameless retrospective for a simulated incident and record action items.', 'ADVANCED', 250, 50, 'Infrastructure|DevOps', 'SOLO'),
    ('Model a New Database Relationship', 'Design and document a relationship between two entities with appropriate constraints.', 'BEGINNER', 50, 10, 'Data|Backend', 'SOLO'),
    ('Audit Data Validation Rules', 'Review validation across an API and database and propose consistent constraints.', 'INTERMEDIATE', 200, 40, 'Data|Backend', 'SOLO'),
    ('Investigate Duplicate Records', 'Identify a source of duplicate records and propose a prevention strategy.', 'INTERMEDIATE', 150, 30, 'Data|Backend', 'SOLO'),
    ('Review Database Backup Recovery', 'Work together with fellow Explorers to document a backup restoration procedure and practice it in a safe environment.', 'ADVANCED', 350, 70, 'Data|Backend', 'EXPEDITION'),
    ('Improve a Reporting Query', 'Make a reporting query easier to understand or faster and compare the results.', 'ADVANCED', 250, 50, 'Data|Backend', 'SOLO'),
    ('Evaluate an AI Assistant Workflow', 'Try an AI assistant on a bounded task and document where human review was needed.', 'BEGINNER', 50, 10, 'AI|Knowledge Sharing', 'SOLO'),
    ('Compare Search Approaches', 'Compare keyword and semantic search on a small documented set of examples.', 'INTERMEDIATE', 200, 40, 'AI|Knowledge Sharing', 'SOLO'),
    ('Assess AI Data Privacy', 'Map the data used in an AI workflow and identify appropriate handling controls.', 'INTERMEDIATE', 150, 30, 'AI|Knowledge Sharing', 'SOLO'),
    ('Share an AI Learning Demonstration', 'Work together with fellow Explorers to demonstrate a practical AI technique and discuss its limitations with colleagues.', 'ADVANCED', 350, 70, 'AI|Knowledge Sharing', 'EXPEDITION'),
    ('Investigate AI Evaluation Metrics', 'Compare useful evaluation metrics for an AI feature and recommend a small test set.', 'ADVANCED', 250, 50, 'AI|Knowledge Sharing', 'SOLO'),
    ('Facilitate a Team Planning Session', 'Lead a planning conversation that ends with owners, priorities, and next steps.', 'BEGINNER', 50, 10, 'Leadership|Communication', 'SOLO'),
    ('Create a Team Working Agreement', 'Collaborate on expectations for communication, meetings, and shared responsibilities.', 'INTERMEDIATE', 200, 40, 'Leadership|Communication', 'SOLO'),
    ('Write a Project Status Update', 'Communicate progress, blockers, and next steps in a concise update.', 'INTERMEDIATE', 150, 30, 'Leadership|Communication', 'SOLO'),
    ('Practice Delegating Work', 'Work together with fellow Explorers to delegate a bounded task with clear context, ownership, and a follow-up plan.', 'ADVANCED', 350, 70, 'Leadership|Communication', 'EXPEDITION'),
    ('Resolve a Team Dependency', 'Coordinate across teams to clarify a dependency and agree on the next action.', 'ADVANCED', 250, 50, 'Leadership|Communication', 'SOLO'),
    ('Schedule a Mentor Conversation', 'Meet with a mentor to discuss one specific development goal and next steps.', 'BEGINNER', 50, 10, 'Mentorship|Career Development', 'SOLO'),
    ('Shadow a Colleague for a Day', 'Observe a colleague''s workflow and share two useful insights.', 'INTERMEDIATE', 200, 40, 'Mentorship|Career Development', 'SOLO'),
    ('Practice a Technical Interview', 'Complete a practice interview and identify specific areas to improve.', 'INTERMEDIATE', 150, 30, 'Mentorship|Career Development', 'SOLO'),
    ('Share a Career Lesson', 'Work together with fellow Explorers to write or present a lesson from a professional experience and invite discussion.', 'ADVANCED', 350, 70, 'Mentorship|Career Development', 'EXPEDITION'),
    ('Set a Thirty-Day Learning Goal', 'Choose a measurable learning goal and review progress after thirty days.', 'ADVANCED', 250, 50, 'Mentorship|Career Development', 'SOLO'),
    ('Host a Pair Programming Session', 'Pair with a colleague on a bounded task and reflect on what you learned.', 'BEGINNER', 50, 10, 'Collaboration|Knowledge Sharing', 'SOLO'),
    ('Review a Pull Request Thoughtfully', 'Give actionable feedback that addresses correctness, readability, and maintainability.', 'INTERMEDIATE', 200, 40, 'Collaboration|Knowledge Sharing', 'SOLO'),
    ('Interview a Partner Team', 'Learn how a partner team works and share opportunities for collaboration.', 'INTERMEDIATE', 150, 30, 'Collaboration|Knowledge Sharing', 'SOLO'),
    ('Document a Technical Decision', 'Work together with fellow Explorers to write a concise decision record describing context, options, and consequences.', 'ADVANCED', 350, 70, 'Collaboration|Knowledge Sharing', 'EXPEDITION'),
    ('Share a Reusable Team Resource', 'Create and share a template, checklist, or example that solves a recurring problem.', 'ADVANCED', 250, 50, 'Collaboration|Knowledge Sharing', 'SOLO'),
    ('Create a Test Plan', 'Write a focused test plan covering normal behavior, edge cases, and failures.', 'BEGINNER', 50, 10, 'Quality|Security', 'SOLO'),
    ('Review Input Handling', 'Identify how an application validates and handles untrusted input.', 'INTERMEDIATE', 200, 40, 'Quality|Security', 'SOLO'),
    ('Create a Dependency Review Checklist', 'Document how the team evaluates dependency updates and known vulnerabilities.', 'INTERMEDIATE', 150, 30, 'Quality|Security', 'SOLO'),
    ('Run a Cross-Browser UI Check', 'Work together with fellow Explorers to test a key workflow in multiple browsers and document any differences.', 'ADVANCED', 350, 70, 'Quality|Security', 'EXPEDITION'),
    ('Perform a Lightweight Threat Review', 'Identify assets, entry points, and practical mitigations for a small feature.', 'ADVANCED', 250, 50, 'Quality|Security', 'SOLO');

INSERT INTO labels (name)
SELECT DISTINCT trim(label_name)
FROM refresh_missions s CROSS JOIN LATERAL unnest(string_to_array(s.label_names, '|')) AS label_name
ON CONFLICT (name) DO NOTHING;

INSERT INTO missions (title, description, difficulty, miles_reward, tickets_reward, status, mission_type)
SELECT title, description, difficulty, miles_reward, tickets_reward, 'PUBLISHED', mission_type
FROM refresh_missions;

INSERT INTO mission_labels (mission_id, label_id)
SELECT m.id, l.id
FROM refresh_missions s
JOIN missions m ON m.title = s.title
CROSS JOIN LATERAL unnest(string_to_array(s.label_names, '|')) AS label_name
JOIN labels l ON l.name = trim(label_name);

INSERT INTO marketplace_items (name, description, ticket_price) VALUES
    ('TechSur Sticker Pack', 'A collection of TechSur-themed stickers for your workspace.', 50),
    ('TechSur Notebook', 'A notebook for ideas, plans, and lessons from your journey.', 100),
    ('TechSur Mug', 'A TechSur-inspired mug for your favorite drink.', 150),
    ('TechSur T-Shirt', 'A TechSur-inspired T-shirt for your next adventure.', 250),
    ('TechSur Hoodie', 'A comfortable TechSur-inspired hoodie.', 400),
    ('Desk Essentials Kit', 'A collection of useful items for your workspace.', 300);


-- The following fictional profiles are visible in the directory but cannot sign in.
CREATE TEMPORARY TABLE demo_explorers (demo_key TEXT PRIMARY KEY, explorer_id BIGINT NOT NULL) ON COMMIT DROP;
WITH created AS (
    INSERT INTO explorers (first_name, last_name, job_title, location, bio, total_miles, tickets_balance)
    VALUES
        ('Alex', 'River', 'Frontend Developer', 'Philadelphia, PA', 'Enjoys building accessible experiences.', 0, 0),
        ('Morgan', 'Lane', 'Backend Developer', 'Washington, DC', 'Enjoys building reliable APIs.', 0, 0),
        ('Jordan', 'Ellis', 'Software Engineer', 'Remote', 'Enjoys learning and sharing knowledge.', 0, 0)
    RETURNING id, first_name
)
INSERT INTO demo_explorers (demo_key, explorer_id)
SELECT first_name, id FROM created;

-- Approved Solo Missions give the sample Explorers real Journey progress.
CREATE TEMPORARY TABLE demo_completions (demo_key TEXT NOT NULL, title TEXT NOT NULL) ON COMMIT DROP;
INSERT INTO demo_completions VALUES
    ('Alex', 'Build an Accessible Navigation Menu'),
    ('Alex', 'Implement a Theme Switcher'),
    ('Alex', 'Develop a Multi-Step Form'),
    ('Morgan', 'Create a Paginated API Endpoint'),
    ('Morgan', 'Design an API Filtering Feature'),
    ('Jordan', 'Schedule a Mentor Conversation'),
    ('Jordan', 'Shadow a Colleague for a Day');

INSERT INTO mission_assignments (mission_id, explorer_id, status, accepted_at, approved_at)
SELECT m.id, e.explorer_id, 'APPROVED', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM demo_completions d
JOIN demo_explorers e ON e.demo_key = d.demo_key
JOIN missions m ON m.title = d.title AND m.mission_type = 'SOLO';

INSERT INTO mission_participants (assignment_id, explorer_id, joined_at)
SELECT a.id, a.explorer_id, a.accepted_at FROM mission_assignments a;

UPDATE explorers e SET total_miles = earned.miles, tickets_balance = earned.tickets
FROM (
    SELECT a.explorer_id, SUM(m.miles_reward)::integer AS miles, SUM(m.tickets_reward)::integer AS tickets
    FROM mission_assignments a JOIN missions m ON m.id = a.mission_id
    WHERE a.status = 'APPROVED' GROUP BY a.explorer_id
) earned WHERE e.id = earned.explorer_id;

INSERT INTO featured_journey_masteries (explorer_id, label_id, position)
SELECT e.explorer_id, l.id, 0
FROM demo_explorers e JOIN labels l ON l.name = CASE e.demo_key
    WHEN 'Alex' THEN 'React' WHEN 'Morgan' THEN 'API' WHEN 'Jordan' THEN 'Mentorship' END;

-- Seed an ongoing Expedition with two sample participants.
INSERT INTO mission_assignments (mission_id, explorer_id, status, accepted_at)
SELECT m.id, e.explorer_id, 'ACTIVE', CURRENT_TIMESTAMP
FROM missions m CROSS JOIN demo_explorers e
WHERE m.title = 'Create a Reusable Toast System' AND m.mission_type = 'EXPEDITION' AND e.demo_key = 'Alex';
INSERT INTO mission_participants (assignment_id, explorer_id, joined_at)
SELECT a.id, e.explorer_id, CURRENT_TIMESTAMP
FROM mission_assignments a JOIN missions m ON m.id = a.mission_id
CROSS JOIN demo_explorers e
WHERE m.title = 'Create a Reusable Toast System' AND e.demo_key IN ('Alex', 'Morgan');

-- A sample purchase is recorded and deducted from the sample Explorer balance.
INSERT INTO marketplace_purchases (explorer_id, item_id, tickets_paid, purchased_at)
SELECT e.explorer_id, i.id, i.ticket_price, CURRENT_TIMESTAMP
FROM demo_explorers e CROSS JOIN marketplace_items i
WHERE e.demo_key = 'Alex' AND i.name = 'TechSur Sticker Pack';
UPDATE explorers SET tickets_balance = tickets_balance - 50
WHERE id = (SELECT explorer_id FROM demo_explorers WHERE demo_key = 'Alex');

COMMIT;
