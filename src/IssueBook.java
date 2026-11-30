import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

/**
 * IssueBook — Abdullah's Sprint 3 deliverable
 * ─────────────────────────────────────────────────────────────
 * - Members dropdown:  loaded from SQL Server (Huzaifa's Members table)
 * - Books dropdown:    loaded from SQLite Books table (available only)
 * - On Issue:         inserts into SQLite IssuedBooks, marks book unavailable
 *
 * DATABASE: SQLite via DBConnection.getSQLite()
 * (Members still read from SQL Server for consistency with Huzaifa's data)
 */
public class IssueBook extends JFrame {

    JComboBox<String> memberBox, bookBox;
    JTextField dueDateField;
    JLabel statusLabel;

    // Parallel ID arrays matching dropdown indices
    int[] memberIds;
    String[] memberNames;
    int[] bookIds;
    String[] bookTitles;

    public IssueBook() {
        setTitle("Issue Book");
        setSize(440, 360);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("Issue Book");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ── Form ──────────────────────────────────────────────
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        form.setBackground(Color.WHITE);

        form.add(new JLabel("Select Member:"));
        memberBox = new JComboBox<>();
        form.add(memberBox);

        form.add(new JLabel("Select Book:"));
        bookBox = new JComboBox<>();
        form.add(bookBox);

        form.add(new JLabel("Due Date (YYYY-MM-DD):"));
        // Default due date = today + 14 days
        dueDateField = new JTextField(LocalDate.now().plusDays(14).toString());
        form.add(dueDateField);

        JButton issueBtn = new JButton("Issue Book");
        issueBtn.setBackground(new Color(52, 152, 219));
        issueBtn.setForeground(Color.WHITE);
        issueBtn.setFocusPainted(false);
        issueBtn.setFont(new Font("Arial", Font.BOLD, 13));
        form.add(new JLabel());
        form.add(issueBtn);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        form.add(new JLabel());
        form.add(statusLabel);

        add(form, BorderLayout.CENTER);

        // ── Load data & wire button ────────────────────────────
        loadMembers();
        loadAvailableBooks();
        issueBtn.addActionListener(e -> issueBook());

        setVisible(true);
    }

    /**
     * Load members from SQL Server (Huzaifa's table).
     * If SQL Server is unavailable, falls back to a warning message.
     */
    private void loadMembers() {
        memberBox.removeAllItems();
        java.util.List<Integer>  ids   = new java.util.ArrayList<>();
        java.util.List<String>   names = new java.util.ArrayList<>();

        try {
            // Try SQL Server first (Huzaifa's Members table)
            Connection con = DriverManager.getConnection(
                "jdbc:sqlserver://DESKTOP-ABDULLA\\SQLEXPRESS;" +
                "databaseName=LibraryDB;encrypt=true;trustServerCertificate=true;",
                "sa", "Admin123"
            );
            ResultSet rs = con.createStatement()
                              .executeQuery("SELECT MemberID, Name FROM Members ORDER BY Name");
            while (rs.next()) {
                ids.add(rs.getInt("MemberID"));
                names.add(rs.getString("Name"));
            }
            con.close();
        } catch (Exception ex) {
            // SQL Server unavailable — show a clear message
            JOptionPane.showMessageDialog(this,
                "Could not load members from SQL Server.\n" +
                "Make sure SQL Server is running.\nError: " + ex.getMessage(),
                "DB Warning", JOptionPane.WARNING_MESSAGE);
        }

        memberIds   = ids.stream().mapToInt(i -> i).toArray();
        memberNames = names.toArray(new String[0]);
        for (String n : names) memberBox.addItem(n);

        if (names.isEmpty()) memberBox.addItem("-- No members found --");
    }

    /**
     * Load only available books from SQLite.
     */
    private void loadAvailableBooks() {
        bookBox.removeAllItems();
        java.util.List<Integer> ids    = new java.util.ArrayList<>();
        java.util.List<String>  titles = new java.util.ArrayList<>();

        try (Connection con = DBConnection.getSQLite();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT BookID, Title FROM Books WHERE Available = 1 ORDER BY Title")) {

            while (rs.next()) {
                ids.add(rs.getInt("BookID"));
                titles.add(rs.getString("Title"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage());
        }

        bookIds    = ids.stream().mapToInt(i -> i).toArray();
        bookTitles = titles.toArray(new String[0]);

        if (titles.isEmpty()) {
            bookBox.addItem("-- No books available --");
        } else {
            for (String t : titles) bookBox.addItem(t);
        }
    }

    /**
     * Core issue logic — inserts into SQLite IssuedBooks, marks book unavailable.
     */
    private void issueBook() {
        // Validations
        if (memberIds == null || memberIds.length == 0) {
            setStatus("No members loaded.", true); return;
        }
        if (bookIds == null || bookIds.length == 0) {
            setStatus("No books available.", true); return;
        }

        int selectedMember = memberBox.getSelectedIndex();
        int selectedBook   = bookBox.getSelectedIndex();
        if (selectedMember < 0 || selectedBook < 0) {
            setStatus("Please select member and book.", true); return;
        }

        String dueDateStr = dueDateField.getText().trim();
        if (dueDateStr.isEmpty()) {
            setStatus("Please enter a due date.", true); return;
        }

        // Validate date format
        LocalDate dueDate;
        try {
            dueDate = LocalDate.parse(dueDateStr);
        } catch (Exception e) {
            setStatus("Date must be YYYY-MM-DD format.", true); return;
        }
        if (!dueDate.isAfter(LocalDate.now())) {
            setStatus("Due date must be in the future.", true); return;
        }

        int    memberID   = memberIds[selectedMember];
        String memberName = memberNames[selectedMember];
        int    bookID     = bookIds[selectedBook];
        String bookTitle  = bookTitles[selectedBook];
        String issueDate  = LocalDate.now().toString();

        try (Connection con = DBConnection.getSQLite()) {
            con.setAutoCommit(false);

            // 1. Insert IssuedBooks record
            String insertSQL =
                "INSERT INTO IssuedBooks " +
                "(MemberID, MemberName, BookID, BookTitle, IssueDate, DueDate, Status) " +
                "VALUES (?, ?, ?, ?, ?, ?, 'Issued')";
            PreparedStatement ps = con.prepareStatement(insertSQL);
            ps.setInt(1, memberID);
            ps.setString(2, memberName);
            ps.setInt(3, bookID);
            ps.setString(4, bookTitle);
            ps.setString(5, issueDate);
            ps.setString(6, dueDateStr);
            ps.executeUpdate();

            // 2. Mark book as unavailable
            PreparedStatement ps2 = con.prepareStatement(
                "UPDATE Books SET Available = 0 WHERE BookID = ?"
            );
            ps2.setInt(1, bookID);
            ps2.executeUpdate();

            con.commit();
            setStatus("Book issued successfully!", false);

            // Refresh books list
            loadAvailableBooks();
            dueDateField.setText(LocalDate.now().plusDays(14).toString());

        } catch (SQLException ex) {
            setStatus("Error: " + ex.getMessage(), true);
        }
    }

    private void setStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setForeground(isError ? new Color(231, 76, 60) : new Color(39, 174, 96));
    }

    public static void main(String[] args) {
        DBConnection.initSQLiteTables();
        new IssueBook();
    }
}
