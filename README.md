# Project-Resolvo
A Java-based IT support ticketing system for students and employees. In completion for CS313: Object Oriented Programming

## Setup

The required FlatLaf and MySQL Connector/J libraries are included in `lib/`, so
the project no longer depends on user-specific download paths. Before running,
copy `database.properties.example` to `database.properties` in the project
root and enter your local MySQL connection settings. The real configuration is
ignored by Git so credentials are not committed.

## Three-laptop demonstration

Use one laptop as the shared MySQL host. Each copy of Resolvo then reads and
writes to that one database, making the Requester, Administrator, and
Technician workflows visible at the same time.

### Before the presentation

1. Connect all three laptops to the same Wi-Fi network. Choose one laptop to
   host MySQL/phpMyAdmin; it may also run one copy of the application.
2. On the host laptop, run `ipconfig` and note its IPv4 address, for example
   `192.168.1.20`. Use the IPv4 address for the active Wi-Fi adapter, not
   `127.0.0.1` or `localhost`.
3. In phpMyAdmin, make sure the `resolvo_db` database is available, then
   create a temporary account that the other laptops can use:

   ```sql
   CREATE USER 'resolvo_demo'@'%' IDENTIFIED BY 'DemoPassword123!';
   GRANT ALL PRIVILEGES ON resolvo_db.* TO 'resolvo_demo'@'%';
   FLUSH PRIVILEGES;
   ```

4. Confirm MySQL accepts connections from the local network and allow incoming
   TCP port `3306` through the host laptop's firewall.
5. On **each** laptop, copy `database.properties.example` to
   `database.properties`, then set the host laptop's IP address:

   ```properties
   db.url=jdbc:mysql://192.168.1.20:3306/resolvo_db
   db.user=resolvo_demo
   db.password=DemoPassword123!
   ```

   Replace `192.168.1.20` with the host laptop's actual IPv4 address. Do not
   commit `database.properties`; it contains credentials and is ignored by Git.
6. Start the application on all three laptops. If a laptop reports a database
   connection error, verify the IP address, shared Wi-Fi connection, MySQL
   service, and Windows Firewall rule before starting the demo.

### Presenter flow

| Laptop | Sign in as | Demonstration action |
| --- | --- | --- |
| 1 | Requester | Create and submit a new ticket. |
| 2 | Administrator | Open the ticket overview and assign the ticket to the technician. |
| 3 | Technician | Open assigned tickets, update the work, then resolve the ticket. |
| 1 | Requester | Reopen **My Tickets** to show the final status and any notification. |

All three copies share the same database, so changes made on one laptop are
available to the others. Resolvo does not use real-time push updates: after a
different laptop makes a change, navigate back to the relevant page or reopen
the ticket to load the latest data.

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
