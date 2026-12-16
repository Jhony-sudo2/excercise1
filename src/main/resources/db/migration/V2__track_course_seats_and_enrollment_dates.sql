ALTER TABLE courses
    ADD COLUMN available_seats INTEGER NOT NULL DEFAULT 0;

UPDATE courses
SET available_seats = capacity - (
    SELECT COUNT(*)
    FROM enrollments
    WHERE enrollments.course_id = courses.id
);

ALTER TABLE courses
    ADD CONSTRAINT chk_courses_available_seats
    CHECK (available_seats >= 0 AND available_seats <= capacity);

ALTER TABLE enrollments
    ADD COLUMN assigned_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE INDEX idx_enrollments_course_assigned_at
    ON enrollments(course_id, assigned_at);
