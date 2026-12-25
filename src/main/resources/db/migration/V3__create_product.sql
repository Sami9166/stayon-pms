CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    room_type_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    product_type VARCHAR(20) NOT NULL,
    price_weekday INT NOT NULL,
    price_weekend INT NOT NULL,
    check_in_time TIME,
    check_out_time TIME,
    duration_minutes INT,
    -- 대실일 때 예약 가능 시간(운영 시간)
    open_time TIME,
    close_time TIME,
    on_sale BOOLEAN NOT NULL DEFAULT TRUE,
    parking BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_product_room_type FOREIGN KEY (room_type_id) REFERENCES room_type(id)
)