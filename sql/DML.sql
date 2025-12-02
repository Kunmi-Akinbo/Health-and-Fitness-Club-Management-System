INSERT INTO Members (name, email_address, password, date_of_birth, gender, phone) VALUES
('Kunmi Akinbo', 'kunmiakinbo@gmail.com', 'drowsapp', '2005-10-24', 'Male', '1234567890'),
('Eden Hazard', 'edenhazard@gmail.com', 'zard10', '1991-01-07', 'Male', '1017101710'),
('Tyla', 'tyla@gmail.com', 'water', '2002-01-30', 'Female', '0987654321'),
('Jermaine Cole', 'jcole@gmail.com', 'falloff', '1985-01-28', 'Male', '5678901234'),
('Paige Hurd', 'paigehurd@gmail.com', 'chris', '1992-07-20', 'Female', '3456789012');

INSERT INTO Trainers (name, email_address, password) VALUES
('Michael Neil', 'michaelneil@gmail.com', 'pinball'),
('Samantha Garcia', 'samgarcia@gmail.com', 'dalu'),
('Sola Olawole', 'solaolawole@gmail.com', 'caesar');

INSERT INTO Admins (name, email_address, password) VALUES
('Daniel Ford', 'danielford@gmail.com', 'focus'),
('Charles Vanier', 'charlesvanier@gmail,com', 'blair'),
('Nikolai Ivanov', 'nickivanov@gmail.com', 'navy blue');

INSERT INTO Rooms (name, capacity) VALUES
('Room 1', 100),
('Room 2', 20),
('Room 3', 55),
('Room 4', 70),
('Room 5', 10);

INSERT INTO FitnessGoals (member_ID, category, target) VALUES
(1, 'body_fat_reduction', 12.00),
(2, 'weight_loss', 160.00),
(3, 'muscle_gain', 70.00),
(4, 'muscle_gain', 90.00),
(5, 'muscle_gain', 75.00);

INSERT INTO HealthMetrics (member_ID, date_recorded, height, weight, heart_rate, body_fat_percent) VALUES
(2, '2025-11-18', 175.00, 180.00, 80, 24.00),
(1, '2025-11-25', 172.00, 135.00, 75, 18.00),
(3, '2025-06-07', 160.00, 120.00, 70, 20.00);

INSERT INTO PersonalTrainingSessions (member_ID, trainer_ID, room_ID, date, start_time, end_time, status) VALUES
(3, 3, 1, '2025-01-30', '12:00:00', '13:00:00', 'Completed'),
(5, 2, 2, '2025-12-02', '09:00:00', '10:00:00', 'Scheduled'),
(2, 1, 3, '2025-10-10', '20:00:00', '21:00:00', 'Cancelled');

INSERT INTO GroupFitnessClasses (name, trainer_ID, room_ID, date, start_time, end_time, capacity) VALUES
('Yoga', 2, 1, '2025-09-06', '07:00:00', '08:00:00', 60),
('Pilates', 2, 5, '2025-02-26', '16:00:00', '17:00:00', 10),
('Endurance Training', 1, 2, '2025-11-27', '08:00:00', '09:00:00', 15);


