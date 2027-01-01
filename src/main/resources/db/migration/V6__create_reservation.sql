CREATE TABLE reservation(
    id BIGINT AUTO_INCREMENT NOT NULL PRIMARY KEY,
    product_id BIGINT NOT NULL,
    room_type_id BIGINT NOT NULL,
    guest_count BIGINT NOT NULL,
    quantity INT NOT NULL CHECK(quantity >= 1),
    status VARCHAR(25) NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    occupied_until DATETIME NOT NULL,
    total_price INT NOT NULL CHECK(total_price >= 0),
    hold_expires_at DATETIME NOT NULL,
    guest_name VARCHAR(255),
    guest_phone VARCHAR(25),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_reservation_product FOREIGN KEY (product_id) REFERENCES product(id),
    CONSTRAINT fk_reservation_room_type FOREIGN KEY (room_type_id) REFERENCES room_type(id)
)