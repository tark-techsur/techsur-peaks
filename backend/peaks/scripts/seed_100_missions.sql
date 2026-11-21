-- Optional prototype data. Run against the intended database with psql -v ON_ERROR_STOP=1 -f <file>.
-- Additive and safe to rerun for existing mission titles; existing missions are not overwritten.
BEGIN;

CREATE TEMPORARY TABLE seed_missions (
    title TEXT PRIMARY KEY, description TEXT NOT NULL, difficulty TEXT NOT NULL,
    miles_reward INTEGER NOT NULL, tickets_reward INTEGER NOT NULL, label_names TEXT NOT NULL
) ON COMMIT DROP;

INSERT INTO seed_missions VALUES
    ('Build an Accessible Navigation Menu', 'Create a keyboard-friendly navigation menu and verify its behavior with a screen reader.', 'BEGINNER', 50, 10, 'React|UI'),
    ('Create a Responsive Profile Card', 'Build a profile card that adapts cleanly to mobile and desktop screens.', 'BEGINNER', 75, 15, 'React|UI'),
    ('Design a Reusable Form Field', 'Create a form field with labels, validation feedback, and accessible error messages.', 'BEGINNER', 100, 20, 'React|UI'),
    ('Implement a Theme Switcher', 'Add a light and dark theme switcher that remembers the selected preference.', 'INTERMEDIATE', 200, 40, 'React|UI'),
    ('Build a Searchable Data Table', 'Create a table with search, sorting, and a useful empty state.', 'INTERMEDIATE', 125, 25, 'React|UI'),
    ('Develop a Multi-Step Form', 'Build a multi-step form that preserves input and validates each step.', 'INTERMEDIATE', 150, 30, 'React|UI'),
    ('Create an Error Boundary', 'Add an error boundary with a clear recovery action for a failed component.', 'INTERMEDIATE', 175, 35, 'React|UI'),
    ('Improve Frontend Loading States', 'Add accessible loading indicators and skeletons to an existing screen.', 'ADVANCED', 300, 60, 'React|UI'),
    ('Create a Reusable Toast System', 'Build notification messages with accessible announcements and dismissal controls.', 'ADVANCED', 350, 70, 'React|UI'),
    ('Audit a Page for Accessibility', 'Identify and fix accessibility issues on a page, then document the results.', 'ADVANCED', 250, 50, 'React|UI'),
    ('Create a Paginated API Endpoint', 'Add a paginated endpoint with documented query parameters and stable ordering.', 'BEGINNER', 50, 10, 'Backend|API'),
    ('Add Request Validation to an API', 'Validate incoming data and return clear errors for invalid requests.', 'BEGINNER', 75, 15, 'Backend|API'),
    ('Implement Consistent API Errors', 'Create a shared error response format and apply it to several endpoints.', 'BEGINNER', 100, 20, 'Backend|API'),
    ('Design an API Filtering Feature', 'Add composable filters to a list endpoint and test their combinations.', 'INTERMEDIATE', 200, 40, 'Backend|API'),
    ('Build a CSV Export Endpoint', 'Create an endpoint that exports selected records as a downloadable CSV file.', 'INTERMEDIATE', 125, 25, 'Backend|API'),
    ('Document an Existing REST API', 'Describe endpoint inputs, outputs, error cases, and practical examples.', 'INTERMEDIATE', 150, 30, 'Backend|API'),
    ('Add API Integration Tests', 'Cover successful requests and key failure cases for a resource endpoint.', 'INTERMEDIATE', 175, 35, 'Backend|API'),
    ('Implement an Idempotent Operation', 'Make a repeatable write operation safe to retry and demonstrate it with tests.', 'ADVANCED', 300, 60, 'Backend|API'),
    ('Review API Pagination Performance', 'Inspect a list endpoint for inefficient queries and document improvements.', 'ADVANCED', 350, 70, 'Backend|API'),
    ('Introduce Versioned API Responses', 'Design a versioning approach and implement a compatible example endpoint.', 'ADVANCED', 250, 50, 'Backend|API'),
    ('Create a Spring Boot Health Check', 'Expose a health indicator for an application dependency and document its output.', 'BEGINNER', 50, 10, 'Java|Spring Boot'),
    ('Add a Transactional Service Method', 'Implement a transactional operation and test that a failure rolls back changes.', 'BEGINNER', 75, 15, 'Java|Spring Boot'),
    ('Refactor a Java Service', 'Improve the readability of a service while preserving its existing behavior.', 'BEGINNER', 100, 20, 'Java|Spring Boot'),
    ('Write Parameterized Java Tests', 'Use parameterized tests to cover several meaningful input and output cases.', 'INTERMEDIATE', 200, 40, 'Java|Spring Boot'),
    ('Add Structured Application Logging', 'Introduce structured logs for a service operation without recording sensitive data.', 'INTERMEDIATE', 125, 25, 'Java|Spring Boot'),
    ('Configure Environment-Based Settings', 'Move environment-specific settings to configuration and document required values.', 'INTERMEDIATE', 150, 30, 'Java|Spring Boot'),
    ('Investigate a Slow JPA Query', 'Find an inefficient JPA query and verify an improvement using representative data.', 'INTERMEDIATE', 175, 35, 'Java|Spring Boot'),
    ('Create a Repository Query', 'Implement and test a repository query for a realistic business requirement.', 'ADVANCED', 300, 60, 'Java|Spring Boot'),
    ('Handle a Concurrent Update', 'Protect a shared record from conflicting updates and test the chosen approach.', 'ADVANCED', 350, 70, 'Java|Spring Boot'),
    ('Upgrade a Java Dependency', 'Evaluate and update a dependency, run relevant tests, and record compatibility changes.', 'ADVANCED', 250, 50, 'Java|Spring Boot'),
    ('Map an Application Deployment', 'Diagram the path from source code to a running application and identify its dependencies.', 'BEGINNER', 50, 10, 'Infrastructure|DevOps'),
    ('Create a Local Development Guide', 'Document the steps and prerequisites needed to run a project locally.', 'BEGINNER', 75, 15, 'Infrastructure|DevOps'),
    ('Add a Continuous Integration Check', 'Add an automated build or test check and document how to diagnose failures.', 'BEGINNER', 100, 20, 'Infrastructure|DevOps'),
    ('Build a Container Image', 'Containerize a sample service and explain how to run it locally.', 'INTERMEDIATE', 200, 40, 'Infrastructure|DevOps'),
    ('Review Application Configuration', 'Inventory configuration values and identify missing defaults or validation.', 'INTERMEDIATE', 125, 25, 'Infrastructure|DevOps'),
    ('Create a Deployment Checklist', 'Write a practical checklist for deployment, verification, and rollback.', 'INTERMEDIATE', 150, 30, 'Infrastructure|DevOps'),
    ('Measure Application Startup Time', 'Measure startup time, identify a bottleneck, and share an improvement proposal.', 'INTERMEDIATE', 175, 35, 'Infrastructure|DevOps'),
    ('Create an Operational Runbook', 'Document how to diagnose and recover from a common application failure.', 'ADVANCED', 300, 60, 'Infrastructure|DevOps'),
    ('Review Service Observability', 'Identify gaps in logs, metrics, and alerts for an application workflow.', 'ADVANCED', 350, 70, 'Infrastructure|DevOps'),
    ('Practice an Incident Retrospective', 'Facilitate a blameless retrospective for a simulated incident and record action items.', 'ADVANCED', 250, 50, 'Infrastructure|DevOps'),
    ('Model a New Database Relationship', 'Design and document a relationship between two entities with appropriate constraints.', 'BEGINNER', 50, 10, 'Data|Backend'),
    ('Write a Safe Schema Migration', 'Add a forward-only schema migration and verify it on a disposable database.', 'BEGINNER', 75, 15, 'Data|Backend'),
    ('Create a Database Index', 'Identify a query that benefits from an index and compare execution plans.', 'BEGINNER', 100, 20, 'Data|Backend'),
    ('Audit Data Validation Rules', 'Review validation across an API and database and propose consistent constraints.', 'INTERMEDIATE', 200, 40, 'Data|Backend'),
    ('Build a Data Import Preview', 'Create a preview that validates sample rows before an import is applied.', 'INTERMEDIATE', 125, 25, 'Data|Backend'),
    ('Investigate Duplicate Records', 'Identify a source of duplicate records and propose a prevention strategy.', 'INTERMEDIATE', 150, 30, 'Data|Backend'),
    ('Document Data Ownership', 'Map where key records originate, who owns them, and how they are updated.', 'INTERMEDIATE', 175, 35, 'Data|Backend'),
    ('Create an Aggregation Query', 'Write a query that summarizes useful data and test its edge cases.', 'ADVANCED', 300, 60, 'Data|Backend'),
    ('Review Database Backup Recovery', 'Document a backup restoration procedure and practice it in a safe environment.', 'ADVANCED', 350, 70, 'Data|Backend'),
    ('Improve a Reporting Query', 'Make a reporting query easier to understand or faster and compare the results.', 'ADVANCED', 250, 50, 'Data|Backend'),
    ('Evaluate an AI Assistant Workflow', 'Try an AI assistant on a bounded task and document where human review was needed.', 'BEGINNER', 50, 10, 'AI|Knowledge Sharing'),
    ('Write an Effective AI Prompt', 'Develop and compare prompts for a task using clear evaluation criteria.', 'BEGINNER', 75, 15, 'AI|Knowledge Sharing'),
    ('Create an AI Output Review Checklist', 'Write a checklist for reviewing accuracy, privacy, and usefulness of generated output.', 'BEGINNER', 100, 20, 'AI|Knowledge Sharing'),
    ('Compare Search Approaches', 'Compare keyword and semantic search on a small documented set of examples.', 'INTERMEDIATE', 200, 40, 'AI|Knowledge Sharing'),
    ('Build a Small Retrieval Prototype', 'Create a small retrieval prototype using approved sample documents and report its limits.', 'INTERMEDIATE', 125, 25, 'AI|Knowledge Sharing'),
    ('Assess AI Data Privacy', 'Map the data used in an AI workflow and identify appropriate handling controls.', 'INTERMEDIATE', 150, 30, 'AI|Knowledge Sharing'),
    ('Test AI Response Consistency', 'Evaluate repeated responses against a short rubric and summarize the variation.', 'INTERMEDIATE', 175, 35, 'AI|Knowledge Sharing'),
    ('Design an AI Feedback Loop', 'Propose how users can flag and improve unhelpful AI-generated responses.', 'ADVANCED', 300, 60, 'AI|Knowledge Sharing'),
    ('Share an AI Learning Demonstration', 'Demonstrate a practical AI technique and discuss its limitations with colleagues.', 'ADVANCED', 350, 70, 'AI|Knowledge Sharing'),
    ('Investigate AI Evaluation Metrics', 'Compare useful evaluation metrics for an AI feature and recommend a small test set.', 'ADVANCED', 250, 50, 'AI|Knowledge Sharing'),
    ('Facilitate a Team Planning Session', 'Lead a planning conversation that ends with owners, priorities, and next steps.', 'BEGINNER', 50, 10, 'Leadership|Communication'),
    ('Practice Giving Actionable Feedback', 'Give constructive feedback using a specific example and invite a response.', 'BEGINNER', 75, 15, 'Leadership|Communication'),
    ('Run a Decision-Making Workshop', 'Guide a group through options, tradeoffs, and a documented decision.', 'BEGINNER', 100, 20, 'Leadership|Communication'),
    ('Create a Team Working Agreement', 'Collaborate on expectations for communication, meetings, and shared responsibilities.', 'INTERMEDIATE', 200, 40, 'Leadership|Communication'),
    ('Lead a Project Kickoff', 'Prepare and facilitate a kickoff covering the goal, scope, risks, and stakeholders.', 'INTERMEDIATE', 125, 25, 'Leadership|Communication'),
    ('Write a Project Status Update', 'Communicate progress, blockers, and next steps in a concise update.', 'INTERMEDIATE', 150, 30, 'Leadership|Communication'),
    ('Facilitate a Retrospective', 'Lead a retrospective and follow up on at least one agreed improvement.', 'INTERMEDIATE', 175, 35, 'Leadership|Communication'),
    ('Develop a Stakeholder Map', 'Identify project stakeholders, their interests, and a communication approach.', 'ADVANCED', 300, 60, 'Leadership|Communication'),
    ('Practice Delegating Work', 'Delegate a bounded task with clear context, ownership, and a follow-up plan.', 'ADVANCED', 350, 70, 'Leadership|Communication'),
    ('Resolve a Team Dependency', 'Coordinate across teams to clarify a dependency and agree on the next action.', 'ADVANCED', 250, 50, 'Leadership|Communication'),
    ('Schedule a Mentor Conversation', 'Meet with a mentor to discuss one specific development goal and next steps.', 'BEGINNER', 50, 10, 'Mentorship|Career Development'),
    ('Mentor a New Team Member', 'Help a new colleague complete a small task and share helpful resources.', 'BEGINNER', 75, 15, 'Mentorship|Career Development'),
    ('Create a Skills Inventory', 'List current strengths and growth areas, with examples and a learning priority.', 'BEGINNER', 100, 20, 'Mentorship|Career Development'),
    ('Shadow a Colleague for a Day', 'Observe a colleague?s workflow and share two useful insights.', 'INTERMEDIATE', 200, 40, 'Mentorship|Career Development'),
    ('Prepare a Career Growth Conversation', 'Outline goals and questions for a development conversation with a manager.', 'INTERMEDIATE', 125, 25, 'Mentorship|Career Development'),
    ('Practice a Technical Interview', 'Complete a practice interview and identify specific areas to improve.', 'INTERMEDIATE', 150, 30, 'Mentorship|Career Development'),
    ('Create a Learning Roadmap', 'Build a realistic learning plan with milestones and resources for a chosen skill.', 'INTERMEDIATE', 175, 35, 'Mentorship|Career Development'),
    ('Review a Peer Portfolio', 'Offer specific, constructive feedback on a colleague?s portfolio or work samples.', 'ADVANCED', 300, 60, 'Mentorship|Career Development'),
    ('Share a Career Lesson', 'Write or present a lesson from a professional experience and invite discussion.', 'ADVANCED', 350, 70, 'Mentorship|Career Development'),
    ('Set a Thirty-Day Learning Goal', 'Choose a measurable learning goal and review progress after thirty days.', 'ADVANCED', 250, 50, 'Mentorship|Career Development'),
    ('Host a Pair Programming Session', 'Pair with a colleague on a bounded task and reflect on what you learned.', 'BEGINNER', 50, 10, 'Collaboration|Knowledge Sharing'),
    ('Write a Team Knowledge Article', 'Document a recurring question or process so others can find the answer.', 'BEGINNER', 75, 15, 'Collaboration|Knowledge Sharing'),
    ('Give a Lightning Talk', 'Present a five-minute learning or project update and answer questions.', 'BEGINNER', 100, 20, 'Collaboration|Knowledge Sharing'),
    ('Review a Pull Request Thoughtfully', 'Give actionable feedback that addresses correctness, readability, and maintainability.', 'INTERMEDIATE', 200, 40, 'Collaboration|Knowledge Sharing'),
    ('Create a Project Glossary', 'Collect and define important project terms with input from the team.', 'INTERMEDIATE', 125, 25, 'Collaboration|Knowledge Sharing'),
    ('Interview a Partner Team', 'Learn how a partner team works and share opportunities for collaboration.', 'INTERMEDIATE', 150, 30, 'Collaboration|Knowledge Sharing'),
    ('Improve an Onboarding Document', 'Update a confusing onboarding step and validate it with another person.', 'INTERMEDIATE', 175, 35, 'Collaboration|Knowledge Sharing'),
    ('Organize a Peer Learning Circle', 'Gather colleagues to discuss a shared topic and record useful resources.', 'ADVANCED', 300, 60, 'Collaboration|Knowledge Sharing'),
    ('Document a Technical Decision', 'Write a concise decision record describing context, options, and consequences.', 'ADVANCED', 350, 70, 'Collaboration|Knowledge Sharing'),
    ('Share a Reusable Team Resource', 'Create and share a template, checklist, or example that solves a recurring problem.', 'ADVANCED', 250, 50, 'Collaboration|Knowledge Sharing'),
    ('Create a Test Plan', 'Write a focused test plan covering normal behavior, edge cases, and failures.', 'BEGINNER', 50, 10, 'Quality|Security'),
    ('Investigate a Reported Defect', 'Reproduce a defect, identify the cause, and document a verified fix.', 'BEGINNER', 75, 15, 'Quality|Security'),
    ('Add an Accessibility Regression Check', 'Add a repeatable check for an accessibility issue and explain its limitations.', 'BEGINNER', 100, 20, 'Quality|Security'),
    ('Review Input Handling', 'Identify how an application validates and handles untrusted input.', 'INTERMEDIATE', 200, 40, 'Quality|Security'),
    ('Map Sensitive Application Data', 'Identify sensitive data used by a workflow and where it is stored or logged.', 'INTERMEDIATE', 125, 25, 'Quality|Security'),
    ('Create a Dependency Review Checklist', 'Document how the team evaluates dependency updates and known vulnerabilities.', 'INTERMEDIATE', 150, 30, 'Quality|Security'),
    ('Improve an Error Recovery Experience', 'Make a failure state easier for a user to understand and recover from.', 'INTERMEDIATE', 175, 35, 'Quality|Security'),
    ('Test a Failure and Retry Scenario', 'Verify how a workflow behaves when a request fails and the user retries.', 'ADVANCED', 300, 60, 'Quality|Security'),
    ('Run a Cross-Browser UI Check', 'Test a key workflow in multiple browsers and document any differences.', 'ADVANCED', 350, 70, 'Quality|Security'),
    ('Perform a Lightweight Threat Review', 'Identify assets, entry points, and practical mitigations for a small feature.', 'ADVANCED', 250, 50, 'Quality|Security');

INSERT INTO labels (name)
SELECT DISTINCT trim(label_name)
FROM seed_missions s CROSS JOIN LATERAL unnest(string_to_array(s.label_names, '|')) AS label_name
ON CONFLICT (name) DO NOTHING;

INSERT INTO missions (title, description, difficulty, miles_reward, tickets_reward, status)
SELECT s.title, s.description, s.difficulty, s.miles_reward, s.tickets_reward, 'PUBLISHED'
FROM seed_missions s
WHERE NOT EXISTS (SELECT 1 FROM missions m WHERE m.title = s.title);

INSERT INTO mission_labels (mission_id, label_id)
SELECT m.id, l.id
FROM seed_missions s
JOIN missions m ON m.title = s.title
CROSS JOIN LATERAL unnest(string_to_array(s.label_names, '|')) AS label_name
JOIN labels l ON l.name = trim(label_name)
ON CONFLICT (mission_id, label_id) DO NOTHING;

COMMIT;
