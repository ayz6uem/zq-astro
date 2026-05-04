-- 天文观测系统数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    enabled BOOLEAN DEFAULT TRUE,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_username (username),
    INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 观测站表
CREATE TABLE IF NOT EXISTS observatory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    observer_id BIGINT NOT NULL,
    location JSON,
    bortle_class INT CHECK (bortle_class >= 1 AND bortle_class <= 9),
    equipment JSON,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_observer_id (observer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 设备表
CREATE TABLE IF NOT EXISTS equipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    observatory_id BIGINT NOT NULL,
    type ENUM('TELESCOPE', 'CAMERA', 'MOUNT', 'FILTER', 'GUIDER', 'OTHER') NOT NULL,
    brand VARCHAR(100),
    model VARCHAR(100),
    specification JSON,
    purchase_date DATE,
    status VARCHAR(50) DEFAULT 'ACTIVE',
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_observatory_id (observatory_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 观测会话表
CREATE TABLE IF NOT EXISTS observation_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    observatory_id BIGINT NOT NULL,
    date DATE NOT NULL,
    start_time TIME,
    end_time TIME,
    weather_condition ENUM('CLEAR', 'PARTLY_CLOUDY', 'HAZY'),
    seeing INT CHECK (seeing >= 1 AND seeing <= 5),
    transparency INT CHECK (transparency >= 1 AND transparency <= 5),
    temperature DOUBLE,
    humidity DOUBLE,
    wind_speed DOUBLE,
    moon_phase DOUBLE,
    moon_altitude DOUBLE,
    targets JSON,
    notes TEXT,
    images JSON,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_observatory_id (observatory_id),
    INDEX idx_date (date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 观测目标表
CREATE TABLE IF NOT EXISTS observation_target (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    object_name VARCHAR(100) NOT NULL,
    object_type ENUM('STAR', 'NEBULA', 'GALAXY', 'PLANET', 'MOON', 'COMET', 'ASTEROID', 'METEOR_SHOWER', 'DOUBLE_STAR', 'CLUSTER'),
    catalog_id VARCHAR(50),
    constellation VARCHAR(50),
    right_ascension DOUBLE,
    declination DOUBLE,
    magnitude DOUBLE,
    exposure_settings JSON,
    total_exposure_time DOUBLE,
    frames INT,
    result_image VARCHAR(255),
    notes TEXT,
    quality ENUM('EXCELLENT', 'GOOD', 'FAIR', 'POOR'),
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_session_id (session_id),
    INDEX idx_catalog_id (catalog_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 流星报告表
CREATE TABLE IF NOT EXISTS meteor_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT,
    reporter_id BIGINT NOT NULL,
    meteor_shower ENUM('PERSEIDS', 'LEONIDS', 'GEMINIDS', 'QUADRANTIDS', 'ETA_AQUARIIDS', 'SPORADIC', 'OTHER') NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    location JSON,
    direction JSON,
    estimated_magnitude DOUBLE,
    color ENUM('WHITE', 'YELLOW', 'GREEN', 'BLUE', 'RED', 'ORANGE', 'MULTI'),
    persistent_train ENUM('YES', 'NO'),
    duration_seconds DOUBLE,
    weather_condition ENUM('CLEAR', 'PARTLY_CLOUDY', 'HAZY'),
    count INT NOT NULL DEFAULT 0,
    notes TEXT,
    images JSON,
    status ENUM('PENDING_REVIEW', 'VERIFIED', 'REJECTED') DEFAULT 'PENDING_REVIEW',
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_reporter_id (reporter_id),
    INDEX idx_meteor_shower (meteor_shower),
    INDEX idx_start_time (start_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 天文事件表
CREATE TABLE IF NOT EXISTS celestial_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type ENUM('ECLIPSE', 'COMET_APPARITION', 'METEOR_SHOWER', 'PLANETARY_ALIGNMENT', 'LUNAR_OCCULTATION', 'NOVA') NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME,
    description TEXT,
    visibility VARCHAR(500),
    recommended_equipment VARCHAR(500),
    status ENUM('UPCOMING', 'ONGOING', 'COMPLETED') DEFAULT 'UPCOMING',
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_type (type),
    INDEX idx_start_time (start_time),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 观测报告表
CREATE TABLE IF NOT EXISTS observation_report (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT,
    title VARCHAR(200) NOT NULL,
    content TEXT,
    equipment_used JSON,
    conditions VARCHAR(500),
    highlights VARCHAR(500),
    submitted_at DATETIME,
    status ENUM('DRAFT', 'PUBLISHED') DEFAULT 'DRAFT',
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_session_id (session_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 天体目录表
CREATE TABLE IF NOT EXISTS celestial_object (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    common_name VARCHAR(100),
    type ENUM('STAR', 'NEBULA', 'GALAXY', 'PLANET', 'MOON', 'COMET', 'ASTEROID', 'METEOR_SHOWER', 'DOUBLE_STAR', 'CLUSTER'),
    catalog_id VARCHAR(50),
    constellation VARCHAR(50),
    right_ascension DOUBLE,
    declination DOUBLE,
    magnitude DOUBLE,
    description TEXT,
    created_by BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_by BIGINT,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0,
    INDEX idx_name (name),
    INDEX idx_catalog_id (catalog_id),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
