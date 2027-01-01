ALTER TABLE room_type
    ADD CONSTRAINT chk_room_type_room_count CHECK (room_count >= 1),
    ADD CONSTRAINT chk_room_type_overbooking_rate CHECK (overbooking_rate BETWEEN 0 AND 1);