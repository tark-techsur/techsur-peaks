INSERT INTO travelers (
    first_name,
    last_name,
    job_title,
    location,
    bio,
    total_miles,
    tickets_balance
)
VALUES
(
    'Matt',
    'Tark',
    'Senior Software Engineer',
    'Philadelphia, PA',
    'Accomplished senior software engineer with 10+ years of experience building scalable Spring Boot microservices and Angular-based applications.',
    2000,
    500
),
(
    'Louie',
    'Chen',
    'AI Engineer',
    'Washington, DC',
    'Accomplished AI Engineer with a passion for designing intelligent, scalable solutions that solve real-world challenges.',
    1800,
    300
);

INSERT INTO traveler_labels (traveler_id, label_id)
SELECT t.id, l.id
FROM travelers t
CROSS JOIN labels l
WHERE
    (t.first_name = 'Matt'
        AND t.last_name = 'Tark'
        AND l.name IN ('AI', 'API', 'Spring Boot', 'Mentorship'))
    OR
    (t.first_name = 'Louie'
        AND t.last_name = 'Chen'
        AND l.name IN ('AI', 'API', 'Mentorship'))