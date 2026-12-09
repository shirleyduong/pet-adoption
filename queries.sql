-- Q1: Multi-relation join across 6 tables
SELECT app.application_id, a.name AS adopter, p.name AS pet, s.name AS shelter,
       app.status, e.name AS reviewer, ar.decision_notes
FROM Application app
JOIN Adopter a ON app.adopter_id = a.adopter_id
JOIN Pet p ON app.pet_id = p.pet_id
JOIN Shelter s ON p.shelter_id = s.shelter_id
LEFT JOIN Application_Review ar ON app.application_id = ar.application_id
LEFT JOIN Employee e ON ar.employee_id = e.employee_id
ORDER BY app.application_id;

-- Q2: Aggregate query (COUNT, AVG, MIN, MAX)
SELECT s.shelter_id, s.name, COUNT(p.pet_id) AS total_pets,
       COUNT(CASE WHEN p.availability = 'Available' THEN 1 END) AS available,
       ROUND(AVG(p.age), 1) AS avg_age, MIN(p.age) AS min_age, MAX(p.age) AS max_age
FROM Shelter s LEFT JOIN Pet p ON s.shelter_id = p.shelter_id
GROUP BY s.shelter_id, s.name
ORDER BY total_pets DESC;

-- Q3: Correlated subquery (NOT EXISTS)
SELECT p.pet_id, p.name, p.species, p.breed, p.age, s.name AS shelter
FROM Pet p JOIN Shelter s ON p.shelter_id = s.shelter_id
WHERE p.availability = 'Available' AND NOT EXISTS (
    SELECT 1
    FROM Application a
    WHERE a.pet_id = p.pet_id AND a.status IN ('Pending', 'Under Review')
)
ORDER BY p.pet_id;

-- Q4: Condition across all related records (double NOT EXISTS)
SELECT s.shelter_id, s.name, COUNT(p.pet_id) AS total_pets
FROM Shelter s JOIN Pet p ON s.shelter_id = p.shelter_id
WHERE NOT EXISTS (
    SELECT 1
    FROM Pet p2
    WHERE p2.shelter_id = s.shelter_id AND p2.availability <> 'Available'
)
GROUP BY s.shelter_id, s.name
ORDER BY s.shelter_id;

-- Q5: Ranking shelters by adoption demand & approval rate
SELECT RANK() OVER (ORDER BY COUNT(app.application_id) DESC) AS rank,
       s.shelter_id, s.name,
       COUNT(app.application_id) AS total_apps,
       COUNT(CASE WHEN app.status = 'Approved' THEN 1 END) AS approved
FROM Shelter s
LEFT JOIN Pet p ON s.shelter_id = p.shelter_id
LEFT JOIN Application app ON p.pet_id = app.pet_id
GROUP BY s.shelter_id, s.name
ORDER BY rank, s.shelter_id;

-- Q6: Custom report across both M:N junction tables
SELECT e.employee_id, e.name, e.role, s.name AS shelter,
       COUNT(DISTINCT pc.pet_id) AS pets_cared_for,
       COUNT(DISTINCT ar.application_id) AS apps_reviewed
FROM Employee e JOIN Shelter s ON e.shelter_id = s.shelter_id
LEFT JOIN Pet_Care pc ON e.employee_id = pc.employee_id
LEFT JOIN Application_Review ar ON e.employee_id = ar.employee_id
GROUP BY e.employee_id, e.name, e.role, s.name
ORDER BY e.employee_id;
