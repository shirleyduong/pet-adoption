-- This data was synthetically generated with Gemini AI.
BEGIN;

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

-- shelter
INSERT INTO Shelter (name, address, phone) VALUES
('Riverside Humane Society', '6851 Van Buren Blvd, Riverside, CA 92509', '951-688-4340'),
('Inland Valley Pet Rescue', '1420 Market St, Riverside, CA 92501', '951-555-0192'),
('Citrus Belt Animal Sanctuary', '3900 Orange Grove Ave, Corona, CA 92882', '951-555-0244'),
('San Bernardino Paws & Claws', '820 E Highland Ave, San Bernardino, CA 92404', '909-555-0318'),
('Moreno Valley Animal Care Center', '14041 Elsworth St, Moreno Valley, CA 92553', '951-555-0477');

-- adopter
INSERT INTO Adopter (name, email, phone) VALUES
('Alice Nguyen', 'alice.nguyen@email.com', '951-201-4401'),
('Marcus Vance', 'mvance88@email.com', '951-201-4402'),
('Elena Rostova', 'elena.rostova@ucr.edu', '951-201-4403'),
('David Kim', 'dkim.riverside@email.com', '909-312-8804'),
('Sophia Patel', 'sophia.patel@email.com', '951-409-1125'),
('Liam O''Connor', 'liam.oconnor@email.com', '714-882-3306'),
('Chloe Morales', 'chloe.morales@email.com', '951-773-9907'),
('Noah Takahashi', 'noah.t@email.com', '909-554-2208'),
('Hannah Abbott', 'habbott@email.com', '951-662-1009'),
('Julian Brooks', 'jbrooks.ca@email.com', '951-881-7710'),
('Maya Lin', 'maya.lin@email.com', '626-445-6611'),
('Carlos Mendoza', 'cmendoza@email.com', '951-902-3412');

-- shelter to employee 1 : n
INSERT INTO Employee (shelter_id, name, role, phone) VALUES
(1, 'Sarah Jenkins', 'Administrator', '951-300-1001'),
(1, 'Dr. Kevin Park', 'Veterinarian', '951-300-1002'),
(1, 'Mateo Silva', 'Staff', '951-300-1003'),
(1, 'Priya Sharma', 'Volunteer', '951-300-1004'),
(2, 'Brian Holloway', 'Administrator', '951-300-2001'),
(2, 'Samantha Cruz', 'Caregiver', '951-300-2002'),
(2, 'Tyler Benson', 'Staff', '951-300-2003'),
(3, 'Grace Ho', 'Administrator', '951-300-3001'),
(3, 'Dr. Aris Thorne', 'Veterinarian', '951-300-3002'),
(3, 'Lucas Weber', 'Volunteer', '951-300-3003'),
(4, 'Diana Prince', 'Administrator', '909-300-4001'),
(4, 'Jordan Hayes', 'Staff', '909-300-4002'),
(4, 'Mei-Ling Zhou', 'Caregiver', '909-300-4003'),
(5, 'Victor Stone', 'Administrator', '951-300-5001'),
(5, 'Rachel Green', 'Staff', '951-300-5002');

-- shelter to pet 1 : n
INSERT INTO Pet (shelter_id, name, species, breed, age, gender, personality, availability) VALUES
(1, 'Buster', 'Dog', 'Golden Retriever', 2, 'Male', 'Friendly, energetic, loves playing fetch', 'Available'),
(1, 'Luna', 'Cat', 'Siamese', 1, 'Female', 'Vocal, affectionate, enjoys sunny windowsills', 'Available'),
(1, 'Rocky', 'Dog', 'German Shepherd', 4, 'Male', 'Loyal, alert, knows basic obedience commands', 'Pending'),
(1, 'Mochi', 'Rabbit', 'Holland Lop', 1, 'Female', 'Gentle, curious, litter-box trained', 'Available'),
(1, 'Bella', 'Dog', 'Labrador Mix', 6, 'Female', 'Calm, great with kids and other dogs', 'Adopted'),
(2, 'Milo', 'Cat', 'Domestic Shorthair', 0, 'Male', 'Playful kitten, loves feather wands', 'Available'),
(2, 'Daisy', 'Dog', 'French Bulldog', 3, 'Female', 'Couch potato, snorts when happy, people-oriented', 'Available'),
(2, 'Cooper', 'Dog', 'Australian Shepherd', 2, 'Male', 'High energy, agile, needs an active yard', 'In Foster'),
(2, 'Cleo', 'Cat', 'Calico', 5, 'Female', 'Independent, quiet, prefers a calm home', 'Available'),
(3, 'Charlie', 'Dog', 'Beagle', 3, 'Male', 'Food-motivated, curious scent hound, friendly', 'Available'),
(3, 'Willow', 'Cat', 'Maine Coon', 4, 'Female', 'Fluffy gentle giant, chirps at birds', 'Available'),
(3, 'Max', 'Dog', 'Golden Retriever', 1, 'Male', 'Goofy puppy, eager to please, loves water', 'Available'),
(3, 'Kiwi', 'Bird', 'Green Cheek Conure', 2, 'Unknown', 'Social, mimics whistles, loves fruit treats', 'Unavailable'),
(4, 'Shadow', 'Dog', 'Husky Mix', 3, 'Male', 'Vocal, athletic, loves long runs', 'Available'),
(4, 'Nala', 'Cat', 'Siamese', 2, 'Female', 'Sweet lap cat, purrs loudly', 'Pending'),
(4, 'Oreo', 'Guinea Pig', 'American', 1, 'Male', 'Wheeks for bell peppers, gentle with handling', 'Available'),
(4, 'Sadie', 'Dog', 'Poodle Mix', 7, 'Female', 'Hypoallergenic coat, polite on leash, sweet', 'Available'),
(5, 'Simba', 'Cat', 'Orange Tabby', 2, 'Male', 'Outgoing, food lover, gets along with dogs', 'Available'),
(5, 'Zoe', 'Dog', 'Chihuahua Mix', 5, 'Female', 'Loyal companion, loves warm blankets', 'Available'),
(5, 'Duke', 'Dog', 'Boxer', 4, 'Male', 'Playful, protective, goofy grin', 'Adopted');

-- adopter to application 1 : n, pet to application 1 : n
INSERT INTO Application (adopter_id, pet_id, application_date, status) VALUES
(1, 1, '2026-02-01', 'Pending'),
(1, 2, '2026-02-02', 'Under Review'),
(2, 1, '2026-02-03', 'Under Review'),
(3, 3, '2026-01-25', 'Under Review'),
(4, 5, '2026-01-10', 'Approved'),
(5, 7, '2026-01-18', 'Rejected'),
(6, 7, '2026-02-04', 'Pending'),
(7, 8, '2026-02-05', 'Pending'),
(8, 10, '2026-01-12', 'Rejected'),
(9, 10, '2026-01-20', 'Withdrawn'),
(10, 12, '2026-02-06', 'Pending'),
(11, 14, '2026-02-07', 'Under Review'),
(12, 15, '2026-01-28', 'Approved'),
(2, 20, '2026-01-05', 'Approved');

-- adopter to appointment 1 : n, pet to appointment 1 : n, shelter to appointment 1 : n
INSERT INTO Appointment (adopter_id, pet_id, shelter_id, appointment_date, appointment_time) VALUES
(1, 1, 1, '2026-03-01', '10:00:00'),
(2, 1, 1, '2026-03-01', '14:00:00'),
(1, 2, 1, '2026-03-02', '11:30:00'),
(3, 4, 1, '2026-03-03', '15:00:00'),
(5, 6, 2, '2026-03-01', '10:30:00'),
(6, 7, 2, '2026-03-02', '13:00:00'),
(8, 10, 3, '2026-03-04', '09:30:00'),
(9, 11, 3, '2026-03-04', '11:00:00'),
(10, 12, 3, '2026-03-05', '16:00:00'),
(11, 14, 4, '2026-03-06', '12:00:00');

-- employee to pet n : n
INSERT INTO Pet_Care (employee_id, pet_id, assigned_date, care_notes) VALUES
(2, 1, '2026-01-15', 'Annual rabies & DHPP booster administered; healthy weight.'),
(3, 1, '2026-01-16', 'Daily 45-minute yard exercise and leash training.'),
(4, 2, '2026-01-18', 'Brushed coat and socialized in cat lounge.'),
(2, 3, '2026-01-20', 'Cleared dental checkup; ready for adoption.'),
(3, 4, '2026-01-22', 'Fresh timothy hay and enclosure sanitization.'),
(4, 5, '2026-01-05', 'Pre-adoption grooming and microchip verification.'),
(6, 6, '2026-01-25', 'Kitten socialization and wet food transition.'),
(6, 7, '2026-01-26', 'Cleaned facial folds; monitored breathing during play.'),
(7, 8, '2026-01-19', 'Coordinated foster supply kit and agility toys.'),
(7, 9, '2026-01-28', 'Quiet corner condo setup to reduce shelter stress.'),
(9, 10, '2026-01-14', 'Ear cleaning and heartworm prevention.'),
(10, 11, '2026-01-21', 'Detangled long fur; very cooperative.'),
(10, 12, '2026-01-29', 'Puppy socialization group and crate training.'),
(9, 13, '2026-02-01', 'Wing feather check and nutritional assessment.'),
(12, 14, '2026-01-30', 'Morning 3-mile run and undercoat deshedding.'),
(13, 15, '2026-01-24', 'Administered flea preventative.'),
(13, 17, '2026-02-02', 'Senior wellness check and soft bedding setup.'),
(15, 18, '2026-02-03', 'Interactive laser pointer play session.');

-- employee to application n : n
INSERT INTO Application_Review (employee_id, application_id, review_date, decision_notes) VALUES
(1, 2, '2026-02-03 09:15:00', 'Initial reference check passed; verifying landlord pet policy.'),
(3, 3, '2026-02-04 14:20:00', 'Applicant has a large fenced yard ideal for a Golden Retriever.'),
(1, 4, '2026-01-27 11:00:00', 'Conducting final home-visit review for German Shepherd placement.'),
(1, 5, '2026-01-12 16:45:00', 'Approved! Family had a great meet-and-greet with Bella.'),
(3, 5, '2026-01-12 16:00:00', 'Co-signed approval after verifying vet history.'),
(5, 6, '2026-01-19 10:30:00', 'Rejected: Apartment complex prohibits dogs over 15 lbs.'),
(8, 9, '2026-01-14 13:10:00', 'Rejected: Unfenced yard next to highway unsafe for scent hound.'),
(11, 12, '2026-02-08 15:00:00', 'Reviewing applicant experience with high-energy Nordic breeds.'),
(11, 13, '2026-01-30 10:00:00', 'Approved! Adopter prepared indoor catio and supplies.'),
(12, 13, '2026-01-29 17:30:00', 'Phone interview completed; strong match for Nala.'),
(14, 14, '2026-01-07 12:00:00', 'Approved! Experienced Boxer owner.');

COMMIT;
