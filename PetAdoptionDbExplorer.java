/*
 * Pet Adoption & Care Database Explorer
 * CS166 Data Management
 * Authors: Jasmine Trinh, Shirley Duong, Stanley Lew
 */

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.sql.Types;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

public class PetAdoptionDbExplorer {

   private Connection _connection = null;
   static BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

   public PetAdoptionDbExplorer(String dbname, String dbport, String user, String passwd) throws SQLException {
      System.out.print("Connecting to database...");
      try {
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println("Connection URL: " + url + "\n");
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      } catch (Exception e) {
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage());
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }
   }

   public int executeUpdate(String sql) throws SQLException {
      Statement stmt = this._connection.createStatement();
      int rowCount = stmt.executeUpdate(sql);
      stmt.close();
      return rowCount;
   }

   public int executePreparedUpdate(String sql, Object... params) throws SQLException {
      PreparedStatement ps = this._connection.prepareStatement(sql);
      bindParams(ps, params);
      int rowCount = ps.executeUpdate();
      ps.close();
      return rowCount;
   }

   public int executeQuery(String query) throws SQLException {
      Statement stmt = this._connection.createStatement();
      ResultSet rs = stmt.executeQuery(query);
      int rowCount = printResultSet(rs);
      stmt.close();
      return rowCount;
   }

   public int executePreparedQuery(String query, Object... params) throws SQLException {
      PreparedStatement ps = this._connection.prepareStatement(query);
      bindParams(ps, params);
      ResultSet rs = ps.executeQuery();
      int rowCount = printResultSet(rs);
      ps.close();
      return rowCount;
   }

   private void bindParams(PreparedStatement ps, Object... params) throws SQLException {
      for (int i = 0; i < params.length; i++) {
         if (params[i] == null) {
            ps.setNull(i + 1, Types.VARCHAR);
         } else {
            ps.setObject(i + 1, params[i]);
         }
      }
   }

   private int printResultSet(ResultSet rs) throws SQLException {
      ResultSetMetaData rsmd = rs.getMetaData();
      int numCol = rsmd.getColumnCount();
      int rowCount = 0;

      boolean outputHeader = true;
      while (rs.next()) {
         if (outputHeader) {
            for (int i = 1; i <= numCol; i++) {
               System.out.print(rsmd.getColumnName(i) + "\t");
            }
            System.out.println();
            outputHeader = false;
         }
         for (int i = 1; i <= numCol; ++i)
            System.out.print(rs.getString(i) + "\t");
         System.out.println();
         ++rowCount;
      }
      return rowCount;
   }

   public void cleanup() {
      try {
         if (this._connection != null) {
            this._connection.close();
         }
      } catch (SQLException e) {
         // ignored.
      }
   }

   private static void printDbError(String action, SQLException e) {
      String state = e.getSQLState();
      if ("23503".equals(state)) {
         System.err.println("Foreign Key Violation during " + action + ": Referenced ID does not exist, or record is still referenced by dependent rows.");
      } else if ("23505".equals(state)) {
         System.err.println("Unique Constraint Violation during " + action + ": Duplicate value for a unique field or composite key.");
      } else if ("23514".equals(state)) {
         System.err.println("Check Constraint Violation during " + action + ": Input violates an allowed domain or range rule.");
      } else if ("22007".equals(state) || "22008".equals(state)) {
         System.err.println("Invalid Date/Time Format during " + action + ": Expected YYYY-MM-DD and HH:MM:SS.");
      } else {
         System.err.println("Database Error during " + action + ": " + e.getMessage());
      }
   }

   public static void main(String[] args) {
      if (args.length != 3) {
         System.err.println(
            "Usage: java [-classpath <classpath>] " +
            PetAdoptionDbExplorer.class.getName() +
            " <dbname> <port> <user>");
         return;
      }

      Greeting();
      PetAdoptionDbExplorer esql = null;
      try {
         Class.forName("org.postgresql.Driver").newInstance();
         esql = new PetAdoptionDbExplorer(args[0], args[1], args[2], "");

         boolean keepon = true;
         while (keepon) {
            System.out.println("\nMAIN MENU");
            System.out.println("---------");
            System.out.println("--- 6 ANALYTICAL QUERIES ---");
            System.out.println("1.  [Multi-Join]    Full Adoption Application & Review Audit");
            System.out.println("2.  [Aggregate]     Shelter Pet Inventory & Average Age Stats");
            System.out.println("3.  [Subquery]      Available Animals Without Open Applications");
            System.out.println("4.  [All-Related]   Shelters Where ALL Housed Pets Are Available");
            System.out.println("5.  [Ranking]       Rank Shelters by Adoption Applications & Approvals");
            System.out.println("6.  [Custom Report] Employee Workload (Pet Care & Reviews)");
            System.out.println("--- SEARCH ---");
            System.out.println("7.  [Search]        Search Available Animals by Criteria");
            System.out.println("--- INSERT (ALL ENTITIES & RELATIONSHIPS) ---");
            System.out.println("8.  [Insert]        Add New Shelter");
            System.out.println("9.  [Insert]        Register New Adopter");
            System.out.println("10. [Insert]        Add New Employee");
            System.out.println("11. [Insert]        Add New Pet (All Attributes)");
            System.out.println("12. [Insert]        Submit Adoption Application");
            System.out.println("13. [Insert]        Schedule Visit Appointment");
            System.out.println("14. [Insert]        Assign Pet Care (Employee to Pet)");
            System.out.println("15. [Insert]        Log Application Review (Employee to Application)");
            System.out.println("--- UPDATE & DELETE ---");
            System.out.println("16. [Update]        Update Pet Availability");
            System.out.println("17. [Update]        Approve / Reject Adoption Application");
            System.out.println("18. [Delete]        Cancel Visit Appointment");
            System.out.println("19. [Delete]        Delete Pet Record");
            System.out.println("20. [Delete]        Delete Shelter (Tests Foreign Key Restriction)");
            System.out.println("0.  < EXIT");

            switch (readChoice()) {
               case 1: Query1(esql); break;
               case 2: Query2(esql); break;
               case 3: Query3(esql); break;
               case 4: Query4(esql); break;
               case 5: Query5(esql); break;
               case 6: Query6(esql); break;
               case 7: SearchPets(esql); break;
               case 8: InsertShelter(esql); break;
               case 9: InsertAdopter(esql); break;
               case 10: InsertEmployee(esql); break;
               case 11: InsertPet(esql); break;
               case 12: InsertApplication(esql); break;
               case 13: InsertAppointment(esql); break;
               case 14: InsertPetCare(esql); break;
               case 15: InsertApplicationReview(esql); break;
               case 16: UpdatePetAvailability(esql); break;
               case 17: UpdateApplicationStatus(esql); break;
               case 18: DeleteAppointment(esql); break;
               case 19: DeletePet(esql); break;
               case 20: DeleteShelter(esql); break;
               case 0: keepon = false; break;
               default: System.out.println("Unrecognized choice!"); break;
            }
         }
      } catch (Exception e) {
         System.err.println(e.getMessage());
      } finally {
         try {
            if (esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup();
               System.out.println("Done\n\nBye !");
            }
         } catch (Exception e) {
            // ignored.
         }
      }
   }

   public static void Greeting() {
      System.out.println(
         "\n*******************************************************\n" +
         "        Pet Adoption & Care Management System          \n" +
         "*******************************************************\n");
   }

   public static int readChoice() {
      int input;
      do {
         System.out.print("Please make your choice: ");
         try {
            input = Integer.parseInt(in.readLine().trim());
            break;
         } catch (Exception e) {
            System.out.println("Your input is invalid!");
         }
      } while (true);
      return input;
   }

   private static boolean isValidDate(String d) {
      return d.matches("^\\d{4}-\\d{2}-\\d{2}$");
   }

   private static boolean isValidTime(String t) {
      return t.matches("^\\d{2}:\\d{2}:\\d{2}$");
   }

   private static boolean isValidTimestamp(String ts) {
      return ts.matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$");
   }

   // Q1: Multi-relation join across 6 tables
   public static void Query1(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT app.application_id, a.name AS adopter, p.name AS pet, s.name AS shelter, app.status, e.name AS reviewer, ar.decision_notes " +
            "FROM Application app " +
            "JOIN Adopter a ON app.adopter_id = a.adopter_id " +
            "JOIN Pet p ON app.pet_id = p.pet_id " +
            "JOIN Shelter s ON p.shelter_id = s.shelter_id " +
            "LEFT JOIN Application_Review ar ON app.application_id = ar.application_id " +
            "LEFT JOIN Employee e ON ar.employee_id = e.employee_id " +
            "ORDER BY app.application_id;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query1", e);
      }
   }

   // Q2: Aggregate query (COUNT, AVG, MIN, MAX)
   public static void Query2(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT s.shelter_id, s.name, COUNT(p.pet_id) AS total_pets, " +
            "COUNT(CASE WHEN p.availability = 'Available' THEN 1 END) AS available, " +
            "ROUND(AVG(p.age), 1) AS avg_age, MIN(p.age) AS min_age, MAX(p.age) AS max_age " +
            "FROM Shelter s LEFT JOIN Pet p ON s.shelter_id = p.shelter_id " +
            "GROUP BY s.shelter_id, s.name ORDER BY total_pets DESC;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query2", e);
      }
   }

   // Q3: Correlated subquery (NOT EXISTS)
   public static void Query3(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT p.pet_id, p.name, p.species, p.breed, p.age, s.name AS shelter " +
            "FROM Pet p JOIN Shelter s ON p.shelter_id = s.shelter_id " +
            "WHERE p.availability = 'Available' AND NOT EXISTS (" +
            "SELECT 1 FROM Application a WHERE a.pet_id = p.pet_id AND a.status IN ('Pending', 'Under Review')" +
            ") ORDER BY p.pet_id;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query3", e);
      }
   }

   // Q4: Condition across all related records (double NOT EXISTS)
   public static void Query4(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT s.shelter_id, s.name, COUNT(p.pet_id) AS total_pets " +
            "FROM Shelter s JOIN Pet p ON s.shelter_id = p.shelter_id " +
            "WHERE NOT EXISTS (" +
            "SELECT 1 FROM Pet p2 WHERE p2.shelter_id = s.shelter_id AND p2.availability <> 'Available'" +
            ") GROUP BY s.shelter_id, s.name ORDER BY s.shelter_id;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query4", e);
      }
   }

   // Q5: Ranking shelters by adoption demand & approval rate
   public static void Query5(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT RANK() OVER (ORDER BY COUNT(app.application_id) DESC) AS rank, s.shelter_id, s.name, " +
            "COUNT(app.application_id) AS total_apps, " +
            "COUNT(CASE WHEN app.status = 'Approved' THEN 1 END) AS approved " +
            "FROM Shelter s LEFT JOIN Pet p ON s.shelter_id = p.shelter_id " +
            "LEFT JOIN Application app ON p.pet_id = app.pet_id " +
            "GROUP BY s.shelter_id, s.name ORDER BY rank, s.shelter_id;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query5", e);
      }
   }

   // Q6: Custom report across both M:N junction tables
   public static void Query6(PetAdoptionDbExplorer esql) {
      try {
         String query =
            "SELECT e.employee_id, e.name, e.role, s.name AS shelter, " +
            "COUNT(DISTINCT pc.pet_id) AS pets_cared_for, COUNT(DISTINCT ar.application_id) AS apps_reviewed " +
            "FROM Employee e JOIN Shelter s ON e.shelter_id = s.shelter_id " +
            "LEFT JOIN Pet_Care pc ON e.employee_id = pc.employee_id " +
            "LEFT JOIN Application_Review ar ON e.employee_id = ar.employee_id " +
            "GROUP BY e.employee_id, e.name, e.role, s.name ORDER BY e.employee_id;";
         int rowCount = esql.executeQuery(query);
         System.out.println("total row(s): " + rowCount);
      } catch (SQLException e) {
         printDbError("Query6", e);
      }
   }

   // Search & Retrieve (Species, Breed, Age Range, Gender, and Availability Status)
   public static void SearchPets(PetAdoptionDbExplorer esql) {
      try {
         System.out.println("\t(Press Enter on any field to skip that filter)");
         System.out.print("\tSpecies (e.g., Dog, Cat): ");
         String species = in.readLine().trim();
         System.out.print("\tBreed (e.g., Golden Retriever): ");
         String breed = in.readLine().trim();
         System.out.print("\tMinimum Age (>= 0): ");
         String minAgeStr = in.readLine().trim();
         System.out.print("\tMaximum Age (>= 0): ");
         String maxAgeStr = in.readLine().trim();
         System.out.print("\tGender (Male, Female, Unknown): ");
         String gender = in.readLine().trim();
         System.out.print("\tAvailability Status (Available, Pending, In Foster, Adopted, Unavailable): ");
         String availability = in.readLine().trim();

         StringBuilder sql = new StringBuilder(
            "SELECT p.pet_id, p.name, p.species, p.breed, p.age, p.gender, p.availability, p.personality, s.name AS shelter " +
            "FROM Pet p JOIN Shelter s ON p.shelter_id = s.shelter_id WHERE 1=1 "
         );
         List<Object> params = new ArrayList<>();

         if (!species.isEmpty()) {
            sql.append("AND LOWER(p.species) LIKE LOWER(?) ");
            params.add("%" + species + "%");
         }
         if (!breed.isEmpty()) {
            sql.append("AND LOWER(p.breed) LIKE LOWER(?) ");
            params.add("%" + breed + "%");
         }
         Integer minAge = null;
         if (!minAgeStr.isEmpty()) {
            minAge = Integer.parseInt(minAgeStr);
            if (minAge < 0) {
               System.out.println("Invalid input: Minimum age cannot be negative.");
               return;
            }
            sql.append("AND p.age >= ? ");
            params.add(minAge);
         }
         Integer maxAge = null;
         if (!maxAgeStr.isEmpty()) {
            maxAge = Integer.parseInt(maxAgeStr);
            if (maxAge < 0) {
               System.out.println("Invalid input: Maximum age cannot be negative.");
               return;
            }
            if (minAge != null && maxAge < minAge) {
               System.out.println("Invalid input: Maximum age cannot be less than minimum age.");
               return;
            }
            sql.append("AND p.age <= ? ");
            params.add(maxAge);
         }
         if (!gender.isEmpty()) {
            if (!Arrays.asList("Male", "Female", "Unknown").contains(gender)) {
               System.out.println("Invalid input: Gender must be Male, Female, or Unknown.");
               return;
            }
            sql.append("AND p.gender = ? ");
            params.add(gender);
         }
         if (!availability.isEmpty()) {
            if (!Arrays.asList("Available", "Pending", "In Foster", "Adopted", "Unavailable").contains(availability)) {
               System.out.println("Invalid input: Availability must be Available, Pending, In Foster, Adopted, or Unavailable.");
               return;
            }
            sql.append("AND p.availability = ? ");
            params.add(availability);
         }

         sql.append("ORDER BY p.pet_id;");
         int rowCount = esql.executePreparedQuery(sql.toString(), params.toArray());
         System.out.println("total row(s): " + rowCount);
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Age range values must be valid integers.");
      } catch (SQLException e) {
         printDbError("SearchPets", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertShelter(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tShelter Name: ");
         String name = in.readLine().trim();
         System.out.print("\tAddress: ");
         String address = in.readLine().trim();
         System.out.print("\tPhone: ");
         String phone = in.readLine().trim();

         if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            System.out.println("Invalid input: Name, address, and phone are required.");
            return;
         }

         String sql = "INSERT INTO Shelter (name, address, phone) VALUES (?, ?, ?);";
         esql.executePreparedUpdate(sql, name, address, phone);
         System.out.println("Shelter added successfully.");
      } catch (SQLException e) {
         printDbError("InsertShelter", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertAdopter(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tAdopter Name: ");
         String name = in.readLine().trim();
         System.out.print("\tEmail: ");
         String email = in.readLine().trim();
         System.out.print("\tPhone: ");
         String phone = in.readLine().trim();

         if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            System.out.println("Invalid input: Name, email, and phone are required.");
            return;
         }
         if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            System.out.println("Invalid input: Email must match format user@domain.com.");
            return;
         }

         String sql = "INSERT INTO Adopter (name, email, phone) VALUES (?, ?, ?);";
         esql.executePreparedUpdate(sql, name, email, phone);
         System.out.println("Adopter registered successfully.");
      } catch (SQLException e) {
         printDbError("InsertAdopter", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertEmployee(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tShelter ID: ");
         int shelterId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tEmployee Name: ");
         String name = in.readLine().trim();
         System.out.print("\tRole (Administrator/Staff/Volunteer/Veterinarian/Caregiver): ");
         String role = in.readLine().trim();
         System.out.print("\tPhone: ");
         String phone = in.readLine().trim();

         if (name.isEmpty() || role.isEmpty() || phone.isEmpty()) {
            System.out.println("Invalid input: Name, role, and phone are required.");
            return;
         }
         if (!Arrays.asList("Administrator", "Staff", "Volunteer", "Veterinarian", "Caregiver").contains(role)) {
            System.out.println("Invalid input: Role must be Administrator, Staff, Volunteer, Veterinarian, or Caregiver.");
            return;
         }

         String sql = "INSERT INTO Employee (shelter_id, name, role, phone) VALUES (?, ?, ?, ?);";
         esql.executePreparedUpdate(sql, shelterId, name, role, phone);
         System.out.println("Employee added successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Shelter ID must be a valid integer.");
      } catch (SQLException e) {
         printDbError("InsertEmployee", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertPet(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tShelter ID: ");
         int shelterId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tPet Name: ");
         String name = in.readLine().trim();
         System.out.print("\tSpecies: ");
         String species = in.readLine().trim();
         System.out.print("\tBreed (press Enter for 'Mixed'): ");
         String breed = in.readLine().trim();
         System.out.print("\tAge (>= 0): ");
         int age = Integer.parseInt(in.readLine().trim());
         System.out.print("\tGender (Male/Female/Unknown): ");
         String gender = in.readLine().trim();
         System.out.print("\tPersonality (optional, press Enter to leave NULL): ");
         String personality = in.readLine().trim();
         System.out.print("\tAvailability (press Enter for 'Available', or Pending/In Foster/Adopted/Unavailable): ");
         String availability = in.readLine().trim();

         if (name.isEmpty() || species.isEmpty() || age < 0) {
            System.out.println("Invalid input: Name and species are required, and age must be >= 0.");
            return;
         }
         if (!Arrays.asList("Male", "Female", "Unknown").contains(gender)) {
            System.out.println("Invalid input: Gender must be Male, Female, or Unknown.");
            return;
         }
         String availVal = availability.isEmpty() ? "Available" : availability;
         if (!Arrays.asList("Available", "Pending", "In Foster", "Adopted", "Unavailable").contains(availVal)) {
            System.out.println("Invalid input: Availability must be Available, Pending, In Foster, Adopted, or Unavailable.");
            return;
         }

         String breedVal = breed.isEmpty() ? "Mixed" : breed;
         String personalityVal = personality.isEmpty() ? null : personality;

         String sql =
            "INSERT INTO Pet (shelter_id, name, species, breed, age, gender, personality, availability) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?);";
         esql.executePreparedUpdate(sql, shelterId, name, species, breedVal, age, gender, personalityVal, availVal);
         System.out.println("Pet added successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Shelter ID and Age must be valid integers.");
      } catch (SQLException e) {
         printDbError("InsertPet", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertApplication(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tAdopter ID: ");
         int adopterId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tPet ID: ");
         int petId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tApplication Date (YYYY-MM-DD, press Enter for today): ");
         String appDate = in.readLine().trim();
         System.out.print("\tStatus (press Enter for 'Pending', or Under Review/Approved/Rejected/Withdrawn): ");
         String status = in.readLine().trim();

         if (!appDate.isEmpty() && !isValidDate(appDate)) {
            System.out.println("Invalid input: Date must follow YYYY-MM-DD format.");
            return;
         }
         String statusVal = status.isEmpty() ? "Pending" : status;
         if (!Arrays.asList("Pending", "Under Review", "Approved", "Rejected", "Withdrawn").contains(statusVal)) {
            System.out.println("Invalid input: Status must be Pending, Under Review, Approved, Rejected, or Withdrawn.");
            return;
         }

         if (appDate.isEmpty()) {
            String sql = "INSERT INTO Application (adopter_id, pet_id, application_date, status) VALUES (?, ?, CURRENT_DATE, ?);";
            esql.executePreparedUpdate(sql, adopterId, petId, statusVal);
         } else {
            String sql = "INSERT INTO Application (adopter_id, pet_id, application_date, status) VALUES (?, ?, ?, ?);";
            esql.executePreparedUpdate(sql, adopterId, petId, Date.valueOf(appDate), statusVal);
         }
         System.out.println("Application submitted successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Adopter ID and Pet ID must be valid integers.");
      } catch (IllegalArgumentException e) {
         System.err.println("Invalid input: Invalid calendar date.");
      } catch (SQLException e) {
         printDbError("InsertApplication", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertAppointment(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tAdopter ID: ");
         int adopterId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tPet ID: ");
         int petId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tShelter ID: ");
         int shelterId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tDate (YYYY-MM-DD): ");
         String date = in.readLine().trim();
         System.out.print("\tTime (HH:MM:SS): ");
         String time = in.readLine().trim();

         if (!isValidDate(date) || !isValidTime(time)) {
            System.out.println("Invalid input: Date must be YYYY-MM-DD and Time must be HH:MM:SS.");
            return;
         }

         int avail = esql.executePreparedQuery(
            "SELECT pet_id, name, availability FROM Pet WHERE pet_id = ? AND shelter_id = ? AND availability = 'Available';",
            petId, shelterId);
         if (avail == 0) {
            System.out.println("Cannot schedule visit: Pet either does not exist at Shelter " + shelterId + " or is not currently Available.");
            return;
         }

         String sql =
            "INSERT INTO Appointment (adopter_id, pet_id, shelter_id, appointment_date, appointment_time) " +
            "VALUES (?, ?, ?, ?, ?);";
         esql.executePreparedUpdate(sql, adopterId, petId, shelterId, Date.valueOf(date), Time.valueOf(time));
         System.out.println("Appointment scheduled successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: IDs must be valid integers.");
      } catch (IllegalArgumentException e) {
         System.err.println("Invalid input: Invalid calendar date or time.");
      } catch (SQLException e) {
         printDbError("InsertAppointment", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertPetCare(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tEmployee ID: ");
         int empId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tPet ID: ");
         int petId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tAssigned Date (YYYY-MM-DD, press Enter for today): ");
         String assignedDate = in.readLine().trim();
         System.out.print("\tCare Notes (optional, press Enter to leave NULL): ");
         String careNotes = in.readLine().trim();

         if (!assignedDate.isEmpty() && !isValidDate(assignedDate)) {
            System.out.println("Invalid input: Date must follow YYYY-MM-DD format.");
            return;
         }

         String notesVal = careNotes.isEmpty() ? null : careNotes;
         if (assignedDate.isEmpty()) {
            String sql = "INSERT INTO Pet_Care (employee_id, pet_id, assigned_date, care_notes) VALUES (?, ?, CURRENT_DATE, ?);";
            esql.executePreparedUpdate(sql, empId, petId, notesVal);
         } else {
            String sql = "INSERT INTO Pet_Care (employee_id, pet_id, assigned_date, care_notes) VALUES (?, ?, ?, ?);";
            esql.executePreparedUpdate(sql, empId, petId, Date.valueOf(assignedDate), notesVal);
         }
         System.out.println("Pet care assignment added successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Employee ID and Pet ID must be valid integers.");
      } catch (IllegalArgumentException e) {
         System.err.println("Invalid input: Invalid calendar date.");
      } catch (SQLException e) {
         printDbError("InsertPetCare", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void InsertApplicationReview(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tEmployee ID: ");
         int empId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tApplication ID: ");
         int appId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tReview Timestamp (YYYY-MM-DD HH:MM:SS, press Enter for now): ");
         String reviewDate = in.readLine().trim();
         System.out.print("\tDecision Notes (optional, press Enter to leave NULL): ");
         String decisionNotes = in.readLine().trim();

         if (!reviewDate.isEmpty() && !isValidTimestamp(reviewDate)) {
            System.out.println("Invalid input: Timestamp must follow YYYY-MM-DD HH:MM:SS format.");
            return;
         }

         String notesVal = decisionNotes.isEmpty() ? null : decisionNotes;
         if (reviewDate.isEmpty()) {
            String sql = "INSERT INTO Application_Review (employee_id, application_id, review_date, decision_notes) VALUES (?, ?, CURRENT_TIMESTAMP, ?);";
            esql.executePreparedUpdate(sql, empId, appId, notesVal);
         } else {
            String sql = "INSERT INTO Application_Review (employee_id, application_id, review_date, decision_notes) VALUES (?, ?, ?, ?);";
            esql.executePreparedUpdate(sql, empId, appId, Timestamp.valueOf(reviewDate), notesVal);
         }
         System.out.println("Application review logged successfully.");
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Employee ID and Application ID must be valid integers.");
      } catch (IllegalArgumentException e) {
         System.err.println("Invalid input: Invalid timestamp.");
      } catch (SQLException e) {
         printDbError("InsertApplicationReview", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void UpdatePetAvailability(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tPet ID: ");
         int petId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tNew Availability (Available/Pending/In Foster/Adopted/Unavailable): ");
         String status = in.readLine().trim();

         if (!Arrays.asList("Available", "Pending", "In Foster", "Adopted", "Unavailable").contains(status)) {
            System.out.println("Invalid input: Availability must be Available, Pending, In Foster, Adopted, or Unavailable.");
            return;
         }

         int rows = esql.executePreparedUpdate("UPDATE Pet SET availability = ? WHERE pet_id = ?;", status, petId);
         if (rows == 0) {
            System.out.println("No pet found with ID " + petId + ".");
         } else {
            System.out.println("Pet ID " + petId + " availability updated.");
         }
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Pet ID must be a valid integer.");
      } catch (SQLException e) {
         printDbError("UpdatePetAvailability", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void UpdateApplicationStatus(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tApplication ID: ");
         int appId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tEmployee ID reviewing: ");
         int empId = Integer.parseInt(in.readLine().trim());
         System.out.print("\tNew Status (Pending/Under Review/Approved/Rejected/Withdrawn): ");
         String status = in.readLine().trim();
         System.out.print("\tDecision Notes: ");
         String notes = in.readLine().trim();

         if (!Arrays.asList("Pending", "Under Review", "Approved", "Rejected", "Withdrawn").contains(status)) {
            System.out.println("Invalid input: Status must be Pending, Under Review, Approved, Rejected, or Withdrawn.");
            return;
         }

         String notesVal = notes.isEmpty() ? null : notes;

         esql._connection.setAutoCommit(false);
         try {
            int rows = esql.executePreparedUpdate("UPDATE Application SET status = ? WHERE application_id = ?;", status, appId);
            if (rows == 0) {
               System.out.println("No application found with ID " + appId + ".");
               esql._connection.rollback();
               return;
            }
            esql.executePreparedUpdate(
               "INSERT INTO Application_Review (employee_id, application_id, decision_notes) VALUES (?, ?, ?) " +
               "ON CONFLICT (employee_id, application_id) DO UPDATE SET review_date = CURRENT_TIMESTAMP, decision_notes = EXCLUDED.decision_notes;",
               empId, appId, notesVal);
            if ("Approved".equals(status)) {
               esql.executePreparedUpdate(
                  "UPDATE Pet SET availability = 'Adopted' WHERE pet_id = (SELECT pet_id FROM Application WHERE application_id = ?);",
                  appId);
            }
            esql._connection.commit();
            System.out.println("Application ID " + appId + " reviewed and updated.");
         } catch (SQLException e) {
            esql._connection.rollback();
            printDbError("UpdateApplicationStatus", e);
         } finally {
            esql._connection.setAutoCommit(true);
         }
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Application ID and Employee ID must be valid integers.");
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void DeleteAppointment(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tAppointment ID to cancel: ");
         int apptId = Integer.parseInt(in.readLine().trim());
         int rows = esql.executePreparedUpdate("DELETE FROM Appointment WHERE appointment_id = ?;", apptId);
         if (rows == 0) {
            System.out.println("No appointment found with ID " + apptId + ".");
         } else {
            System.out.println("Appointment ID " + apptId + " canceled.");
         }
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Appointment ID must be a valid integer.");
      } catch (SQLException e) {
         printDbError("DeleteAppointment", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void DeletePet(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tPet ID to delete: ");
         int petId = Integer.parseInt(in.readLine().trim());

         int activeRefs = esql.executePreparedQuery(
            "SELECT application_id, status FROM Application WHERE pet_id = ? AND status IN ('Pending', 'Under Review', 'Approved');",
            petId);
         int apptRefs = esql.executePreparedQuery(
            "SELECT appointment_id, appointment_date, appointment_time FROM Appointment WHERE pet_id = ?;",
            petId);
         if (activeRefs > 0 || apptRefs > 0) {
            System.out.println("Deletion blocked: Pet ID " + petId + " still has active/approved applications or scheduled appointments.");
            return;
         }

         int rows = esql.executePreparedUpdate("DELETE FROM Pet WHERE pet_id = ?;", petId);
         if (rows == 0) {
            System.out.println("No pet found with ID " + petId + ".");
         } else {
            System.out.println("Pet ID " + petId + " deleted.");
         }
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Pet ID must be a valid integer.");
      } catch (SQLException e) {
         printDbError("DeletePet", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }

   public static void DeleteShelter(PetAdoptionDbExplorer esql) {
      try {
         System.out.print("\tShelter ID to delete: ");
         int shelterId = Integer.parseInt(in.readLine().trim());
         int rows = esql.executePreparedUpdate("DELETE FROM Shelter WHERE shelter_id = ?;", shelterId);
         if (rows == 0) {
            System.out.println("No shelter found with ID " + shelterId + ".");
         } else {
            System.out.println("Shelter ID " + shelterId + " deleted.");
         }
      } catch (NumberFormatException e) {
         System.err.println("Invalid input: Shelter ID must be a valid integer.");
      } catch (SQLException e) {
         printDbError("DeleteShelter", e);
      } catch (Exception e) {
         System.err.println("Input error: " + e.getMessage());
      }
   }
}