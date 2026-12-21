CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE specialty (
                           id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                           name VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE users (
                       id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       firstname     VARCHAR(255) NOT NULL,
                       lastname      VARCHAR(255) NOT NULL,
                       email         VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       phone_number  VARCHAR(255),
                       role          VARCHAR(255) NOT NULL
);

CREATE TABLE doctor_profile (
                                id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                user_id             INTEGER       NOT NULL UNIQUE REFERENCES users (id),
                                specialty_id        INTEGER       NOT NULL REFERENCES specialty (id),
                                biography           VARCHAR(2000),
                                license_number      VARCHAR(255)  NOT NULL UNIQUE,
                                years_of_experience INTEGER,
                                clinic_address      VARCHAR(255)
);

CREATE TABLE slot (
                      id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      doctor_id INTEGER   NOT NULL REFERENCES doctor_profile (id),
                      start_at  TIMESTAMP NOT NULL,
                      end_at    TIMESTAMP NOT NULL,
                      CONSTRAINT uq_slot_doctor_start UNIQUE (doctor_id, start_at),
                      CONSTRAINT ck_slot_times CHECK (end_at > start_at)
);

CREATE TABLE appointment (
                             id                  INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                             patient_id          INTEGER      NOT NULL REFERENCES users (id),
                             slot_id             INTEGER      NOT NULL REFERENCES slot (id),
                             status              VARCHAR(255) NOT NULL,
                             created_at          TIMESTAMP    NOT NULL,
                             cancellation_reason VARCHAR(255),
                             cancelled_by        VARCHAR(255)
);

-- No double booking: only one active appointment per slot
CREATE UNIQUE INDEX uq_appointment_active_slot
    ON appointment (slot_id)
    WHERE status <> 'CANCELLED';

-- Specialties the app always needs
INSERT INTO specialty (name) VALUES
                                 ('Cardiology'),
                                 ('Dermatology'),
                                 ('Pediatrics'),
                                 ('General Medicine'),
                                 ('Gynecology'),
                                 ('Ophthalmology'),
                                 ('Dentistry');

-- ---------------------------------------------------------------------------
-- Demo data. Password of every demo account: 12345678
-- (hashes are generated with BCrypt by pgcrypto, Spring Security accepts them)
-- ---------------------------------------------------------------------------
INSERT INTO users (firstname, lastname, email, password_hash, phone_number, role) VALUES
                                                                                      ('Admin',   'MediBook', 'admin@demo.tn',   crypt('12345678', gen_salt('bf', 10)), NULL,       'ADMIN'),
                                                                                      ('Ahmed',   'Ben Ali',  'ahmed@demo.tn',   crypt('12345678', gen_salt('bf', 10)), '20000001', 'DOCTOR'),
                                                                                      ('Sarra',   'Trabelsi', 'sarra@demo.tn',   crypt('12345678', gen_salt('bf', 10)), '20000002', 'DOCTOR'),
                                                                                      ('Yasmine', 'Gharbi',   'yasmine@demo.tn', crypt('12345678', gen_salt('bf', 10)), '20000003', 'PATIENT'),
                                                                                      ('Mehdi',   'Jlassi',   'mehdi@demo.tn',   crypt('12345678', gen_salt('bf', 10)), '20000004', 'PATIENT');

-- Doctor profiles
INSERT INTO doctor_profile (user_id, specialty_id, biography, license_number, years_of_experience, clinic_address)
SELECT u.id, s.id, 'Demo doctor profile.', 'DEMO-001', 8, 'Monastir'
FROM users u, specialty s
WHERE u.email = 'ahmed@demo.tn' AND s.name = 'Cardiology';

INSERT INTO doctor_profile (user_id, specialty_id, biography, license_number, years_of_experience, clinic_address)
SELECT u.id, s.id, 'Demo doctor profile.', 'DEMO-002', 5, 'Sousse'
FROM users u, specialty s
WHERE u.email = 'sarra@demo.tn' AND s.name = 'Dermatology';

-- 30-minute slots from 09:00 to 11:30, for the next 14 days
INSERT INTO slot (doctor_id, start_at, end_at)
SELECT d.id,
       (CURRENT_DATE + days.day_offset) + TIME '09:00' + slots.n * INTERVAL '30 minutes',
       (CURRENT_DATE + days.day_offset) + TIME '09:30' + slots.n * INTERVAL '30 minutes'
FROM doctor_profile d
         CROSS JOIN generate_series(1, 14) AS days(day_offset)
         CROSS JOIN generate_series(0, 5) AS slots(n)
WHERE d.license_number IN ('DEMO-001', 'DEMO-002');