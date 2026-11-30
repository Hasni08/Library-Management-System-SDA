import javax.swing.*;
import java.awt.*;

/**
 * MainMenu — Entry point for the Library Management System
 * Calls DBConnection.initSQLiteTables() on startup to ensure
 * Abdullah's SQLite tables (Books, IssuedBooks, Fines) exist.
 */
public class MainMenu extends JFrame {

    public MainMenu() {
        setTitle("Library Management System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JPanel header = new JPanel();
        header.setBackground(new Color(44, 62, 80));
        JLabel title = new JLabel("Library Management System");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        header.add(title);
        add(header, BorderLayout.NORTH);

        // Buttons Panel
        JPanel panel = new JPanel(new GridLayout(3, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        panel.setBackground(Color.WHITE);

        JButton bookBtn   = makeBtn("Book Management",   new Color(52, 152, 219));
        JButton memberBtn = makeBtn("Member Management", new Color(52, 152, 219));
        JButton issueBtn  = makeBtn("Issue Book",        new Color(46, 204, 113));
        JButton returnBtn = makeBtn("Return Book",       new Color(231, 76, 60));
        JButton fineBtn   = makeBtn("View Fines",        new Color(243, 156, 18));

        panel.add(bookBtn);
        panel.add(memberBtn);
        panel.add(issueBtn);
        panel.add(returnBtn);
        panel.add(fineBtn);
        panel.add(new JLabel());

        add(panel, BorderLayout.CENTER);

        // Button actions
        memberBtn.addActionListener(e -> new MemberList());
        issueBtn.addActionListener(e  -> new IssueBook());
        returnBtn.addActionListener(e -> new ReturnBook());
        fineBtn.addActionListener(e   -> new ReturnBook()); // opens ReturnBook which has "View All Fines"

        setVisible(true);
    }

    private JButton makeBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        return btn;
    }

    public static void main(String[] args) {
        // Initialize SQLite tables (creates library.db if not exists)
        DBConnection.initSQLiteTables();
        new MainMenu();
    }
}
