CREATE TABLE Members (
    member_ID SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(10) NOT NULL,
    phone VARCHAR(20),
    email_address VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE Trainers (
    trainer_ID SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    email_address VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE Admins (
    admin_ID SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    email_address VARCHAR(255) UNIQUE NOT NULL
);

CREATE TABLE HealthMetrics (
    metric_ID SERIAL PRIMARY KEY,
    member_ID INT NOT NULL,
    date_recorded DATE NOT NULL,
    weight DECIMAL(5,2),
    body_fat_percent DECIMAL(5,2),
    heart_rate INT, 
    height DECIMAL(5,2),
    FOREIGN KEY (member_ID) REFERENCES Members(member_ID)
);

CREATE TABLE Rooms (
    room_ID SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    capacity INT NOT NULL
);

CREATE TABLE PersonalTrainingSessions (
    session_ID SERIAL PRIMARY KEY,
    member_ID INT NOT NULL,
    trainer_ID INT NOT NULL,
    room_ID INT NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    status VARCHAR(20) DEFAULT 'Scheduled' CHECK (status IN ('Scheduled', 'Completed', 'Cancelled')),
    FOREIGN KEY (member_ID) REFERENCES Members(member_ID),
    FOREIGN KEY (trainer_ID) REFERENCES Trainers(trainer_ID),
    FOREIGN KEY (room_ID) REFERENCES Rooms(room_ID),
    CHECK (end_time > start_time)
);

CREATE TABLE GroupFitnessClasses (
    class_ID SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    trainer_ID INT NOT NULL,
    room_ID INT NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INT NOT NULL,
    FOREIGN KEY (trainer_ID) REFERENCES Trainers(trainer_ID),
    FOREIGN KEY (room_ID) REFERENCES Rooms(room_ID),
    CHECK (end_time > start_time)
);

CREATE TABLE FitnessGoals (
    goal_ID SERIAL PRIMARY KEY,
    member_ID INT NOT NULL,
    category VARCHAR(100) NOT NULL,
    target DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (member_ID) REFERENCES Members(member_ID)
);

CREATE OR REPLACE VIEW MemberDashboardView AS SELECT 
    m.member_ID,
    m.name,
    m.email_address,
    m.phone,
    hm.date_recorded AS last_metric_date,
    hm.weight,
    hm.body_fat_percent,
    hm.heart_rate,
    hm.height,
    (SELECT COUNT(*) 
        FROM PersonalTrainingSessions pts 
        WHERE pts.member_ID = m.member_ID 
        AND pts.date >= CURRENT_DATE 
        AND pts.status = 'Scheduled') AS upcoming_sessions,
    (SELECT COUNT(*) 
        FROM FitnessGoals fg 
        WHERE fg.member_ID = m.member_ID) AS active_goals
        FROM Members m
        LEFT JOIN HealthMetrics hm ON m.member_ID = hm.member_ID
        WHERE hm.date_recorded = (
        SELECT MAX(date_recorded) 
        FROM HealthMetrics 
        WHERE member_ID = m.member_ID
    )
OR hm.date_recorded IS NULL;

CREATE OR REPLACE FUNCTION check_room_conflict_session()
RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM PersonalTrainingSessions
        WHERE room_ID = NEW.room_ID
        AND date = NEW.date
        AND status != 'Cancelled'
        AND (
            (NEW.start_time >= start_time AND NEW.start_time < end_time) OR
            (NEW.end_time > start_time AND NEW.end_time <= end_time) OR
            (NEW.start_time <= start_time AND NEW.end_time >= end_time)
        )
        AND session_ID != NEW.session_ID
    ) THEN
        RAISE EXCEPTION 'Room % is currently booked', NEW.room_ID;
    END IF;

    IF EXISTS (
        SELECT 1 FROM GroupFitnessClasses
        WHERE room_ID = NEW.room_ID
        AND date = NEW.date
        AND (
            (NEW.start_time >= start_time AND NEW.start_time < end_time) OR
            (NEW.end_time > start_time AND NEW.end_time <= end_time) OR
            (NEW.start_time <= start_time AND NEW.end_time >= end_time)
        )
    ) THEN
        RAISE EXCEPTION 'Room % is currently booked', NEW.room_ID;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION check_room_conflict_class()
RETURNS TRIGGER AS $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM PersonalTrainingSessions
        WHERE room_ID = NEW.room_ID
        AND date = NEW.date
        AND status != 'Cancelled'
        AND (
            (NEW.start_time >= start_time AND NEW.start_time < end_time) OR
            (NEW.end_time > start_time AND NEW.end_time <= end_time) OR
            (NEW.start_time <= start_time AND NEW.end_time >= end_time)
        )
    ) THEN
        RAISE EXCEPTION 'Room % is currently booked', NEW.room_ID;
    END IF;

    IF EXISTS (
        SELECT 1 FROM GroupFitnessClasses
        WHERE room_ID = NEW.room_ID
        AND date = NEW.date
        AND (
            (NEW.start_time >= start_time AND NEW.start_time < end_time) OR
            (NEW.end_time > start_time AND NEW.end_time <= end_time) OR
            (NEW.start_time <= start_time AND NEW.end_time >= end_time)
        )
        AND class_ID != NEW.class_ID
    ) THEN
        RAISE EXCEPTION 'Room % is currently booked', NEW.room_ID;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER prevent_session_room_conflict
BEFORE INSERT OR UPDATE ON PersonalTrainingSessions
FOR EACH ROW
EXECUTE FUNCTION check_room_conflict_session();

CREATE TRIGGER prevent_class_room_conflict
BEFORE INSERT OR UPDATE ON GroupFitnessClasses
FOR EACH ROW
EXECUTE FUNCTION check_room_conflict_class();

CREATE INDEX member_email_index ON Members(email_address);
CREATE INDEX session_date_index ON PersonalTrainingSessions(date);
CREATE INDEX class_date_index ON GroupFitnessClasses(date);