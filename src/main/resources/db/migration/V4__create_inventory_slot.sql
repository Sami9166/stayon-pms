CREATE TABLE inventory_slot(
    room_type_id BIGINT NOT NULL,
    slot_start DATETIME NOT NULL,
    sold INT NOT NULL DEFAULT 0 CHECK (sold >= 0),
    PRIMARY KEY (room_type_id, slot_start),
    CONSTRAINT fk_inventory_slot_room_type FOREIGN KEY (room_type_id) REFERENCES room_type(id) ON DELETE CASCADE
);