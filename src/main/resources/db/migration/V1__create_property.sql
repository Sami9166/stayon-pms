CREATE TABLE property (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(255),
    description TEXT,
    -- 문자열 저장 후 java enum으로 관리(ALTER TABLE을 할 필요 없이)
    -- HOTEL, MOTEL, PENSION 등으로 저장
    property_type VARCHAR(20) NOT NULL,
    cleaning_minutes INT NOT NULL DEFAULT 30,
    hold_minutes INT NOT NULL DEFAULT 10,
    penalty_rate DECIMAL(3, 2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL
);