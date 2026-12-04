CREATE TABLE room_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY ,
    property_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    room_count INT NOT NULL,
    base_occupancy INT NOT NULL,
    max_occupancy INT NOT NULL,
    overbooking_rate DECIMAL(3,2) NOT NULL DEFAULT 0.10,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_room_type_property FOREIGN KEY (property_id) REFERENCES property(id)
)