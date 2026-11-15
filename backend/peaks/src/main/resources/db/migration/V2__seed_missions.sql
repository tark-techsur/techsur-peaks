
INSERT INTO labels (name)
VALUES
    ('AI'),
    ('UI'),
    ('Backend'),
    ('API'),
    ('DevOps'),
    ('Infrastructure'),
    ('React'),
    ('Java'),
    ('Spring Boot'),
    ('Mentorship'),
    ('Leadership'),
    ('Collaboration'),
    ('Communication'),
    ('Knowledge Sharing'),
    ('Technical Leadership'),
    ('Career Development');

INSERT INTO missions
    (title, description, difficulty, miles_reward, tickets_reward, status)
VALUES
    (
        'Develop a React Dashboard',
        'Build a responsive dashboard using React and TypeScript.',
        'BEGINNER', 50, 10, 'PUBLISHED'
    ),
    (
        'Build a Spring Boot REST API',
        'Develop REST endpoints using Spring Boot and PostgreSQL.',
        'INTERMEDIATE', 150, 30, 'PUBLISHED'
    ),
    (
        'Implement AI-Powered Search',
        'Integrate semantic search using embeddings and vector search.',
        'ADVANCED', 300, 80, 'PUBLISHED'
    ),
    (
        'Host a Knowledge Sharing Session',
        'Prepare and deliver a technical or professional development presentation to fellow Travelers. Share resources and key takeaways.',
        'BEGINNER', 150, 30, 'PUBLISHED'
    ),
    (
        'Lead a Technical Design Discussion',
        'Facilitate a team discussion around a technical design or architectural decision. Document the proposed solutions and final recommendations.',
        'ADVANCED', 350, 70, 'PUBLISHED'
    ),
    (
        'Create a Personal Development Plan',
        'Identify three professional growth goals, outline actionable steps, and discuss the plan with a mentor or manager.',
        'BEGINNER', 100, 20, 'PUBLISHED'
    ),
    (
        'Complete a Professional Certification',
        'Earn a recognized professional certification relevant to your career goals and share what you learned with the team.',
        'ADVANCED', 450, 90, 'PUBLISHED'
    );


INSERT INTO mission_labels (mission_id, label_id)
SELECT m.id, l.id
FROM missions m
JOIN labels l ON
    (m.title = 'Develop a React Dashboard'
        AND l.name IN ('UI', 'React'))
    OR
    (m.title = 'Build a Spring Boot REST API'
        AND l.name IN ('Backend', 'API', 'Java', 'Spring Boot'))
    OR
    (m.title = 'Implement AI-Powered Search'
        AND l.name IN ('AI', 'Backend', 'API'))
    OR
    (m.title = 'Host a Knowledge Sharing Session'
        AND l.name IN ('Knowledge Sharing', 'Communication'))
    OR
    (m.title = 'Lead a Technical Design Discussion'
        AND l.name IN ('Technical Leadership', 'Leadership', 'Communication'))
    OR
    (m.title = 'Create a Personal Development Plan'
        AND l.name IN ('Career Development'))
    OR
    (m.title = 'Complete a Professional Certification'
        AND l.name IN ('Career Development'));

