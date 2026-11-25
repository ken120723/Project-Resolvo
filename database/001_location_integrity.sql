-- Run once against resolvo_db.  This preserves the existing LOCATION design
-- while preventing duplicate physical locations.
ALTER TABLE location
    ADD CONSTRAINT uq_location_building_floor_room
    UNIQUE (building_id, floor_id, room_id);
