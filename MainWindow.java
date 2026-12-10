import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.*;

public class MainWindow extends JFrame {
    private static final String DEMO_PASSWORD = "demo1234";

    private BookmarkBook book;
    private Bookmark currentBookmark;
    private boolean unlocked;
    private boolean updating;
    private CardLayout cards;
    private JPanel container;

    private JPasswordField txtLoginPass;
    private JLabel lblLoginError;

    private JComboBox<String> cmbCollection;
    private JTextField txtSearch;
    private JComboBox<String> cmbCategory;
    private JCheckBox chkRecent;
    private DefaultListModel<Bookmark> listModel;
    private JList<Bookmark> lstBookmarks;

    private JTextField txtName;
    private JTextField txtCategory;
    private JTextField txtUrl;
    private JTextArea txtNotes;
    private JTextField txtUser;
    private JTextField txtPass;
    private JLabel lblModified;
    private JPanel viewButtons;
    private JPanel editButtons;

    public MainWindow(BookmarkBook book) {
        this.book = book;
        this.unlocked = false;
        this.updating = false;

        setTitle("Bookmark Organizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 540);
        setLocationRelativeTo(null);

        cards = new CardLayout();
        container = new JPanel(cards);
        container.add(buildLockPanel(), "LOCK");
        container.add(buildListPanel(), "LIST");
        container.add(buildDetailPanel(), "DETAIL");

        add(container);
        cards.show(container, "LOCK");
    }

    private JPanel buildLockPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Bookmark Organizer"), gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Demo Password:"), gbc);

        txtLoginPass = new JPasswordField(16);
        gbc.gridx = 1;
        panel.add(txtLoginPass, gbc);

        JButton btnUnlock = new JButton("Unlock");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(btnUnlock, gbc);

        lblLoginError = new JLabel(" ");
        lblLoginError.setForeground(Color.RED);
        gbc.gridy = 3;
        panel.add(lblLoginError, gbc);

        ActionListener action = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                unlock(new String(txtLoginPass.getPassword()));
            }
        };
        btnUnlock.addActionListener(action);
        txtLoginPass.addActionListener(action);
        return panel;
    }

    private JPanel buildListPanel() {
        return new JPanel(new BorderLayout());
    }

    private JPanel buildDetailPanel() {
        return new JPanel(new BorderLayout());
    }

    public void unlock(String password) {
        if (DEMO_PASSWORD.equals(password)) {
            unlocked = true;
            txtLoginPass.setText("");
            lblLoginError.setText(" ");
            refreshList();
            cards.show(container, "LIST");
        } else {
            lblLoginError.setText("Incorrect password.");
            txtLoginPass.setText("");
        }
    }

    public void lock() {
        unlocked = false;
        txtLoginPass.setText("");
        lblLoginError.setText(" ");
        cards.show(container, "LOCK");
    }

    public boolean isUnlocked() {
        return unlocked;
    }

    public void refreshList() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                BookmarkStore store = new TextFileStore("bookmarks.txt");
                BookmarkBook book = new BookmarkBook(store);
                MainWindow window = new MainWindow(book);
                window.setVisible(true);
            }
        });
    }
}
