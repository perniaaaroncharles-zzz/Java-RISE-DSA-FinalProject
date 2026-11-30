import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.awt.geom.RoundRectangle2D;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.border.Border;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.ImageIcon;

public class App {
    private static final String DATA_FILE = "unilost_data.csv";
    private static final String IMAGE_DIRECTORY = "unilost_images";
    private static final Color NAVY = new Color(16, 43, 69);
    static final Color TEAL = new Color(20, 163, 160);
    static final Color BLUE = new Color(52, 120, 209);
    private static final Color CANVAS = new Color(239, 246, 248);
    private static final Color INK = new Color(26, 48, 65);
    static final Color MUTED = new Color(111, 132, 145);
    private static final String[] COLLEGES = {
        "College of Allied Health Sciences (CAHS)",
        "College of Arts and Social Sciences (CASS)",
        "College of Business and Accountancy (CBA)",
        "College of Criminal Justice Education (CCJE)",
        "College of Education (COEd)",
        "College of Engineering (COE)",
        "College of Environmental Studies (CES)",
        "College of Governance (CoG)",
        "College of Industrial Technology (CIT)",
        "College of Information and Computing Sciences (CICS)"
    };
    private static final String PROGRAM_NOT_RECORDED = "Not recorded (existing report)";
    final ItemStack mainStack = new ItemStack();
    final ItemStack tempStack = new ItemStack();
    private final ItemStack displayStack = new ItemStack();
    final ItemStack archiveStack = new ItemStack();
    final ItemStack deletedStack = new ItemStack();
    private final ItemStack undoStack = new ItemStack();
    private final JTextField reporterField = new JTextField(18);
    private final JTextField studentIdField = new JTextField(18);
    private final JComboBox<String> collegeCombo = new JComboBox<>();
    private final JComboBox<String> programCombo = new JComboBox<>();
    private final JTextField contactField = new JTextField(18);
    private final JTextField itemNameField = new JTextField(18);
    private final JTextArea descriptionArea = new JTextArea(3, 18);
    private final JComboBox<String> reportTypeCombo = new JComboBox<>();
    private final JComboBox<String> categoryCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(currentTimestamp(), 18);
    private final JTextField locationField = new JTextField(18);
    private final JComboBox<String> statusCombo = new JComboBox<>();
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> categoryFilter = new JComboBox<>();
    private final JComboBox<String> statusFilter = new JComboBox<>();
    private final JComboBox<String> reportTypeFilter = new JComboBox<>();
    private final JLabel imagePreview = new JLabel("No item photo selected", SwingConstants.CENTER);
    JFrame frame;
    private JPanel pageHost;
    private JPanel reportFormPage;
    private JPanel navigationPanel;
    private String reportReturnPage = "Dashboard";
    private CardLayout pageLayout;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private JLabel activeCountLabel;
    private JLabel returnedCountLabel;
    private JLabel deletedCountLabel;
    JComboBox<String> chartPeriod;
    private StatsChart statsChart;
    private String selectedId;
    private Path pendingImage;
    private long nextId = System.currentTimeMillis();
    private boolean loginAuthenticated;
    private BufferedImage brandImage;

private App() {
        addReportTypes(reportTypeCombo, false);
        addReportTypes(reportTypeFilter, true);
        addCategories(categoryCombo);
        addStatuses(statusCombo);
        collegeCombo.addItem("Select college");
        for (String college : COLLEGES) collegeCombo.addItem(college);
        programCombo.addItem("Select program");
        collegeCombo.addActionListener(e -> populatePrograms(null));
        try {
            brandImage = ImageIO.read(Paths.get("assets", "unilost-logo.png").toFile());
            if (brandImage == null) {
                throw new IOException("The logo file is not a supported image.");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Could not load assets\\unilost-logo.png:\\n" + e.getMessage(),
                "Logo loading error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String currentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private static String[] programsFor(String college) {
        if ("College of Allied Health Sciences (CAHS)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Nursing (BSN)",
                "Diploma in Midwifery / Bachelor of Science in Midwifery (BSM)"
            };
        }
        if ("College of Arts and Social Sciences (CASS)".equals(college)) {
            return new String[] {
                "Bachelor of Arts in Communication (BAC)",
                "Bachelor of Arts in English Language Studies (BAELS)",
                "Bachelor of Science in Social Work (BSSW)"
            };
        }
        if ("College of Business and Accountancy (CBA)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Accountancy (BSA)",
                "Bachelor of Science in Accounting Information System (BSAIS)",
                "Bachelor of Science in Business Administration (BSBA)",
                "Bachelor of Science in Entrepreneurship (BSEntrep)",
                "Bachelor of Science in Tourism Management (BSTM)"
            };
        }
        if ("College of Criminal Justice Education (CCJE)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Criminology (BSCrim)",
                "Bachelor of Science in Law Enforcement Administration (BSLEAD)"
            };
        }
        if ("College of Education (COEd)".equals(college)) {
            return new String[] {
                "Bachelor of Secondary Education (BSEd) – Majors in Sciences, Mathematics, and Social Studies",
                "Bachelor of Culture and Arts Education (BCAEd)",
                "Bachelor of Technology and Livelihood Education (BTLEd) – Major in Home Economics",
                "Certificate in Teachers Professional Education (CTPE)"
            };
        }
        if ("College of Engineering (COE)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Civil Engineering (BSCE)",
                "Bachelor of Science in Computer Engineering (BSCpE)",
                "Bachelor of Science in Electrical Engineering (BSEE)",
                "Bachelor of Science in Electronics Engineering (BSECE)",
                "Bachelor of Science in Mechanical Engineering (BSME)"
            };
        }
        if ("College of Environmental Studies (CES)".equals(college)) {
            return new String[] { "Bachelor of Science in Environmental Science (BSES)" };
        }
        if ("College of Governance (CoG)".equals(college)) {
            return new String[] { "Bachelor of Public Administration (BPA)" };
        }
        if ("College of Industrial Technology (CIT)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Industrial Technology (BIndTech) – Majors in Automotive, "
                    + "Architectural Drafting, Electrical, Culinary Arts, Mechanical, and Welding Technology"
            };
        }
        if ("College of Information and Computing Sciences (CICS)".equals(college)) {
            return new String[] {
                "Bachelor of Science in Information Systems (BSIS)",
                "Bachelor of Science in Information Technology (BSIT)"
            };
        }
        return new String[0];
    }

 private void populatePrograms(String preserveProgram) {
        if (programCombo == null) return;
        programCombo.removeAllItems();
        programCombo.addItem("Select program");
        String college = (String) collegeCombo.getSelectedItem();
        for (String program : programsFor(college)) programCombo.addItem(program);
        if (preserveProgram != null && !preserveProgram.isEmpty()) {
            boolean present = false;
            for (int i = 0; i < programCombo.getItemCount(); i++) {
                if (preserveProgram.equals(programCombo.getItemAt(i))) present = true;
            }
            if (!present) programCombo.addItem(preserveProgram);
            programCombo.setSelectedItem(preserveProgram);
        }
    }

    private static void addReportTypes(JComboBox<String> combo, boolean includeAll) {
        if (includeAll) combo.addItem("All types");
        combo.addItem("LOST");
        combo.addItem("FOUND");
    }

    private static void addCategories(JComboBox<String> combo) {
        combo.addItem("Electronics");
        combo.addItem("IDs & Cards");
        combo.addItem("Wallets & Purses");
        combo.addItem("Bags & Backpacks");
        combo.addItem("Clothing & Wearables");
        combo.addItem("Books & Notebooks");
        combo.addItem("Stationery");
        combo.addItem("Keys");
        combo.addItem("Tumblers & Bottles");
        combo.addItem("Miscellaneous");
    }

    private static void addStatuses(JComboBox<String> combo) {
        combo.addItem("Active");
        combo.addItem("Pending");
        combo.addItem("Claimed");
        combo.addItem("Returned");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configureTheme();
            App app = new App();
            if (app.authenticate()) {
                try {
                    app.start();
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null,
                        "The application could not start:\n" + e.getMessage(),
                        "Startup error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

private static void configureTheme() {
        UIManager.put("Panel.background", CANVAS);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", INK);
        UIManager.put("OptionPane.buttonBackground", TEAL);
        UIManager.put("OptionPane.buttonForeground", Color.WHITE);
        UIManager.put("Button.background", TEAL);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", new Color(160, 220, 216));
        UIManager.put("Button.select", new Color(11, 132, 132));
        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", INK);
        UIManager.put("TextField.caretForeground", TEAL);
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", INK);
        UIManager.put("PasswordField.caretForeground", TEAL);
        UIManager.put("TextArea.background", Color.WHITE);
        UIManager.put("TextArea.foreground", INK);
        UIManager.put("TextArea.caretForeground", TEAL);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", INK);
        UIManager.put("ComboBox.selectionBackground", TEAL);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background", Color.WHITE);
        UIManager.put("List.foreground", INK);
        UIManager.put("List.selectionBackground", new Color(210, 239, 237));
        UIManager.put("List.selectionForeground", NAVY);
        UIManager.put("PopupMenu.background", Color.WHITE);
        UIManager.put("PopupMenu.foreground", INK);
        UIManager.put("MenuItem.background", Color.WHITE);
        UIManager.put("MenuItem.foreground", INK);
        UIManager.put("MenuItem.selectionBackground", new Color(210, 239, 237));
        UIManager.put("MenuItem.selectionForeground", NAVY);
        UIManager.put("ToolTip.background", NAVY);
        UIManager.put("ToolTip.foreground", Color.WHITE);
        UIManager.put("FileChooser.background", CANVAS);
        UIManager.put("FileChooser.foreground", INK);
        UIManager.put("Label.foreground", INK);
        UIManager.put("ScrollPane.background", Color.WHITE);
        UIManager.put("Separator.foreground", new Color(224, 234, 237));
    }

    private boolean authenticate() {
        JTextField username = new JTextField(16);
        JPasswordField password = new JPasswordField(16);
        styleInput(username);
        styleInput(password);
        JPanel panel = RoundedStyle.panel(new BorderLayout(0, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(RoundedStyle.border(new Color(220, 232, 236), 18));
        JPanel banner = new JPanel(new BorderLayout(0, 5));
        banner.setBackground(NAVY);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(scaledBrandIcon(54, 54));
        brand.add(logo, BorderLayout.WEST);
        JLabel title = new JLabel("UniLost");
        title.setFont(new Font("Georgia", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Administrator access  ·  Marinduque State University");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(204, 225, 235));
        JPanel brandTitle = new JPanel(new BorderLayout(0, 3));
        brandTitle.setOpaque(false);
        brandTitle.add(title, BorderLayout.CENTER);
        brand.add(brandTitle, BorderLayout.CENTER);
        banner.add(brand, BorderLayout.NORTH);
        banner.add(subtitle, BorderLayout.SOUTH);
        panel.add(banner, BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        fields.setBorder(BorderFactory.createEmptyBorder(18, 22, 8, 22));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 5, 8, 5);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        JLabel usernameLabel = new JLabel("Administrator username");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fields.add(usernameLabel, c);
        c.gridx = 1;
        fields.add(username, c);
        c.gridx = 0;
        c.gridy = 1;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        fields.add(passwordLabel, c);
        c.gridx = 1;
        fields.add(password, c);
        panel.add(fields, BorderLayout.CENTER);

        JDialog login = new JDialog((JFrame) null, "UniLost Administrator Login", true);
        login.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        login.setContentPane(panel);
        JButton loginButton = primaryButton("Sign in");
        JButton cancelButton = secondaryButton("Exit");
        JPanel actions = new JPanel(new GridBagLayout());
        actions.setBackground(Color.WHITE);
        actions.setBorder(BorderFactory.createEmptyBorder(4, 18, 16, 18));
        GridBagConstraints actionConstraints = new GridBagConstraints();
        actionConstraints.gridx = 0;
        actionConstraints.weightx = 1;
        actionConstraints.anchor = GridBagConstraints.EAST;
        actionConstraints.insets = new Insets(0, 6, 0, 6);
        actions.add(cancelButton, actionConstraints);
        actionConstraints.gridx++;
        actions.add(loginButton, actionConstraints);
        panel.add(actions, BorderLayout.SOUTH);
        loginAuthenticated = false;
        loginButton.addActionListener(e -> {
            if ("Admin".equals(username.getText())
                && "12345".equals(new String(password.getPassword()))) {
                loginAuthenticated = true;
                login.dispose();
            } else {
                JOptionPane.showMessageDialog(login, "Invalid administrator credentials.",
                    "Login failed", JOptionPane.ERROR_MESSAGE);
                password.setText("");
                password.requestFocusInWindow();
            }
        });
        password.addActionListener(e -> loginButton.doClick());
        cancelButton.addActionListener(e -> login.dispose());
        login.getRootPane().setDefaultButton(loginButton);
        login.pack();
        login.setMinimumSize(new Dimension(520, 265));
        login.setLocationRelativeTo(null);
        login.setVisible(true);
        return loginAuthenticated;
    }

    private ImageIcon scaledBrandIcon(int width, int height) {
        if (brandImage == null) return null;
        double scale = Math.min((double) width / brandImage.getWidth(), (double) height / brandImage.getHeight());
        return new ImageIcon(brandImage.getScaledInstance(
            Math.max(1, (int) (brandImage.getWidth() * scale)),
            Math.max(1, (int) (brandImage.getHeight() * scale)),
            java.awt.Image.SCALE_SMOOTH
        ));
    }

    private void start() {
        try {
            loadData();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Could not load " + DATA_FILE + ":\n" + e.getMessage(),
                "Data loading error", JOptionPane.ERROR_MESSAGE);
        }
        buildWindow();
        refreshPage();
        frame.setVisible(true);
    }

    private void buildWindow() {
        frame = new JFrame("UniLost | Marinduque State University");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1120, 720));
        frame.setSize(1450, 900);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS);
        root.add(buildSidebar(), BorderLayout.WEST);
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(CANVAS);
        main.add(buildHeader(), BorderLayout.NORTH);
        main.add(buildMainContent(), BorderLayout.CENTER);
        root.add(main, BorderLayout.CENTER);
        frame.setContentPane(root);

        frame.addWindowListener(new WindowCloseHandler(this));
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(255, 255, 255, 220), 18),
            BorderFactory.createEmptyBorder(18, 28, 16, 28)
        ));
        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.setOpaque(false);
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Georgia", Font.BOLD, 25));
        pageTitle.setForeground(INK);
        pageSubtitle = new JLabel("A clear view of your campus lost and found.");
        pageSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pageSubtitle.setForeground(MUTED);
        titles.add(pageTitle, BorderLayout.NORTH);
        titles.add(pageSubtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.WEST);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setOpaque(false);
        searchField.setToolTipText("Search item names and descriptions");
        categoryFilter.addItem("All categories");
        addCategories(categoryFilter);
        statusFilter.addItem("All statuses");
        addStatuses(statusFilter);
        searchField.getDocument().addDocumentListener(new RefreshingDocumentListener(this::refreshPage));
        categoryFilter.addActionListener(e -> refreshPage());
        statusFilter.addActionListener(e -> refreshPage());
        styleInput(searchField);
        styleInput(categoryFilter);
        styleInput(statusFilter);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 5, 0, 5);
        c.gridx = 0;
        controls.add(searchField, c);
        c.gridx++;
        controls.add(categoryFilter, c);
        c.gridx++;
        controls.add(statusFilter, c);
        c.gridx++;
        JButton searchButton = primaryButton("Search");
        searchButton.addActionListener(e -> refreshPage());
        controls.add(searchButton, c);
        c.gridx++;
        JButton clearFilters = secondaryButton("Clear");
        clearFilters.setToolTipText("Clear keyword, category, and status filters");
        clearFilters.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            refreshPage();
        });
        controls.add(clearFilters, c);
        c.gridx++;
        JButton undoButton = secondaryButton("Undo");
        undoButton.addActionListener(e -> undoLastChange());
        controls.add(undoButton, c);
        header.add(controls, BorderLayout.EAST);
        updateNavigationButtons();
        return header;
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 18));
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 18, 16));
        JPanel top = new JPanel(new BorderLayout(0, 26));
        top.setOpaque(false);
        JPanel brand = new JPanel(new BorderLayout(10, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(scaledBrandIcon(46, 46));
        brand.add(logo, BorderLayout.WEST);
        JLabel brandText = new JLabel("<html><b style='font-size:18pt'>UniLost</b>"
            + "<br><span style='color:#b7d5e0;font-size:9pt'>MSU Lost &amp; Found</span></html>");
        brandText.setForeground(Color.WHITE);
        brandText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brand.add(brandText, BorderLayout.CENTER);
        top.add(brand, BorderLayout.NORTH);
        navigationPanel = new JPanel(new GridBagLayout());
        navigationPanel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(3, 0, 3, 0);
        addNavigationButton(navigationPanel, c, "⌂", "Dashboard");
        c.gridy++;
        addNavigationButton(navigationPanel, c, "▦", "All items");
        c.gridy++;
        addNavigationButton(navigationPanel, c, "↩", "Returned history");
        c.gridy++;
        addNavigationButton(navigationPanel, c, "⌫", "Deleted history");
        c.gridy++;
        JButton addButton = primaryButton("+   New report");
        addButton.setForeground(Color.WHITE);
        addButton.addActionListener(e -> openReportDialog(false));
        c.insets = new Insets(14, 0, 3, 0);
        navigationPanel.add(addButton, c);
        top.add(navigationPanel, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridBagLayout());
        bottom.setOpaque(false);
        JButton clearHistory = RoundedStyle.button("Clear history...");
        clearHistory.setForeground(new Color(228, 238, 245));
        clearHistory.setBackground(new Color(32, 63, 88));
        clearHistory.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        clearHistory.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        clearHistory.addActionListener(e -> clearHistoryProtected());
        GridBagConstraints bottomConstraints = new GridBagConstraints();
        bottomConstraints.gridx = 0;
        bottomConstraints.gridy = 0;
        bottomConstraints.weightx = 1;
        bottomConstraints.fill = GridBagConstraints.HORIZONTAL;
        bottom.add(clearHistory, bottomConstraints);
        JLabel user = new JLabel("<html><b>Desk Administrator</b><br><span style='color:#b7d5e0'>"
            + "Marinduque State University</span></html>");
        user.setForeground(Color.WHITE);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bottomConstraints.gridy++;
        bottomConstraints.insets = new Insets(18, 4, 0, 0);
        bottom.add(user, bottomConstraints);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavigationButton(JPanel navigation, GridBagConstraints c, String glyph, String page) {
        JButton button = RoundedStyle.button(glyph + "    " + page);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.putClientProperty("navigationPage", page);
        button.getModel().addChangeListener(event -> styleNavigationButton(button, page));
        styleNavigationButton(button, page);
        button.addActionListener(e -> showPage(page));
        navigation.add(button, c);
    }

    private void updateNavigationButtons() {
        if (navigationPanel == null) return;
        for (Component component : navigationPanel.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;
                Object page = button.getClientProperty("navigationPage");
                if (page instanceof String) styleNavigationButton(button, (String) page);
            }
        }
    }

private void styleNavigationButton(JButton button, String page) {
        boolean selected = pageTitle != null && page.equals(pageTitle.getText());
        boolean hovered = button.getModel().isRollover();
        button.setOpaque(true);
        button.setBackground(selected
            ? new Color(31, 78, 101)
            : hovered ? new Color(27, 65, 87) : NAVY);
        button.setForeground(selected ? Color.WHITE : new Color(208, 225, 233));
        button.setBorder(selected
            ? BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 3, 0, 0, TEAL),
                BorderFactory.createEmptyBorder(12, 9, 12, 8))
            : BorderFactory.createEmptyBorder(12, 12, 12, 8));
    }

    private JPanel buildMainContent() {
        pageLayout = new CardLayout();
        statsChart = new StatsChart(this);
        pageHost = new JPanel(pageLayout);
        pageHost.setBackground(CANVAS);
        pageHost.setBorder(BorderFactory.createEmptyBorder(16, 26, 22, 26));
        pageHost.add(buildDashboardPage(), "Dashboard");
        pageHost.add(buildRecordsPage("All items", "all"), "All items");
        pageHost.add(buildRecordsPage("Returned history", "returned"), "Returned history");
        pageHost.add(buildRecordsPage("Deleted history", "deleted"), "Deleted history");
        pageHost.setBackground(CANVAS);
        return pageHost;
    }

    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(CANVAS);
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        JPanel welcome = new JPanel(new BorderLayout(0, 4));
        welcome.setOpaque(false);
        JLabel greeting = new JLabel("Good day, Welcome!");
        greeting.setFont(new Font("Georgia", Font.BOLD, 21));
        greeting.setForeground(INK);
        JLabel date = new JLabel(LocalDate.now().toString() + "   ·   Your campus items at a glance");
        date.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        date.setForeground(MUTED);
        welcome.add(greeting, BorderLayout.NORTH);
        welcome.add(date, BorderLayout.SOUTH);
        top.add(welcome, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridBagLayout());
        metrics.setOpaque(false);
        activeCountLabel = new JLabel("0");
        returnedCountLabel = new JLabel("0");
        deletedCountLabel = new JLabel("0");
        addMetric(metrics, 0, "Active reports", activeCountLabel, "Currently in the search pool", TEAL);
        addMetric(metrics, 1, "Returned items", returnedCountLabel, "Resolved and archived", BLUE);
        addMetric(metrics, 2, "Deleted history", deletedCountLabel, "Retained for review", new Color(232, 153, 86));
        top.add(metrics, BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);
        JPanel dashboardContent = new JPanel(new BorderLayout(0, 14));
        dashboardContent.setOpaque(false);
        dashboardContent.add(buildChartPanel(), BorderLayout.NORTH);
        dashboardContent.add(buildLatestItemsPanel(), BorderLayout.CENTER);
        page.add(dashboardContent, BorderLayout.CENTER);
        return page;
    }

    private void addMetric(JPanel panel, int column, String title, JLabel value, String note, Color accent) {
        JPanel card = RoundedStyle.panel(new BorderLayout(0, 9));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(224, 234, 237), 16),
            BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
            )
        ));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(MUTED);
        value.setFont(new Font("Georgia", Font.BOLD, 31));
        value.setForeground(INK);
        JLabel caption = new JLabel(note);
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        caption.setForeground(MUTED);
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, column == 0 ? 0 : 9, 0, column == 2 ? 0 : 9);
        panel.add(card, c);
    }

private JPanel buildChartPanel() {
        JPanel panel = sectionPanel();
        panel.setLayout(new BorderLayout(12, 8));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Lost & returned trends");
        title.setFont(new Font("Georgia", Font.BOLD, 17));
        title.setForeground(INK);
        JLabel caption = new JLabel("Reports recorded over time");
        caption.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        caption.setForeground(MUTED);
        JPanel labels = new JPanel(new BorderLayout(0, 3));
        labels.setOpaque(false);
        labels.add(title, BorderLayout.NORTH);
        labels.add(caption, BorderLayout.SOUTH);
        heading.add(labels, BorderLayout.WEST);
        chartPeriod = new JComboBox<>();
        chartPeriod.addItem("Weekly");
        chartPeriod.addItem("Monthly");
        styleInput(chartPeriod);
        chartPeriod.addActionListener(e -> {
            if (statsChart != null) statsChart.repaint();
        });
        heading.add(chartPeriod, BorderLayout.EAST);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(statsChart, BorderLayout.CENTER);
        JPanel legend = new JPanel(new GridBagLayout());
        legend.setOpaque(false);
        JLabel lostKey = legendItem("Lost reports", TEAL);
        JLabel returnedKey = legendItem("Returned items", BLUE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 18);
        legend.add(lostKey, c);
        c.gridx++;
        legend.add(returnedKey, c);
        panel.add(legend, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(700, 230));
        return panel;
    }

    private JLabel legendItem(String title, Color color) {
        JLabel label = new JLabel("●  " + title);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

 private JPanel buildLatestItemsPanel() {
        JPanel panel = sectionPanel();
        panel.setLayout(new BorderLayout(0, 12));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Latest active reports");
        title.setFont(new Font("Georgia", Font.BOLD, 17));
        title.setForeground(INK);
        JButton viewAll = new JButton("View all  →");
        viewAll.setBorderPainted(false);
        viewAll.setContentAreaFilled(false);
        viewAll.setForeground(BLUE);
        viewAll.addActionListener(e -> showPage("All items"));
        heading.add(title, BorderLayout.WEST);
        heading.add(viewAll, BorderLayout.EAST);
        panel.add(heading, BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridBagLayout());
        cards.setOpaque(false);
        panel.add(cards, BorderLayout.CENTER);
        latestCards = cards;
        return panel;
    }

private JPanel latestCards;

    private JPanel buildRecordsPage(String title, String scope) {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(CANVAS);
        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Georgia", Font.BOLD, 20));
        label.setForeground(INK);
        String noteText = "all".equals(scope)
            ? "Choose LOST or FOUND. Select a card to view its photo and full report."
            : "Select a card to view its photo and full report details.";
        JLabel note = new JLabel(noteText);
        note.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        note.setForeground(MUTED);
        JPanel headingText = new JPanel(new BorderLayout(0, 4));
        headingText.setOpaque(false);
        headingText.add(label, BorderLayout.NORTH);
        headingText.add(note, BorderLayout.SOUTH);
        heading.add(headingText, BorderLayout.CENTER);
        if ("all".equals(scope)) {
            styleInput(reportTypeFilter);
            reportTypeFilter.setToolTipText("Show all item types, only lost items, or only found items");
            reportTypeFilter.addActionListener(e -> refreshPage());
            heading.add(reportTypeFilter, BorderLayout.EAST);
        }
        page.add(heading, BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridBagLayout());
        cards.setBackground(CANVAS);
        JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(CANVAS);
        page.add(scroll, BorderLayout.CENTER);
        if ("all".equals(scope)) allCards = cards;
        else if ("returned".equals(scope)) returnedCards = cards;
        else deletedCards = cards;
        return page;
    }

    private JPanel allCards;
    private JPanel returnedCards;
    private JPanel deletedCards;

    private JPanel sectionPanel() {
        JPanel panel = RoundedStyle.panel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(224, 234, 237), 16),
            BorderFactory.createEmptyBorder(16, 18, 14, 18)
        ));
        return panel;
    }

 private JButton primaryButton(String text) {
        JButton button = RoundedStyle.button(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(TEAL);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = RoundedStyle.button(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(NAVY);
        button.setBackground(new Color(231, 242, 245));
        return button;
    }

    private void styleInput(JComponent component) {
        component.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        component.setForeground(INK);
        component.setBackground(Color.WHITE);
        component.setOpaque(false);
        component.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(198, 218, 223), 12),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
    }

 private void showPage(String page) {
        pageTitle.setText(page);
        updateNavigationButtons();
        if ("Dashboard".equals(page)) {
            pageSubtitle.setText("A clear view of your campus lost and found.");
        } else if ("All items".equals(page)) {
            pageSubtitle.setText("Browse LOST and FOUND reports, then filter by report type.");
        } else if ("Returned history".equals(page)) {
            pageSubtitle.setText("Items with status Returned.");
        } else {
            pageSubtitle.setText("Deleted reports are retained here until history is cleared.");
        }
        pageLayout.show(pageHost, page);
        refreshPage();
    }

    private void refreshPage() {
        if (activeCountLabel == null) return;
        activeCountLabel.setText(Integer.toString(mainStack.size()));
        returnedCountLabel.setText(Integer.toString(archiveStack.size()));
        deletedCountLabel.setText(Integer.toString(deletedStack.size()));
        fillCards(latestCards, mainStack, "", 3);
        fillCards(allCards, mainStack, "all", 0);
        fillCards(returnedCards, archiveStack, "returned", 0);
        fillCards(deletedCards, deletedStack, "deleted", 0);
        if (statsChart != null) statsChart.repaint();
    }

    private void fillCards(JPanel panel, ItemStack stack, String scope, int limit) {
        if (panel == null) return;
        panel.removeAll();
        addCardsFromStack(panel, stack, scope, limit);
        panel.revalidate();
        panel.repaint();
    }

    private void addCardsFromStack(JPanel panel, ItemStack stack, String scope, int limit) {
        String keyword = searchField.getText().trim().toLowerCase();
        String category = categoryFilter.getSelectedItem() == null
            || "All categories".equals(categoryFilter.getSelectedItem())
            ? "" : (String) categoryFilter.getSelectedItem();
        String status = statusFilter.getSelectedItem() == null
            || "All statuses".equals(statusFilter.getSelectedItem())
            ? "" : (String) statusFilter.getSelectedItem();
        int matchCount = 0;
        ItemNode item;
        while ((item = stack.pop()) != null) {
            boolean include = (scope.isEmpty() || "all".equals(scope)
                    || ("returned".equals(scope) && "Returned".equals(item.status)) || "deleted".equals(scope))
                && (category.isEmpty() || category.equals(item.category))
                && (status.isEmpty() || status.equals(item.status))
                && (!"all".equals(scope) || reportTypeFilter.getSelectedItem() == null
                    || "All types".equals(reportTypeFilter.getSelectedItem())
                    || reportTypeFilter.getSelectedItem().equals(item.reportType))
                && (keyword.isEmpty() || item.itemName.toLowerCase().contains(keyword)
                    || item.description.toLowerCase().contains(keyword));
            if (include && (limit == 0 || matchCount < limit)) {
                displayStack.push(new ItemNode(item));
                matchCount++;
            }
            tempStack.push(item);
        }
        while ((item = tempStack.pop()) != null) stack.push(item);
        while ((item = displayStack.pop()) != null) tempStack.push(item);

        if (matchCount > 0 && panel.getComponentCount() == 1
                && "empty-placeholder".equals(panel.getComponent(0).getName())) {
            panel.removeAll();
        }
        GridBagConstraints c = new GridBagConstraints();
        int columns = scope.isEmpty() ? 2 : 3;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(0, 0, 12, 12);
        int startIndex = panel.getComponentCount();
        int displayed = 0;
        while ((item = tempStack.pop()) != null) {
            ItemNode matched = item;
            int position = startIndex++;
            c.gridx = position % columns;
            c.gridy = position / columns;
            panel.add(createItemCard(matched), c);
            displayed++;
        }
        if (displayed == 0 && panel.getComponentCount() == 0) {
            JLabel empty = new JLabel("<html><div style='text-align:center;padding:24px'>"
                + "<b>No matching items</b><br><span style='color:#718491'>"
                + "Try changing the search or filters.</span></div></html>", SwingConstants.CENTER);
            empty.setForeground(MUTED);
            c.gridx = 0;
            c.gridy = 0;
            c.gridwidth = columns;
            c.weighty = 1;
            c.fill = GridBagConstraints.BOTH;
            c.insets = new Insets(18, 0, 18, 0);
            empty.setName("empty-placeholder");
            panel.add(empty, c);
        }
    }

private JPanel createItemCard(ItemNode item) {
        JPanel card = RoundedStyle.panel(new BorderLayout(12, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(223, 233, 236), 16),
            BorderFactory.createEmptyBorder(10, 12, 10, 10)
        ));
        card.setPreferredSize(new Dimension(440, 198));
        JLabel photo = new JLabel("No photo", SwingConstants.CENTER);
        photo.setOpaque(true);
        photo.setBackground(new Color(231, 241, 243));
        photo.setForeground(MUTED);
        photo.setPreferredSize(new Dimension(122, 158));
        if (!item.imagePath.isEmpty()) {
            ImageIcon icon = loadImageIcon(item.imagePath, 122, 158);
            if (icon != null) {
                photo.setText("");
                photo.setIcon(icon);
            }
        }

JPanel details = new JPanel(new BorderLayout(0, 6));
        details.setOpaque(false);
        JLabel name = new JLabel(item.itemName);
        name.setFont(new Font("Georgia", Font.BOLD, 17));
        name.setForeground(INK);
        JTextArea description = new JTextArea(item.description);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(MUTED);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setRows(2);
        JLabel meta = new JLabel(item.reportType + "  ·  " + item.category + "  ·  " + item.status);
        if (deletedStack.contains(item.id)) {
            meta.setText(item.reportType + "  ·  " + item.category + "  ·  Deleted " + item.deletedDate);
        }
        meta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        meta.setForeground(MUTED);
        JLabel areaDate = new JLabel(item.location);
        areaDate.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        areaDate.setForeground(MUTED);
        JLabel reportedAt = new JLabel(item.date);
        reportedAt.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        reportedAt.setForeground(MUTED);
        JLabel reporter = new JLabel("By " + item.reporterName + "  ·  ID " + item.studentId);
        reporter.setFont(new Font("Segoe UI", Font.BOLD, 11));
        reporter.setForeground(isResolved(item.status) ? BLUE : TEAL);
        JLabel collegeContact = new JLabel(compactCollegeProgram(item) + "  ·  " + item.contact);
        collegeContact.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        collegeContact.setForeground(MUTED);
        details.add(name, BorderLayout.NORTH);
        JPanel information = new JPanel(new GridBagLayout());
        information.setOpaque(false);
        GridBagConstraints infoConstraints = new GridBagConstraints();
        infoConstraints.gridx = 0;
        infoConstraints.weightx = 1;
        infoConstraints.fill = GridBagConstraints.HORIZONTAL;
        infoConstraints.anchor = GridBagConstraints.NORTHWEST;
        infoConstraints.insets = new Insets(1, 0, 1, 0);
        information.add(meta, infoConstraints);
        infoConstraints.gridy = 1;
        information.add(areaDate, infoConstraints);
        infoConstraints.gridy++;
        information.add(reportedAt, infoConstraints);
        infoConstraints.gridy++;
        information.add(reporter, infoConstraints);
        infoConstraints.gridy++;
        information.add(collegeContact, infoConstraints);
        infoConstraints.gridy++;
        information.add(description, infoConstraints);
        details.add(information, BorderLayout.CENTER);
        card.add(details, BorderLayout.CENTER);
        card.add(photo, BorderLayout.EAST);
        CardMouseHandler cardBehavior = new CardMouseHandler(this, card, item.id);
        attachCardBehavior(card, cardBehavior);
        return card;
    }

