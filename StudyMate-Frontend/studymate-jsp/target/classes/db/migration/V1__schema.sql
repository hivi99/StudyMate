CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE user_preferences (
    user_id BIGINT PRIMARY KEY,
    purpose VARCHAR(50),
    daily_minutes INT,
    learning_style VARCHAR(50),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE techniques (
    id INT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(60) NOT NULL,
    description VARCHAR(255) NOT NULL,
    best_for VARCHAR(30)
);

CREATE TABLE technique_steps (
    id INT AUTO_INCREMENT PRIMARY KEY,
    technique_id INT NOT NULL,
    step_order TINYINT NOT NULL,
    title VARCHAR(80) NOT NULL,
    description VARCHAR(255) NOT NULL,
    minutes INT NULL,
    notes_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (technique_id, step_order),
    FOREIGN KEY (technique_id) REFERENCES techniques(id)
);

CREATE TABLE goals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    deadline DATE NOT NULL,
    daily_minutes INT NOT NULL,
    material_type ENUM('THEORY','PROBLEM','MEMORY','MIXED') NOT NULL,
    technique_id INT NOT NULL,
    status ENUM('ACTIVE','ARCHIVED') NOT NULL DEFAULT 'ACTIVE',
    created_on DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (technique_id) REFERENCES techniques(id),
    INDEX idx_goals_user_status (user_id, status)
);

CREATE TABLE topics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goal_id BIGINT NOT NULL,
    name VARCHAR(150) NOT NULL,
    position INT NOT NULL,
    UNIQUE (goal_id, name),
    FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE
);

CREATE TABLE study_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    goal_id BIGINT NOT NULL,
    topic_id BIGINT NOT NULL,
    technique_id INT NOT NULL,
    scheduled_date DATE NOT NULL,
    review_round TINYINT NOT NULL DEFAULT 1,
    planned_minutes INT NOT NULL,
    status ENUM('PENDING','COMPLETED') NOT NULL DEFAULT 'PENDING',
    completed_on DATE NULL,
    FOREIGN KEY (goal_id) REFERENCES goals(id) ON DELETE CASCADE,
    FOREIGN KEY (topic_id) REFERENCES topics(id) ON DELETE CASCADE,
    FOREIGN KEY (technique_id) REFERENCES techniques(id),
    INDEX idx_tasks_goal_date (goal_id, scheduled_date, status)
);

CREATE TABLE study_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    task_id BIGINT NULL,
    topic_name VARCHAR(150) NOT NULL,
    technique_id INT NOT NULL,
    minutes INT NOT NULL,
    rating TINYINT NOT NULL,
    notes TEXT,
    session_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (rating BETWEEN 1 AND 5),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (task_id) REFERENCES study_tasks(id) ON DELETE SET NULL,
    FOREIGN KEY (technique_id) REFERENCES techniques(id),
    INDEX idx_sessions_user_date (user_id, session_date)
);
