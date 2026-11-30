import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ReturnBook — Abdullah's Sprint 3 deliverable
 * ─────────────────────────────────────────────────────────────
 * - Table shows all currently issued books (from SQLite)
 * - Select a row → fine is previewed live
 * - "Return Selected Book" → updates IssuedBooks, restores book,
 *   inserts fine record into Fines table
 *
 * Fine rate: Rs. 10 per overdue day
 * DATABASE: SQLite via DBConnection.getSQLite()
 */
public class ReturnBook extends JFrame {

    JTable table;
    DefaultTableModel model;
    JLabel finePreviewLabel;

    public ReturnBook() {
        setTitle("Return Book");
        setSize(780, 480);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ────────────────────────────────────────────
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("Return Book");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // ── Table ─────────────────────────────────────────────
        String[] columns = {"Issue ID", "Member Name", "Book Title", "Issue Date", "Due Date", "Status"};
        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);

        JTableHeader th = table.getTableHeader();
        th.setBackground(new Color(52, 152, 219));
        th.setForeground(Color.WHITE);
        th.setFont(new Font("Arial", Font.BOLD, 12));
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Live fine preview on row selection
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) previewFine();
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ── Bottom panel ──────────────────────────────────────
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(Color.WHITE);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        finePreviewLabel = new JLabel("Select a row to see fine preview.");
        finePreviewLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        bottom.add(finePreviewLabel, BorderLayout.WEST);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);

        JButton refreshBtn = makeBtn("Refresh",               new Color(127, 140, 141));
        JButton returnBtn  = makeBtn("Return Selected Book",  new Color(231, 76, 60));
        JButton finesBtn   = makeBtn("View All Fines",        new Color(243, 156, 18));

        btnPanel.add(refreshBtn);
        btnPanel.add(returnBtn);
        btnPanel.add(finesBtn);
        bottom.add(btnPanel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        // ── Wire actions ──────────────────────────────────────
        refreshBtn.addActionListener(e -> loadIssuedBooks());
        returnBtn.addActionListener(e  -> returnBook());
        finesBtn.addActionListener(e   -> viewFines());

        loadIssuedBooks();
        setVisible(true);
    }

    // ── Load all currently issued books from SQLite ───────────
    private void loadIssuedBooks() {
        model.setRowCount(0);
        String sql = "SELECT IssueID, MemberName, BookTitle, IssueDate, DueDate, Status " +
                     "FROM IssuedBooks WHERE Status = 'Issued' ORDER BY IssueDate DESC";
        try (Connection con = DBConnection.getSQLite();
             ResultSet rs = con.createStatement().executeQuery(sql)) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("IssueID"),
                    rs.getString("MemberName"),
                    rs.getString("BookTitle"),
                    rs.getString("IssueDate"),
                    rs.getString("DueDate"),
                    rs.getString("Status")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading data: " + ex.getMessage());
        }
        finePreviewLabel.setText("Select a row to see fine preview.");
    }

    // ── Live fine preview when a row is selected ─────────────
    private void previewFine() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        String dueDateStr = (String) model.getValueAt(row, 4);
        try {
            LocalDate dueDate = LocalDate.parse(dueDateStr);
            long overdue = ChronoUnit.DAYS.between(dueDate, LocalDate.now());

            if (overdue > 0) {
                finePreviewLabel.setForeground(new Color(192, 57, 43));
                finePreviewLabel.setText(String.format(
                    "⚠  Overdue by %d day(s) — Fine: Rs. %.0f  (%d × Rs. 10/day)",
                    overdue, overdue * 10.0, overdue));
            } else {
                finePreviewLabel.setForeground(new Color(39, 174, 96));
                finePreviewLabel.setText("✔  No fine — returned on time.");
            }
        } catch (Exception e) {
            finePreviewLabel.setText("Could not calculate fine.");
        }
    }

    // ── Core return logic ─────────────────────────────────────
    private void returnBook() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to return.");
            return;
        }

        int    issueID    = (int)    model.getValueAt(row, 0);
        String memberName = (String) model.getValueAt(row, 1);
        String bookTitle  = (String) model.getValueAt(row, 2);
        String dueDateStr = (String) model.getValueAt(row, 4);

        LocalDate dueDate;
        try {
            dueDate = LocalDate.parse(dueDateStr);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid due date in record.");
            return;
        }

        LocalDate today    = LocalDate.now();
        long overdueDays   = Math.max(0, ChronoUnit.DAYS.between(dueDate, today));
        double fineAmount  = overdueDays * 10.0;

        String confirmMsg = fineAmount > 0
            ? String.format("Return \"%s\" from %s?\n\nOverdue by %d day(s).\nFine: Rs. %.0f",
                bookTitle, memberName, overdueDays, fineAmount)
            : String.format("Return \"%s\" from %s?\n\nNo fine — returned on time.", bookTitle, memberName);

        int choice = JOptionPane.showConfirmDialog(this, confirmMsg,
            "Confirm Return", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getSQLite()) {
            con.setAutoCommit(false);

            // 1. Update IssuedBooks: set ReturnDate and Status
            PreparedStatement ps1 = con.prepareStatement(
                "UPDATE IssuedBooks SET ReturnDate = ?, Status = 'Returned' WHERE IssueID = ?"
            );
            ps1.setString(1, today.toString());
            ps1.setInt(2, issueID);
            ps1.executeUpdate();

            // 2. Restore book availability
            PreparedStatement ps2 = con.prepareStatement(
                "UPDATE Books SET Available = 1 WHERE BookID = " +
                "(SELECT BookID FROM IssuedBooks WHERE IssueID = ?)"
            );
            ps2.setInt(1, issueID);
            ps2.executeUpdate();

            // 3. Insert fine record (always, for audit trail)
            PreparedStatement ps3 = con.prepareStatement(
                "INSERT OR REPLACE INTO Fines " +
                "(IssueID, MemberName, BookTitle, OverdueDays, FineAmount, PaidStatus, CreatedDate) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            ps3.setInt(1, issueID);
            ps3.setString(2, memberName);
            ps3.setString(3, bookTitle);
            ps3.setLong(4, overdueDays);
            ps3.setDouble(5, fineAmount);
            ps3.setString(6, fineAmount > 0 ? "Unpaid" : "N/A");
            ps3.setString(7, today.toString());
            ps3.executeUpdate();

            con.commit();

            String result = fineAmount > 0
                ? String.format("Book returned.\nFine of Rs. %.0f has been recorded as Unpaid.", fineAmount)
                : "Book returned successfully! No fine.";
            JOptionPane.showMessageDialog(this, result);

            loadIssuedBooks();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Return failed: " + ex.getMessage());
        }
    }

    // ── View all fines in a popup table ──────────────────────
    private void viewFines() {
        JFrame finesFrame = new JFrame("All Fines");
        finesFrame.setSize(700, 400);
        finesFrame.setLocationRelativeTo(null);

        String[] cols = {"FineID", "Member", "Book", "Overdue Days", "Fine (Rs.)", "Status", "Date"};
        DefaultTableModel fineModel = new DefaultTableModel(cols, 0);

        try (Connection con = DBConnection.getSQLite();
             ResultSet rs = con.createStatement().executeQuery(
                 "SELECT * FROM Fines ORDER BY CreatedDate DESC")) {

            while (rs.next()) {
                fineModel.addRow(new Object[]{
                    rs.getInt("FineID"),
                    rs.getString("MemberName"),
                    rs.getString("BookTitle"),
                    rs.getInt("OverdueDays"),
                    String.format("Rs. %.0f", rs.getDouble("FineAmount")),
                    rs.getString("PaidStatus"),
                    rs.getString("CreatedDate")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading fines: " + ex.getMessage());
        }

        JTable finesTable = new JTable(fineModel);
        finesTable.getTableHeader().setBackground(new Color(243, 156, 18));
        finesTable.getTableHeader().setForeground(Color.WHITE);
        finesTable.setRowHeight(25);

        finesFrame.add(new JScrollPane(finesTable));
        finesFrame.setVisible(true);
    }

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        return btn;
    }

    public static void main(String[] args) {
        DBConnection.initSQLiteTables();
        new ReturnBook();
    }
}
