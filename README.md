# Pet Adoption & Care Database Management System

CS 166 Data Management
Authors: Jasmine Trinh, Shirley Duong, Stanley Lew

## Prerequisites
* Access to `cs166.cs.ucr.edu`
* PostgreSQL JDBC driver (`pg73jdbc3.jar`) in the project root directory
* Java Development Kit (JDK) installed on the server

## Project Files
* `PetAdoptionDbExplorer.java`: Terminal application source.
* `pet_adoption_database_creation.sql`: Drops existing tables and recreates the relational schema, constraints, and indexes.
* `pet_adoption_sample_data.sql`: Populates all tables with synthetic sample data.
* `compile.sh`: Compiles and runs the Java terminal + JDBC application.
* `pg73jdbc3.jar`: PostgreSQL JDBC driver.

## 1. Server Connection and File Transfer

Copy project files from your local machine to the CS 166 server (run from your local terminal before logging in):
```bash
scp -r /path/to/local/project <netid>@cs166.cs.ucr.edu:~/
```

Log into the CS 166 server:
```bash
ssh <netid>@cs166.cs.ucr.edu
```

## 2. Database Setup and Initialization

Initialize the PostgreSQL environment (only required once per account):
```bash
cs166_initdb
```

Start the PostgreSQL server, check its status, and check your port number:
```bash
cs166_db_start
cs166_db_status
printenv | grep PG
```

Create your database (if it does not already exist) and list existing databases to verify:
```bash
createdb -h localhost -p $PGPORT $USER"_DB"
cs166_psql -l
```

## 3. Recreating and Populating the Database

Navigate to your project directory and execute both SQL scripts to create the tables and populate the sample data:
```bash
cd <project_directory>
cs166_psql -p $PGPORT $USER"_DB" < pet_adoption_database_creation.sql
cs166_psql -p $PGPORT $USER"_DB" < pet_adoption_sample_data.sql
```

Launch the interactive `psql` prompt to verify the database:
```bash
cs166_psql -p $PGPORT $USER"_DB"
```

Inside the `psql` prompt, list the tables, run a test query, and exit:
```sql
\dt

SELECT pet_id, shelter_id, name, breed, age, gender, availability
FROM Pet
WHERE species = 'Dog' AND availability = 'Available'
ORDER BY pet_id;

\q
```

## 4. Running the Java Terminal Application

From the project directory, compile and launch the terminal application:
```bash
./compile.sh
```

The Java application connects to PostgreSQL via JDBC (`jdbc:postgresql://localhost:<PGPORT>/<netid>_DB`) using the database name, port number, and user login passed as command-line arguments:
```java
String dbname = args[0];
String dbport = args[1];
String user = args[2];
String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
Connection db = DriverManager.getConnection(url, user, "");
```

## 5. Shutting Down the Server

When finished working with the database, stop the PostgreSQL server:
```bash
cs166_db_stop
```