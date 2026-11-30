import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MemberList extends JFrame {

    JTable table;
    DefaultTableModel model;

    public MemberList() {
        setTitle("Member Management");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("Member Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Name", "Email", "Phone", "Address", "Registration Date"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);

        // Style table header like Book Management
        JTableHeader tableHeader = table.getTableHeader();
        tableHeader.setBackground(new Color(52, 152, 219));
        tableHeader.setForeground(Color.WHITE);
        tableHeader.setFont(new Font("Arial", Font.BOLD, 12));

        table.setRowHeight(25);
        table.setGridColor(new Color(200, 200, 200));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Color.WHITE);

        JButton addBtn = new JButton("Add Member");
        addBtn.setBackground(new Color(52, 152, 219));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // Load data
        loadMembers();

        // Button actions
        addBtn.addActionListener(e -> {
            new MemberForm();
        });

        deleteBtn.addActionListener(e -> deleteMember());

        setVisible(true);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:sqlserver://DESKTOP-ABDULLA\\SQLEXPRESS;databaseName=LibraryDB;encrypt=true;trustServerCertificate=true;",
            "sa", "Admin123"
        );
    }

    private void loadMembers() {
        model.setRowCount(0);
        try {
            Connection con = getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM Members");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("MemberID"),
                    rs.getString("Name"),
                    rs.getString("Email"),
                    rs.getString("Phone"),
                    rs.getString("Address"),
                    rs.getString("RegistrationDate")
                });
            }
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete!");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this member?");
        if (confirm == 0) {
            try {
                Connection con = getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM Members WHERE MemberID = ?");
                ps.setInt(1, id);
                ps.executeUpdate();
                loadMembers();
                JOptionPane.showMessageDialog(this, "Member deleted successfully!");
                con.close();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new MemberList();
    }
}