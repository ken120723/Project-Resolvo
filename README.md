# Project-Resolvo
A Java-based IT support ticketing system for students and employees. In completion for CS313: Object Oriented Programming

## Setup

The required FlatLaf and MySQL Connector/J libraries are included in `lib/`, so
the project no longer depends on user-specific download paths. Before running,
copy `database.properties.example` to `database.properties` in the project
root and enter your local MySQL connection settings. The real configuration is
ignored by Git so credentials are not committed.

## Three-laptop demonstration

To demonstrate the Requester, Technician, and Administrator workflows at the
same time, all three laptops must connect to one shared MySQL database.

1. Choose one laptop to host MySQL/phpMyAdmin and connect all laptops to the
   same Wi-Fi network.
2. On the host laptop, run `ipconfig` and note its IPv4 address, such as
   `192.168.1.20`.
3. In phpMyAdmin, create a temporary demo user:

   ```sql
   CREATE USER 'resolvo_demo'@'%' IDENTIFIED BY 'DemoPassword123!';
   GRANT ALL PRIVILEGES ON resolvo_db.* TO 'resolvo_demo'@'%';
   FLUSH PRIVILEGES;
   ```

4. Allow incoming MySQL connections on port `3306` in the host laptop's
   firewall.
5. On each laptop, copy `database.properties.example` to
   `database.properties` and use the host laptop's IP address:

   ```properties
   db.url=jdbc:mysql://192.168.1.20:3306/resolvo_db
   db.user=resolvo_demo
   db.password=DemoPassword123!
   ```

   Replace `192.168.1.20` with the host laptop's actual IPv4 address.

Sign in on separate laptops as a Requester, Technician, and Administrator.
For the demo, submit a ticket as the Requester, assign it as the Administrator,
and resolve it as the Technician. The application reads and writes to the same
database, so the data is shared. Navigate back to the relevant page or reopen
the ticket after another laptop changes it; the project refreshes data when
those screens are shown.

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
