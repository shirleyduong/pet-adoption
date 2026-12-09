-- This data was generated with Gemini AI.
-- This script generates a large-scale dataset for performance testing.
BEGIN;

-- 1. Clear existing data with cascade
TRUNCATE TABLE 
    Application_Review,
    Pet_Care,
    Appointment,
    Application,
    Pet,
    Employee,
    Adopter,
    Shelter
RESTART IDENTITY CASCADE;

-- 2. Shelters (10 total)
INSERT INTO Shelter (name, address, phone) VALUES
('Riverside Humane Society', '6851 Van Buren Blvd, Riverside, CA 92509', '951-688-4340'),
('Inland Valley Pet Rescue', '1420 Market St, Riverside, CA 92501', '951-555-0192'),
('Citrus Belt Animal Sanctuary', '3900 Orange Grove Ave, Corona, CA 92882', '951-555-0244'),
('San Bernardino Paws & Claws', '820 E Highland Ave, San Bernardino, CA 92404', '909-555-0318'),
('Moreno Valley Animal Care Center', '14041 Elsworth St, Moreno Valley, CA 92553', '951-555-0477'),
('Redlands Foothill Animal Haven', '512 Cajon St, Redlands, CA 92373', '909-555-0512'),
('Ontario Airport Pet Adoption Center', '2400 E Airport Dr, Ontario, CA 91761', '909-555-0688'),
('Temecula Valley Critter Rescue', '41885 Enterprise Cir N, Temecula, CA 92590', '951-555-0731'),
('Fontana Community Animal Shelter', '16850 Seville Ave, Fontana, CA 92335', '909-555-0849'),
('Palm Springs Desert Paws', '4575 E Mesquite Ave, Palm Springs, CA 92264', '760-555-0915');

-- 3. Adopters (10,000 rows)
INSERT INTO Adopter (name, email, phone)
SELECT 
    'Adopter ' || i,
    'user' || i || '@email.com',
    '951-555-' || LPAD(i::text, 4, '0')
FROM generate_series(1, 10000) AS i;

-- 4. Employees (50 rows, 5 per shelter)
INSERT INTO Employee (shelter_id, name, role, phone)
SELECT 
    ((i - 1) % 10) + 1,
    'Employee ' || i,
    CASE (i % 4) WHEN 0 THEN 'Administrator' WHEN 1 THEN 'Veterinarian' WHEN 2 THEN 'Staff' ELSE 'Volunteer' END,
    '909-300-' || LPAD(i::text, 4, '0')
FROM generate_series(1, 50) AS i;

-- 5. Pets (50,000 rows)
INSERT INTO Pet (shelter_id, name, species, breed, age, gender, personality, availability)
SELECT 
    ((i - 1) % 10) + 1,
    'Pet' || i,
    CASE (i % 3) WHEN 0 THEN 'Dog' WHEN 1 THEN 'Cat' ELSE 'Rabbit' END,
    CASE (i % 5) WHEN 0 THEN 'Golden Retriever' WHEN 1 THEN 'Siamese' WHEN 2 THEN 'German Shepherd' ELSE 'Mixed' END,
    (i % 12) + 1,
    CASE WHEN i % 2 = 0 THEN 'Male' ELSE 'Female' END,
    'Friendly personality description ' || i,
    CASE (i % 4) WHEN 0 THEN 'Available' WHEN 1 THEN 'Pending' WHEN 2 THEN 'Adopted' ELSE 'In Foster' END
FROM generate_series(1, 50000) AS i;

-- 6. Applications (500,000 rows - large enough to cause heavy seq scan delay)
INSERT INTO Application (adopter_id, pet_id, application_date, status)
SELECT 
    ((i * 7) % 10000) + 1,
    ((i * 13) % 50000) + 1,
    CURRENT_DATE - (i % 730),
    CASE (i % 4) WHEN 0 THEN 'Pending' WHEN 1 THEN 'Under Review' WHEN 2 THEN 'Approved' ELSE 'Rejected' END
FROM generate_series(1, 500000) AS i;

-- 7. Application Reviews (100,000 rows)
INSERT INTO Application_Review (employee_id, application_id, review_date, decision_notes)
SELECT 
    ((i - 1) % 50) + 1,
    i,
    NOW() - ((i % 365) || ' days')::interval,
    'Review notes for application ' || i
FROM generate_series(1, 100000) AS i;

COMMIT;
