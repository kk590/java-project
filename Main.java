
import java.sql.*;
import java.util.*;
import java.io.*;
public class main {

    /* ---------- CONFIG ────────────────────────── */
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/digistudentid?useSSL=false";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "root";

    /* ---------- POJO ────────────────────────── */
    static class Student {
        int              id;
        String           studentNo, fullName, email, passwordHash, photoPath;
        Timestamp        createdAt;

        Student(int id, String studentNo, String fullName, String email,
                String passwordHash, String photoPath, Timestamp createdAt) {
            this.id = id; this.studentNo = studentNo; this.fullName = fullName;
            this.email = email; this.passwordHash = passwordHash;
            this.photoPath = photoPath; this.createdAt = createdAt;
        }
    }

    /* ---------- DB HELPERS ───────────────── */
    private static Connection getConn() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    private static Optional<Student> findByEmail(String email) {
        String sql = "SELECT * FROM students WHERE email = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    private static Optional<Student> findById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return Optional.empty();
    }

    private static int insertStudent(Student s) {
        String sql = "INSERT INTO students (student_no, full_name, email, password_hash, photo_path) " +
                     "VALUES (?,?,?,?,?)";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.studentNo);
            ps.setString(2, s.fullName);
            ps.setString(3, s.email);
            ps.setString(4, s.passwordHash);
            ps.setString(5, s.photoPath);
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) return keys.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    private static Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("student_no"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("password_hash"),
                rs.getString("photo_path"),
                rs.getTimestamp("created_at")
        );
    }

    /* ---------- MAIN LOOP ──────────────────── */
    /**
     * @param args
     * @throws IOException
     */
    public static void main(String[] args) throws IOException {
        try (Scanner sc = new Scanner(System.in)) {
          Integer loggedInUserId = null;    // holds ID of the logged‑in student

          System.out.println("=== Digital Student ID – Console Edition ===");

          while (true) {
              System.out.println("\n=== Menu ===");
              System.out.println("1) Register");
              System.out.println("2) Login");
              System.out.println("3) View ID Card");
              System.out.println("4) Logout");
              System.out.println("5) Exit");
              System.out.print("> ");
              String choice = sc.nextLine().trim();

              switch (choice) {
                  case "1": register(sc);                    break;
                  case "2": loggedInUserId = login(sc);     break;
                  case "3": viewIdCard(loggedInUserId);      break;
                  case "4": loggedInUserId = null;          break;
                  case "5": System.out.println("Bye!");     return;
                  default: System.out.println("Invalid option!");
              }
          }
        }
    }

    public static String getDbUrl() {
      return DB_URL;
    }

    public static String getDbUser() {
      return DB_USER;
    }

    public static String getDbPass() {
      return DB_PASS;
    }

    /* ---------- REGISTER ───────────────────── */
    private static void register(Scanner sc) {
        System.out.println("\n--- Register ---");
        System.out.print("Student No: ");    String no   = sc.nextLine().trim();
        System.out.print("Full Name: ");    String name = sc.nextLine().trim();
        System.out.print("E‑mail: ");      String mail = sc.nextLine().trim();
        System.out.print("Password: ");    String pwd1  = sc.nextLine();
        System.out.print("Confirm: ");     String pwd2  = sc.nextLine();
        System.out.print("Photo path (optional): ");
        String photo = sc.nextLine().trim();

        if (!pwd1.equals(pwd2)) { System.out.println("❌ Passwords don’t match."); return; }

        // Duplicate email check
        if (findByEmail(mail).isPresent()) { System.out.println("❌ E‑mail already registered."); return; }

        // BCrypt hash
        String pwdHash = new String();

        // Photo path may be left empty
        if (photo.isEmpty()) photo = null;

        Student s = new Student(0, no, name, mail, pwdHash, photo, null);
        int id = insertStudent(s);
        if (id > 0) System.out.println("✅ Registered successfully! Your ID is " + id);
        else          System.out.println("❌ Registration failed.");
    }

    /* ---------- LOGIN ────────────────────── */
    private static Integer login(Scanner sc) {
        System.out.println("\n--- Login ---");
        System.out.print("E‑mail: ");   String mail = sc.nextLine().trim();
        System.out.print("Password: "); String pwd  = sc.nextLine();

        Optional<Student> opt = findByEmail(mail);
        if (!opt.isPresent()) { System.out.println("❌ No account with that e‑mail."); return null; }

        Student s = opt.get();
        try {
          if (!BCrypt.checkpw(pwd, s.passwordHash)) {
              System.out.println("❌ Wrong password.");
              return null;
          }
        } catch (Exception e) {
          // TODO Auto-generated catch block
          e.printStackTrace();
        }

        System.out.println("✅ Logged in as " + s.fullName);
        return s.id;
    }

    /* ---------- VIEW ID CARD ─────────────── */
    private static void viewIdCard(Integer userId) {
        if (userId == null) { System.out.println("❌ You are not logged in."); return; }

        Optional<Student> opt = findById(userId);
        if (!opt.isPresent()) { System.out.println("❌ User not found."); return; }

        Student s = opt.get();
        System.out.println("\n--- Your Digital ID Card ---");
        System.out.println("Student No:  " + s.studentNo);
        System.out.println("Name:        " + s.fullName);
        System.out.println("E‑mail:      " + s.email);
        if (s.photoPath != null) {
            File f = new File(s.photoPath);
            System.out.println("Photo:       " + f.getAbsolutePath() +
                               " (" + (f.exists() ? "file found" : "file missing") + ")");
        } else {
            System.out.println("Photo:       ☐");
        }
        System.out.println("Issued:      " + s.createdAt);
        System.out.println("────────────────────────────────────");
    }
}

