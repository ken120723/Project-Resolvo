# Project-Resolvo
A Java-based IT support ticketing system for students and employees. In completion for CS313: Object Oriented Programming

## Verified Foundation University locations

`seed_data/fu_locations.csv` is the only source for bulk location data.  Add
only a real, verified `building_name,floor_name,room_name` row; never invent a
room number.  Apply `database/001_location_integrity.sql` once, then re-run:

```text
java -cp "build/classes;YOUR_MYSQL_CONNECTOR_JAR" resolvo.database.LocationSeeder seed_data/fu_locations.csv
```

The seeder is idempotent: re-running it creates no duplicate building, floor,
room, or location combination. For every listed active floor it also adds the
approved maintenance areas: Hallway, Male Comfort Room, Female Comfort Room,
and Stairwell.
