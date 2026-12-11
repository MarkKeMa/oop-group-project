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
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel top = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel colBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        colBar.add(new JLabel("View:"));
        cmbCollection = new JComboBox<String>();
        cmbCollection.addItem("All Bookmarks");
        colBar.add(cmbCollection);

        JButton btnNewCol = new JButton("New Collection");
        JButton btnDelCol = new JButton("Delete Collection");
        JButton btnAddToCol = new JButton("Add to Collection");
        JButton btnRemFromCol = new JButton("Remove from Collection");
        JButton btnLock = new JButton("Lock");
        colBar.add(btnNewCol);
        colBar.add(btnDelCol);
        colBar.add(btnLock);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterBar.add(new JLabel("Search:"));
        txtSearch = new JTextField(16);
        filterBar.add(txtSearch);

        filterBar.add(new JLabel("Category:"));
        cmbCategory = new JComboBox<String>();
        cmbCategory.addItem("All");
        filterBar.add(cmbCategory);

        chkRecent = new JCheckBox("Most Recent First");
        filterBar.add(chkRecent);

        top.add(colBar);
        top.add(filterBar);
        panel.add(top, BorderLayout.NORTH);

        listModel = new DefaultListModel<Bookmark>();
        lstBookmarks = new JList<Bookmark>(listModel);
        lstBookmarks.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(lstBookmarks), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("Add Bookmark");
        bottom.add(btnAddToCol);
        bottom.add(btnRemFromCol);
        bottom.add(btnAdd);
        panel.add(bottom, BorderLayout.SOUTH);

        ActionListener refreshAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!updating) {
                    refreshList();
                }
            }
        };
        cmbCollection.addActionListener(refreshAction);
        cmbCategory.addActionListener(refreshAction);
        chkRecent.addActionListener(refreshAction);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!updating) {
                    refreshList();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!updating) {
                    refreshList();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!updating) {
                    refreshList();
                }
            }
        });

        lstBookmarks.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int idx = lstBookmarks.locationToIndex(e.getPoint());
                if (idx >= 0) {
                    Rectangle r = lstBookmarks.getCellBounds(idx, idx);
                    if (r != null && r.contains(e.getPoint())) {
                        openDetails(listModel.getElementAt(idx));
                    }
                }
            }
        });

        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openAddForm();
            }
        });
        btnNewCol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                createCollection();
            }
        });
        btnDelCol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCollection();
            }
        });
        btnAddToCol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addToCollection();
            }
        });
        btnRemFromCol.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                removeFromCollection();
            }
        });
        btnLock.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lock();
            }
        });

        return panel;
    }

    private JPanel buildDetailPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.anchor = GridBagConstraints.NORTHWEST;

        txtName = new JTextField(28);
        txtCategory = new JTextField(28);
        txtUrl = new JTextField(28);
        txtNotes = new JTextArea(6, 28);
        txtNotes.setLineWrap(true);
        txtNotes.setWrapStyleWord(true);
        txtUser = new JTextField(28);
        txtPass = new JTextField(28);
        lblModified = new JLabel("-");

        String[] labels = {"Name (*):", "Category (*):", "URL:", "Notes:", "Test Username:", "Test Password:", "Last Modified:"};
        JComponent[] inputs = {txtName, txtCategory, txtUrl, new JScrollPane(txtNotes), txtUser, txtPass, lblModified};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0.0;
            gbc.weighty = 0.0;
            form.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.fill = i == 3 ? GridBagConstraints.BOTH : GridBagConstraints.HORIZONTAL;
            gbc.weighty = i == 3 ? 1.0 : 0.0;
            form.add(inputs[i], gbc);
        }
        panel.add(form, BorderLayout.CENTER);

        viewButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnBack = new JButton("Back");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Delete");
        viewButtons.add(btnBack);
        viewButtons.add(btnEdit);
        viewButtons.add(btnDelete);

        editButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnSave = new JButton("Save");
        JButton btnCancel = new JButton("Cancel");
        editButtons.add(btnSave);
        editButtons.add(btnCancel);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(viewButtons);
        south.add(editButtons);
        panel.add(south, BorderLayout.SOUTH);

        btnBack.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                backToList();
            }
        });
        btnEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startEdit();
            }
        });
        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteCurrentBookmark();
            }
        });
        btnSave.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveBookmark();
            }
        });
        btnCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelEdit();
            }
        });

        return panel;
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
        String selectedCol = cmbCollection.getSelectedItem() == null
                ? "All Bookmarks" : cmbCollection.getSelectedItem().toString();
        String selectedCat = cmbCategory.getSelectedItem() == null
                ? "All" : cmbCategory.getSelectedItem().toString();

        updating = true;
        cmbCollection.removeAllItems();
        cmbCollection.addItem("All Bookmarks");
        List<String> colNames = book.getCollectionNames();
        for (String name : colNames) {
            cmbCollection.addItem(name);
        }
        cmbCollection.setSelectedItem(colNames.contains(selectedCol) ? selectedCol : "All Bookmarks");

        cmbCategory.removeAllItems();
        cmbCategory.addItem("All");
        List<String> cats = book.getCategories();
        for (String cat : cats) {
            cmbCategory.addItem(cat);
        }
        cmbCategory.setSelectedItem(cats.contains(selectedCat) ? selectedCat : "All");
        updating = false;

        String activeCol = cmbCollection.getSelectedItem().toString();
        String activeCat = cmbCategory.getSelectedItem().toString();
        List<Bookmark> items = book.queryBookmarks(activeCol, txtSearch.getText(), activeCat, chkRecent.isSelected());
        listModel.clear();
        for (Bookmark b : items) {
            listModel.addElement(b);
        }
    }

    public void openAddForm() {
        currentBookmark = null;
        txtName.setText("");
        txtCategory.setText("");
        txtUrl.setText("");
        txtNotes.setText("");
        txtUser.setText("");
        txtPass.setText("");
        lblModified.setText("Not saved yet");
        setFormEditable(true);
        cards.show(container, "DETAIL");
    }

    public void openDetails(Bookmark b) {
        currentBookmark = b;
        txtName.setText(b.getName());
        txtCategory.setText(b.getCategory());
        txtUrl.setText(b.getUrl());
        txtNotes.setText(b.getNotes());
        txtUser.setText(b.getUsername());
        txtPass.setText(b.getPassword());
        lblModified.setText(b.getFormattedTime());
        setFormEditable(false);
        cards.show(container, "DETAIL");
    }

    public void startEdit() {
        setFormEditable(true);
    }

    public void cancelEdit() {
        if (currentBookmark == null) {
            backToList();
        } else {
            openDetails(currentBookmark);
        }
    }

    public void saveBookmark() {
        String name = txtName.getText();
        String cat = txtCategory.getText();
        if (name.trim().isEmpty() || cat.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and category are required.");
            return;
        }
        if (currentBookmark == null) {
            book.addBookmark(name, cat, txtUrl.getText(), txtNotes.getText(), txtUser.getText(), txtPass.getText());
            backToList();
        } else {
            book.updateBookmark(currentBookmark.getId(), name, cat, txtUrl.getText(), txtNotes.getText(), txtUser.getText(), txtPass.getText());
            openDetails(currentBookmark);
        }
    }

    public void deleteCurrentBookmark() {
        if (currentBookmark == null) {
            return;
        }
        int ans = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + currentBookmark.getName() + "\" everywhere?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (ans == JOptionPane.YES_OPTION) {
            book.deleteBookmark(currentBookmark.getId());
            backToList();
        }
    }

    public void backToList() {
        refreshList();
        cards.show(container, "LIST");
    }

    public void createCollection() {
        String name = JOptionPane.showInputDialog(this, "Collection name:");
        if (name == null) {
            return;
        }
        if (book.createCollection(name)) {
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please enter a new collection name.");
        }
    }

    public void deleteCollection() {
        String col = cmbCollection.getSelectedItem().toString();
        if (col.equals("All Bookmarks")) {
            JOptionPane.showMessageDialog(this, "Select a collection first.");
            return;
        }
        book.deleteCollection(col);
        refreshList();
    }

    public void addToCollection() {
        String col = cmbCollection.getSelectedItem().toString();
        if (col.equals("All Bookmarks")) {
            JOptionPane.showMessageDialog(this, "Select a collection first.");
            return;
        }
        List<Bookmark> all = book.getAllBookmarks();
        if (all.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No saved bookmarks available.");
            return;
        }
        Bookmark[] choices = all.toArray(new Bookmark[0]);
        Bookmark picked = (Bookmark) JOptionPane.showInputDialog(
                this,
                "Choose a bookmark to add:",
                "Add to Collection",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );
        if (picked == null) {
            return;
        }
        if (book.addBookmarkToCollection(col, picked.getId())) {
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "That bookmark is already in this collection.");
        }
    }

    public void removeFromCollection() {
        String col = cmbCollection.getSelectedItem().toString();
        if (col.equals("All Bookmarks")) {
            JOptionPane.showMessageDialog(this, "Select a collection first.");
            return;
        }
        List<Bookmark> members = book.queryBookmarks(col, "", "All", false);
        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(this, "This collection has no bookmarks.");
            return;
        }
        Bookmark[] choices = members.toArray(new Bookmark[0]);
        Bookmark picked = (Bookmark) JOptionPane.showInputDialog(
                this,
                "Choose a bookmark to remove:",
                "Remove from Collection",
                JOptionPane.PLAIN_MESSAGE,
                null,
                choices,
                choices[0]
        );
        if (picked == null) {
            return;
        }
        book.removeBookmarkFromCollection(col, picked.getId());
        refreshList();
    }

    private void setFormEditable(boolean editable) {
        txtName.setEditable(editable);
        txtCategory.setEditable(editable);
        txtUrl.setEditable(editable);
        txtNotes.setEditable(editable);
        txtUser.setEditable(editable);
        txtPass.setEditable(editable);
        viewButtons.setVisible(!editable);
        editButtons.setVisible(editable);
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
