DROP TABLE IF EXISTS Application_Review CASCADE;
DROP TABLE IF EXISTS Pet_Care CASCADE;
DROP TABLE IF EXISTS Appointment CASCADE;
DROP TABLE IF EXISTS Application CASCADE;
DROP TABLE IF EXISTS Pet CASCADE;
DROP TABLE IF EXISTS Employee CASCADE;
DROP TABLE IF EXISTS Adopter CASCADE;
DROP TABLE IF EXISTS Shelter CASCADE;

-- shelter
CREATE TABLE Shelter (
    shelter_id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    address TEXT NOT NULL UNIQUE,
    phone TEXT NOT NULL UNIQUE
);

-- adopter
CREATE TABLE Adopter (
    adopter_id SERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    phone TEXT NOT NULL,
    CHECK (email LIKE '%_@__%.__%')
);

-- shelter to employee 1 : n
CREATE TABLE Employee (
    employee_id SERIAL PRIMARY KEY,
    shelter_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    role TEXT NOT NULL,
    phone TEXT NOT NULL UNIQUE,
    CHECK (role IN ('Administrator', 'Staff', 'Volunteer', 'Veterinarian', 'Caregiver')),
    FOREIGN KEY (shelter_id) REFERENCES Shelter(shelter_id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- shelter to pet 1 : n
CREATE TABLE Pet (
    pet_id SERIAL PRIMARY KEY,
    shelter_id INTEGER NOT NULL,
    name TEXT NOT NULL,
    species TEXT NOT NULL,
    breed TEXT NOT NULL DEFAULT 'Mixed',
    age INTEGER NOT NULL,
    gender TEXT NOT NULL,
    personality TEXT,
    availability TEXT NOT NULL DEFAULT 'Available',
    CHECK (age >= 0),
    CHECK (gender IN ('Male', 'Female', 'Unknown')),
    CHECK (availability IN ('Available', 'Pending', 'In Foster', 'Adopted', 'Unavailable')),
    FOREIGN KEY (shelter_id) REFERENCES Shelter(shelter_id) ON DELETE RESTRICT ON UPDATE CASCADE
);

-- adopter to application 1 : n, pet to application 1 : n
CREATE TABLE Application (
    application_id SERIAL PRIMARY KEY,
    adopter_id INTEGER NOT NULL,
    pet_id INTEGER NOT NULL,
    application_date DATE NOT NULL DEFAULT CURRENT_DATE,
    status TEXT NOT NULL DEFAULT 'Pending',
    CHECK (status IN ('Pending', 'Under Review', 'Approved', 'Rejected', 'Withdrawn')),
    UNIQUE (adopter_id, pet_id, application_date),
    FOREIGN KEY (adopter_id) REFERENCES Adopter(adopter_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (pet_id) REFERENCES Pet(pet_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- adopter to appointment 1 : n, pet to appointment 1 : n, shelter to appointment 1 : n
CREATE TABLE Appointment (
    appointment_id SERIAL PRIMARY KEY,
    adopter_id INTEGER NOT NULL,
    pet_id INTEGER NOT NULL,
    shelter_id INTEGER NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    UNIQUE (pet_id, appointment_date, appointment_time),
    UNIQUE (adopter_id, appointment_date, appointment_time),
    FOREIGN KEY (adopter_id) REFERENCES Adopter(adopter_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (pet_id) REFERENCES Pet(pet_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (shelter_id) REFERENCES Shelter(shelter_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- employee to pet n : n
CREATE TABLE Pet_Care (
    employee_id INTEGER NOT NULL,
    pet_id INTEGER NOT NULL,
    assigned_date DATE NOT NULL DEFAULT CURRENT_DATE,
    care_notes TEXT,
    PRIMARY KEY (employee_id, pet_id),
    FOREIGN KEY (employee_id) REFERENCES Employee(employee_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (pet_id) REFERENCES Pet(pet_id) ON DELETE CASCADE ON UPDATE CASCADE
);

-- employee to application n : n
CREATE TABLE Application_Review (
    employee_id INTEGER NOT NULL,
    application_id INTEGER NOT NULL,
    review_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    decision_notes TEXT,
    PRIMARY KEY (employee_id, application_id),
    FOREIGN KEY (employee_id) REFERENCES Employee(employee_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (application_id) REFERENCES Application(application_id) ON DELETE CASCADE ON UPDATE CASCADE
);