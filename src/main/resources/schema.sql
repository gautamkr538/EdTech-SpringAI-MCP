-- ================================================================
-- EDTECH MCP PLATFORM - DATABASE SCHEMA
-- ================================================================

-- Drop existing tables if they exist (for fresh setup)
DROP TABLE IF EXISTS assessments CASCADE;
DROP TABLE IF EXISTS enrollments CASCADE;
DROP TABLE IF EXISTS courses CASCADE;
DROP TABLE IF EXISTS students CASCADE;
DROP TABLE IF EXISTS doubts CASCADE;
DROP TABLE IF EXISTS doubt_resolutions CASCADE;

-- ================================================================
-- STUDENTS TABLE
-- ================================================================
CREATE TABLE students (
                          id BIGSERIAL PRIMARY KEY,
                          name VARCHAR(100) NOT NULL,
                          email VARCHAR(255) UNIQUE NOT NULL,
                          date_of_birth DATE NOT NULL,
                          phone_number VARCHAR(15),
                          address VARCHAR(200),
                          guardian_name VARCHAR(100),
                          previous_school VARCHAR(100),
                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                          CHECK (email ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Z|a-z]{2,}$'),
    CHECK (date_of_birth < CURRENT_DATE),
    CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'GRADUATED'))
);

-- Create indexes for students table
CREATE INDEX idx_student_email ON students(email);
CREATE INDEX idx_student_name ON students(name);
CREATE INDEX idx_student_status ON students(status);
CREATE INDEX idx_student_created_at ON students(created_at);

-- ================================================================
-- COURSES TABLE
-- ================================================================
CREATE TABLE courses (
                         id BIGSERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         description TEXT,
                         category VARCHAR(50) NOT NULL,
                         difficulty VARCHAR(20) NOT NULL,
                         duration_hours INTEGER NOT NULL,
                         max_students INTEGER,
                         enrolled_count INTEGER DEFAULT 0,
                         syllabus TEXT,
                         instructor_name VARCHAR(100),
                         status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                         created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Constraints
                         CHECK (duration_hours > 0),
                         CHECK (enrolled_count >= 0),
                         CHECK (max_students IS NULL OR max_students > 0),
                         CHECK (difficulty IN ('BEGINNER', 'INTERMEDIATE', 'ADVANCED')),
                         CHECK (category IN (
                                             'PROGRAMMING', 'DATA_SCIENCE', 'WEB_DEVELOPMENT',
                                             'MOBILE_DEVELOPMENT', 'DATABASE', 'CLOUD_COMPUTING',
                                             'CYBERSECURITY', 'MACHINE_LEARNING', 'DEVOPS', 'SOFTWARE_TESTING'
                             )),
                         CHECK (status IN ('ACTIVE', 'INACTIVE', 'UPCOMING', 'COMPLETED'))
);

-- Create indexes for courses table
CREATE INDEX idx_course_category ON courses(category);
CREATE INDEX idx_course_difficulty ON courses(difficulty);
CREATE INDEX idx_course_status ON courses(status);
CREATE INDEX idx_course_instructor ON courses(instructor_name);
CREATE INDEX idx_course_created_at ON courses(created_at);

-- ================================================================
-- ENROLLMENTS TABLE
-- ================================================================
CREATE TABLE enrollments (
                             id BIGSERIAL PRIMARY KEY,
                             student_id BIGINT NOT NULL,
                             course_id BIGINT NOT NULL,
                             status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                             start_date DATE NOT NULL,
                             expected_end_date DATE,
                             progress_percentage INTEGER DEFAULT 0,
                             enrolled_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             completed_at TIMESTAMP,

    -- Foreign Keys
                             CONSTRAINT fk_enrollment_student
                                 FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                             CONSTRAINT fk_enrollment_course
                                 FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,

    -- Constraints
                             UNIQUE(student_id, course_id),
                             CHECK (progress_percentage >= 0 AND progress_percentage <= 100),
                             CHECK (expected_end_date IS NULL OR expected_end_date > start_date),
                             CHECK (completed_at IS NULL OR completed_at >= start_date),
                             CHECK (status IN ('ACTIVE', 'COMPLETED', 'DROPPED', 'PAUSED'))
);

-- Create indexes for enrollments table
CREATE INDEX idx_enrollment_student ON enrollments(student_id);
CREATE INDEX idx_enrollment_course ON enrollments(course_id);
CREATE INDEX idx_enrollment_status ON enrollments(status);
CREATE INDEX idx_enrollment_start_date ON enrollments(start_date);
CREATE INDEX idx_enrollment_student_status ON enrollments(student_id, status);

-- ================================================================
-- ASSESSMENTS TABLE
-- ================================================================
CREATE TABLE assessments (
                             id BIGSERIAL PRIMARY KEY,
                             student_id BIGINT NOT NULL,
                             course_id BIGINT NOT NULL,
                             enrollment_id BIGINT,
                             title VARCHAR(255) NOT NULL,
                             type VARCHAR(20) NOT NULL,
                             total_questions INTEGER NOT NULL,
                             correct_answers INTEGER,
                             score DECIMAL(5, 2),
                             feedback TEXT,
                             completed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Keys
                             CONSTRAINT fk_assessment_student
                                 FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                             CONSTRAINT fk_assessment_course
                                 FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
                             CONSTRAINT fk_assessment_enrollment
                                 FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE SET NULL,

    -- Constraints
                             CHECK (total_questions > 0),
                             CHECK (correct_answers IS NULL OR (correct_answers >= 0 AND correct_answers <= total_questions)),
                             CHECK (score IS NULL OR (score >= 0 AND score <= 100)),
                             CHECK (type IN ('QUIZ', 'TEST', 'ASSIGNMENT', 'PRACTICE', 'FINAL_EXAM'))
);

-- Create indexes for assessments table
CREATE INDEX idx_assessment_student ON assessments(student_id);
CREATE INDEX idx_assessment_course ON assessments(course_id);
CREATE INDEX idx_assessment_enrollment ON assessments(enrollment_id);
CREATE INDEX idx_assessment_type ON assessments(type);
CREATE INDEX idx_assessment_completed_at ON assessments(completed_at);
CREATE INDEX idx_assessment_student_course ON assessments(student_id, course_id);

-- ================================================================
-- DOUBTS TABLE (Doubt Resolution)
-- ================================================================
CREATE TABLE doubts (
                        id BIGSERIAL PRIMARY KEY,
                        student_id BIGINT NOT NULL,
                        course_id BIGINT NOT NULL,
                        enrollment_id BIGINT,
                        question TEXT NOT NULL,
                        category VARCHAR(100),
                        status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
                        priority VARCHAR(20) DEFAULT 'NORMAL',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        resolved_at TIMESTAMP,

    -- Foreign Keys
                        CONSTRAINT fk_doubt_student
                            FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                        CONSTRAINT fk_doubt_course
                            FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
                        CONSTRAINT fk_doubt_enrollment
                            FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE SET NULL,

    -- Constraints
                        CHECK (status IN ('OPEN', 'IN_PROGRESS', 'RESOLVED', 'CLOSED')),
                        CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT'))
);

-- Create indexes for doubts table
CREATE INDEX idx_doubt_student ON doubts(student_id);
CREATE INDEX idx_doubt_course ON doubts(course_id);
CREATE INDEX idx_doubt_status ON doubts(status);
CREATE INDEX idx_doubt_priority ON doubts(priority);
CREATE INDEX idx_doubt_created_at ON doubts(created_at);

-- ================================================================
-- DOUBT RESOLUTIONS TABLE
-- ================================================================
CREATE TABLE doubt_resolutions (
                                   id BIGSERIAL PRIMARY KEY,
                                   doubt_id BIGINT NOT NULL,
                                   answer TEXT NOT NULL,
                                   answered_by VARCHAR(100),
                                   helpful_votes INTEGER DEFAULT 0,
                                   created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Keys
                                   CONSTRAINT fk_resolution_doubt
                                       FOREIGN KEY (doubt_id) REFERENCES doubts(id) ON DELETE CASCADE,

    -- Constraints
                                   CHECK (helpful_votes >= 0)
);

-- Create indexes for doubt resolutions table
CREATE INDEX idx_resolution_doubt ON doubt_resolutions(doubt_id);
CREATE INDEX idx_resolution_created_at ON doubt_resolutions(created_at);

-- ================================================================
-- STUDENT PROGRESS TABLE (Optional - for tracking progress snapshots)
-- ================================================================
CREATE TABLE student_progress_snapshots (
                                            id BIGSERIAL PRIMARY KEY,
                                            student_id BIGINT NOT NULL,
                                            course_id BIGINT NOT NULL,
                                            enrollment_id BIGINT NOT NULL,
                                            progress_percentage INTEGER NOT NULL,
                                            lessons_completed INTEGER DEFAULT 0,
                                            total_lessons INTEGER DEFAULT 0,
                                            avg_assessment_score DECIMAL(5, 2),
                                            doubts_asked INTEGER DEFAULT 0,
                                            doubts_resolved INTEGER DEFAULT 0,
                                            time_spent_hours DECIMAL(10, 2) DEFAULT 0,
                                            captured_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- Foreign Keys
                                            CONSTRAINT fk_progress_student
                                                FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
                                            CONSTRAINT fk_progress_course
                                                FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
                                            CONSTRAINT fk_progress_enrollment
                                                FOREIGN KEY (enrollment_id) REFERENCES enrollments(id) ON DELETE CASCADE,

    -- Constraints
                                            CHECK (progress_percentage >= 0 AND progress_percentage <= 100),
                                            CHECK (lessons_completed >= 0),
                                            CHECK (total_lessons >= 0),
                                            CHECK (avg_assessment_score IS NULL OR (avg_assessment_score >= 0 AND avg_assessment_score <= 100))
);

-- Create indexes for student progress
CREATE INDEX idx_progress_student ON student_progress_snapshots(student_id);
CREATE INDEX idx_progress_enrollment ON student_progress_snapshots(enrollment_id);
CREATE INDEX idx_progress_captured_at ON student_progress_snapshots(captured_at);

-- ================================================================
-- LEARNING GOALS TABLE (Optional)
-- ================================================================
CREATE TABLE learning_goals (
                                id BIGSERIAL PRIMARY KEY,
                                student_id BIGINT NOT NULL,
                                goal_description TEXT NOT NULL,
                                target_date DATE NOT NULL,
                                status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                                progress_percentage INTEGER DEFAULT 0,
                                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                completed_at TIMESTAMP,

    -- Foreign Keys
                                CONSTRAINT fk_goal_student
                                    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,

    -- Constraints
                                CHECK (target_date > CURRENT_DATE),
                                CHECK (progress_percentage >= 0 AND progress_percentage <= 100),
                                CHECK (status IN ('ACTIVE', 'COMPLETED', 'ABANDONED', 'ON_HOLD')),
                                CHECK (completed_at IS NULL OR completed_at >= created_at)
);

-- Create indexes for learning goals
CREATE INDEX idx_goal_student ON learning_goals(student_id);
CREATE INDEX idx_goal_status ON learning_goals(status);
CREATE INDEX idx_goal_target_date ON learning_goals(target_date);

-- ================================================================
-- AUDIT TABLE (For tracking changes)
-- ================================================================
CREATE TABLE audit_logs (
                            id BIGSERIAL PRIMARY KEY,
                            entity_type VARCHAR(50) NOT NULL,
                            entity_id BIGINT NOT NULL,
                            action VARCHAR(50) NOT NULL,
                            changed_by VARCHAR(100),
                            changes TEXT,
                            created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for audit logs
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_action ON audit_logs(action);
CREATE INDEX idx_audit_created_at ON audit_logs(created_at);

-- ================================================================
-- SUMMARY STATISTICS
-- ================================================================
COMMENT ON TABLE students IS 'Stores student information and profile data';
COMMENT ON TABLE courses IS 'Stores course details and metadata';
COMMENT ON TABLE enrollments IS 'Tracks student enrollments in courses with progress';
COMMENT ON TABLE assessments IS 'Stores assessment attempts and scores';
COMMENT ON TABLE doubts IS 'Tracks student doubts and questions';
COMMENT ON TABLE doubt_resolutions IS 'Stores answers to student doubts';
COMMENT ON TABLE student_progress_snapshots IS 'Historical snapshots of student progress';
COMMENT ON TABLE learning_goals IS 'Tracks student learning goals';
COMMENT ON TABLE audit_logs IS 'Audit trail for system changes';

-- ================================================================
-- VIEWS FOR COMMON QUERIES
-- ================================================================

-- View: Student Enrollment Status
CREATE OR REPLACE VIEW v_student_enrollments_status AS
SELECT
    s.id as student_id,
    s.name as student_name,
    s.email,
    c.id as course_id,
    c.name as course_name,
    c.difficulty,
    e.status as enrollment_status,
    e.progress_percentage,
    e.start_date,
    e.expected_end_date
FROM students s
         JOIN enrollments e ON s.id = e.student_id
         JOIN courses c ON e.course_id = c.id
WHERE e.status = 'ACTIVE';

-- View: Course Statistics
CREATE OR REPLACE VIEW v_course_statistics AS
SELECT
    c.id,
    c.name,
    c.category,
    COUNT(DISTINCT e.student_id) as total_students,
    COUNT(DISTINCT CASE WHEN e.status = 'ACTIVE' THEN e.student_id END) as active_students,
    COUNT(DISTINCT CASE WHEN e.status = 'COMPLETED' THEN e.student_id END) as completed_students,
    AVG(e.progress_percentage) as avg_progress,
    c.created_at
FROM courses c
         LEFT JOIN enrollments e ON c.id = e.course_id
GROUP BY c.id, c.name, c.category, c.created_at;

-- View: Student Assessment Performance
CREATE OR REPLACE VIEW v_student_assessment_performance AS
SELECT
    s.id as student_id,
    s.name,
    COUNT(a.id) as total_assessments,
    AVG(a.score) as avg_score,
    MAX(a.score) as max_score,
    MIN(a.score) as min_score,
    COUNT(DISTINCT a.type) as assessment_types
FROM students s
         LEFT JOIN assessments a ON s.id = a.student_id
GROUP BY s.id, s.name;

-- ================================================================
-- SAMPLE DATA INSERTION (Optional - for testing)
-- ================================================================

-- Insert sample students
INSERT INTO students (name, email, date_of_birth, phone_number, status) VALUES
                                                                            ('John Doe', 'john.doe@example.com', '2005-03-15', '9876543210', 'ACTIVE'),
                                                                            ('Jane Smith', 'jane.smith@example.com', '2004-07-22', '9876543211', 'ACTIVE'),
                                                                            ('Bob Wilson', 'bob.wilson@example.com', '2006-01-10', '9876543212', 'ACTIVE');

-- Insert sample courses
INSERT INTO courses (name, description, category, difficulty, duration_hours, instructor_name, status) VALUES
                                                                                                           ('Python Basics', 'Learn Python programming fundamentals', 'PROGRAMMING', 'BEGINNER', 40, 'Dr. Smith', 'ACTIVE'),
                                                                                                           ('Advanced Java', 'Master advanced Java concepts', 'PROGRAMMING', 'ADVANCED', 60, 'Prof. Johnson', 'ACTIVE'),
                                                                                                           ('Data Science 101', 'Introduction to Data Science', 'DATA_SCIENCE', 'INTERMEDIATE', 50, 'Dr. Kumar', 'ACTIVE');

-- Insert sample enrollments
INSERT INTO enrollments (student_id, course_id, status, start_date, expected_end_date, progress_percentage) VALUES
                                                                                                                (1, 1, 'ACTIVE', CURRENT_DATE, CURRENT_DATE + INTERVAL '30 days', 45),
                                                                                                                (2, 1, 'ACTIVE', CURRENT_DATE, CURRENT_DATE + INTERVAL '30 days', 60),
                                                                                                                (3, 2, 'ACTIVE', CURRENT_DATE, CURRENT_DATE + INTERVAL '60 days', 30);

-- ================================================================
-- PERFORMANCE OPTIMIZATION
-- ================================================================

-- Analyze tables for query planning
ANALYZE students;
ANALYZE courses;
ANALYZE enrollments;
ANALYZE assessments;
ANALYZE doubts;
