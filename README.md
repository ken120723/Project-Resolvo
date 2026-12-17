# Project-Resolvo
A Java-based IT support ticketing system for students and employees. In completion for CS313: Object Oriented Programming

## Run the project on your laptop

Follow these instructions if you downloaded this project from GitHub and want
to run it locally on Windows.

### What you need

- [Git](https://git-scm.com/downloads/win), or the ability to download a ZIP
  file from GitHub.
- [JDK 24](https://jdk.java.net/24/) (a **JDK**, not just a JRE).
- [Apache NetBeans](https://netbeans.apache.org/download/index.html).
- MySQL Server. XAMPP/phpMyAdmin is convenient, but MySQL Workbench or another
  MySQL installation works too.
- A copy of the existing `resolvo_db` database schema and its required starter
  data. This repository includes follow-up data scripts only; it does **not**
  include a complete database-create script or database dump.

The required FlatLaf and MySQL Connector/J libraries are already included in
`lib/`; do not download them separately.

### Step 1: Download the source code

Choose one method:

**With Git**

1. Open PowerShell in the folder where you keep projects.
2. Clone the repository, replacing `<repository-url>` with the GitHub HTTPS
   URL shown under GitHub's **Code** button:

   ```powershell
   git clone <repository-url>
   cd Project-Resolvo
   ```

**Without Git**

1. On GitHub, open the repository page.
2. Select **Code** → **Download ZIP**.
3. Extract the ZIP to a normal local folder such as
   `C:\Users\YourName\Documents\NetBeansProjects\Project-Resolvo`.
4. Do not run the project directly from inside the ZIP file.

### Step 2: Install and select Java 24

1. Install JDK 24.
2. Open Command Prompt and confirm both commands report version `24`:

   ```bat
   java -version
   javac -version
   ```

3. Start NetBeans. If it does not recognize JDK 24, select **Tools** →
   **Java Platforms** → **Add Platform...**, choose **Java Standard Edition**,
   and select the JDK 24 installation folder.
4. Open the project in NetBeans: **File** → **Open Project**, select the
   `Project-Resolvo` folder, then choose **Open Project**.
5. Right-click **Project-Resolvo** → **Properties** → **Libraries** and set
   **Java Platform** to JDK 24.

The project targets Java 24. If you see `invalid target release: 24`, NetBeans
is using an older JDK; repeat step 3 and select JDK 24 for the project.

### Step 3: Create and prepare the MySQL database

1. Start MySQL.
2. Create or import the complete `resolvo_db` schema and its required starter
   data. Obtain the database dump/schema from the project maintainer if you do
   not have one.
3. In phpMyAdmin or MySQL Workbench, create a local development account:

   ```sql
   CREATE USER IF NOT EXISTS 'resolvo_user'@'localhost'
       IDENTIFIED BY 'ChangeThisPassword!';
   GRANT ALL PRIVILEGES ON resolvo_db.* TO 'resolvo_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

4. After the base schema exists, run `database/001_location_integrity.sql` and
   `database/002_problem_catalog.sql` once against `resolvo_db`. These scripts
   add constraints and problem-catalog data; they do not create every table.

### Step 4: Configure the application database connection

1. In the project root folder, create a new file named:

   ```text
   database.properties
   ```

2. Add the following values, changing the username and password to the MySQL
   account you created:

   ```properties
   db.url=jdbc:mysql://localhost:3306/resolvo_db
   db.user=resolvo_user
   db.password=ChangeThisPassword!
   ```

3. Save the file. It is intentionally ignored by Git, so do not commit it or
   upload its password to GitHub.

### Step 5: Build and run

1. In NetBeans, right-click **Project-Resolvo** → **Clean and Build**.
2. Wait for `BUILD SUCCESSFUL`.
3. Right-click **Project-Resolvo** → **Run**.
4. Sign in using an account from your imported `resolvo_db` data, or create an
   account if the database supports a fresh registration flow.

### Troubleshooting

| Problem | What to check |
| --- | --- |
| `invalid target release: 24` | Install JDK 24 and choose it under **Tools → Java Platforms** and the project **Libraries** settings. |
| `Could not connect to the database` | Confirm MySQL is running; check the host, port, database name, username, and password in `database.properties`. |
| `Table ... doesn't exist` | Import the complete `resolvo_db` database schema/dump. The two SQL files in this repository are not a full schema. |
| Project libraries are missing | Open the project root folder—not an individual `.java` file—and verify the `lib/` folder was included when you downloaded/cloned it. |

For a three-laptop presentation that shares data, complete the local setup on
each laptop first, then continue with the guide below.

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
