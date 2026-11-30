import java.sql.*;

/**
 * DBConnection - Centralized database connection router
 *
 * SPLIT DATABASE STRATEGY:
 *   Abdullah's new code  → SQLite  (library.db, local file, no install needed)
 *   Huzaifa's old code   → SQL Server (unchanged, works as before)
 *
 * This means Huzaifa's files (MemberForm, MemberList) keep their own
 * getConnection() calling SQL Server — no changes needed there.
 * Abdullah's new files (IssueBook, ReturnBook) call DBConnection.getSQLite().
 */
public class DBConnection {

    // ── SQLite (Abdullah's new tables: IssuedBooks, Fines, Books) ──────────
    // library.db is created automatically in the project root folder
    private static final String SQLITE_URL = "jdbc:sqlite:library.db";

    public static Connection getSQLite() throws SQLException {
    return DriverManager.getConnection(SQLITE_URL);
}

    // ── SQL Server (Huzaifa's existing tables: Members) ────────────────────
    // Left here for reference — Huzaifa's files call this directly themselves
    private static final String MSSQL_URL =
        "jdbc:sqlserver://DESKTOP-ABDULLA\\SQLEXPRESS;" +
        "databaseName=LibraryDB;encrypt=true;trustServerCertificate=true;";
    private static final String MSSQL_USER = "sa";
    private static final String MSSQL_PASS = "Admin123";

    public static Connection getSQLServer() throws SQLException {
        return DriverManager.getConnection(MSSQL_URL, MSSQL_USER, MSSQL_PASS);
    }

    /**
     * Initializes all SQLite tables on first run.
     * Call this once from MainMenu before opening any window.
     */
    public static void initSQLiteTables() {
        try (Connection con = getSQLite();
             Statement st = con.createStatement()) {

            // Books table (SQLite copy — Abdullah manages availability here)
            st.execute(
                "CREATE TABLE IF NOT EXISTS Books (" +
                "  BookID   INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  Title    TEXT NOT NULL," +
                "  Author   TEXT," +
                "  Genre    TEXT," +
                "  Available INTEGER DEFAULT 1" +   // 1 = yes, 0 = no
                ")"
            );

            // IssuedBooks table
            st.execute(
                "CREATE TABLE IF NOT EXISTS IssuedBooks (" +
                "  IssueID    INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  MemberID   INTEGER NOT NULL," +
                "  MemberName TEXT NOT NULL," +       // stored for display (no join needed)
                "  BookID     INTEGER NOT NULL," +
                "  BookTitle  TEXT NOT NULL," +        // stored for display
                "  IssueDate  TEXT NOT NULL," +        // stored as YYYY-MM-DD
                "  DueDate    TEXT NOT NULL," +
                "  ReturnDate TEXT," +                 // NULL until returned
                "  Status     TEXT DEFAULT 'Issued'" + // 'Issued' | 'Returned'
                ")"
            );

            // Fines table
            st.execute(
                "CREATE TABLE IF NOT EXISTS Fines (" +
                "  FineID      INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  IssueID     INTEGER NOT NULL UNIQUE," +
                "  MemberName  TEXT NOT NULL," +
                "  BookTitle   TEXT NOT NULL," +
                "  OverdueDays INTEGER DEFAULT 0," +
                "  FineAmount  REAL    DEFAULT 0.0," +
                "  PaidStatus  TEXT    DEFAULT 'Unpaid'," +  // 'Unpaid' | 'Paid' | 'N/A'
                "  CreatedDate TEXT NOT NULL," +
                "  FOREIGN KEY (IssueID) REFERENCES IssuedBooks(IssueID)" +
                ")"
            );

            // Seed some books if table is empty
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Books");
            if (rs.next() && rs.getInt(1) == 0) {
                st.execute("INSERT INTO Books (Title, Author, Genre) VALUES ('The Great Gatsby', 'F. Scott Fitzgerald', 'Fiction')");
                st.execute("INSERT INTO Books (Title, Author, Genre) VALUES ('1984', 'George Orwell', 'Dystopian')");
                st.execute("INSERT INTO Books (Title, Author, Genre) VALUES ('To Kill a Mockingbird', 'Harper Lee', 'Classic')");
                st.execute("INSERT INTO Books (Title, Author, Genre) VALUES ('Brave New World', 'Aldous Huxley', 'Sci-Fi')");
                st.execute("INSERT INTO Books (Title, Author, Genre) VALUES ('The Alchemist', 'Paulo Coelho', 'Fiction')");
            }

            System.out.println("SQLite tables ready.");

        } catch (SQLException e) {
            System.err.println("SQLite init error: " + e.getMessage());
        }
    }
}
