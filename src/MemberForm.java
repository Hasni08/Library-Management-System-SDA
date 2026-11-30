import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class MemberForm extends JFrame {

    JTextField nameField, emailField, phoneField, addressField;

    public MemberForm() {
        setTitle("Member Registration");
        setSize(400, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("Member Registration");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Form Panel
        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        form.setBackground(Color.WHITE);

        form.add(new JLabel("Name:"));
        nameField = new JTextField();
        form.add(nameField);

        form.add(new JLabel("Email:"));
        emailField = new JTextField();
        form.add(emailField);

        form.add(new JLabel("Phone:"));
        phoneField = new JTextField();
        form.add(phoneField);

        form.add(new JLabel("Address:"));
        addressField = new JTextField();
        form.add(addressField);

        JButton addBtn = new JButton("Register Member");
        addBtn.setBackground(new Color(52, 152, 219));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        form.add(new JLabel());
        form.add(addBtn);

        add(form, BorderLayout.CENTER);

        addBtn.addActionListener(e -> registerMember());

        setVisible(true);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            "jdbc:sqlserver://DESKTOP-ABDULLA\\SQLEXPRESS;databaseName=LibraryDB;encrypt=true;trustServerCertificate=true;",
            "sa", "Admin123"
        );
    }

    private void registerMember() {
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String address = addressField.getText();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields!");
            return;
        }

        try {
            Connection con = getConnection();
            String query = "INSERT INTO Members (Name, Email, Phone, Address, RegistrationDate) VALUES (?, ?, ?, ?, GETDATE())";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, address);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Member registered successfully!");
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            addressField.setText("");
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new MemberForm();
    }
}