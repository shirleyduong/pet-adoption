CREATE INDEX idx_pet_search_criteria ON Pet (availability, species, breed, gender, age);
CREATE INDEX idx_pet_shelter_id ON Pet (shelter_id);
CREATE INDEX idx_application_pet_status ON Application (pet_id, status);
CREATE INDEX idx_application_adopter_id ON Application (adopter_id);
CREATE INDEX idx_appointment_adopter_date ON Appointment (adopter_id, appointment_date, appointment_time);
CREATE INDEX idx_appointment_shelter_date ON Appointment (shelter_id, appointment_date, appointment_time);
CREATE INDEX idx_employee_shelter_id ON Employee (shelter_id);
CREATE INDEX idx_pet_care_pet_id ON Pet_Care (pet_id);
CREATE INDEX idx_app_review_application_id ON Application_Review (application_id);