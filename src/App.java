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
import java.awt.GridLayout;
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

// This is the main app for managing lost and found records.
public class App {
    private static final String DATA_FILE = "unilost_data.csv";
    private static final String IMAGE_DIRECTORY = "unilost_images";
    private static final Color NAVY = new Color(15, 23, 42);
    static final Color TEAL = new Color(13, 148, 136);
    private static final String ADMIN_PASSWORD = "javarise";
    static final Color BLUE = new Color(52, 120, 209);
    private static final Color ORANGE = new Color(249, 115, 22);
    private static final Color CANVAS = new Color(248, 250, 252);
    private static final Color INK = new Color(26, 48, 65);
    static final Color MUTED = new Color(111, 132, 145);
    private static final String[] COLLEGES = {
        "College of Allied Health Sciences (CAHS)",
        "College of Arts and Social Sciences (CASS)",
        "College of Business and Accountancy (CBA)",
        "College of Criminal Justice Education (CCJE)",
        "College of Education (COEd)",
        "College of Engineering (CEng)",
        "College of Environmental Studies (CES)",
        "College of Governance (CGov)",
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
    private final JComboBox<String> dateFilter = new JComboBox<>();
    private final JComboBox<String> reportTypeFilter = new JComboBox<>();
    private final JLabel imagePreview = new JLabel("No item photo selected", SwingConstants.CENTER);
    JFrame frame;
    private JPanel pageHost;
    private JPanel dashboardBody;
    private JPanel dashboardSearchCards;
    private JPanel headerControls;
    private JDialog reportDialog;
    private JPanel navigationPanel;
    private CardLayout pageLayout;
    private CardLayout dashboardBodyLayout;
    private JLabel pageTitle;
    private JLabel pageSubtitle;
    private JLabel activeCountLabel;
    private JLabel lostCountLabel;
    private JLabel foundCountLabel;
    private JLabel returnedCountLabel;
    private JLabel deletedCountLabel;
    JComboBox<String> chartPeriod;
    private StatsChart statsChart;
    private ReportsDonutChart reportsDonutChart;
    private String selectedId;
    private Path pendingImage;
    private long nextId = System.currentTimeMillis();
    private boolean loginAuthenticated;
    private BufferedImage brandImage;
    private BufferedImage loginBannerImage;

    // Sets up report choices and loads the app images.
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
        try {
            loginBannerImage = ImageIO.read(Paths.get("assets", "login-team.jpg").toFile());
            if (loginBannerImage == null) {
                throw new IOException("The login banner file is not a supported image.");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "Could not load assets\\login-team.jpg:\\n" + e.getMessage(),
                "Login banner loading error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Creates a current date and time label for new reports.
    private static String currentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    // Gives each college its list of study programs.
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
        if ("College of Engineering (CEng)".equals(college)) {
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

    // Updates the program choices after selecting a college.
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

    // Starts the app only after a successful login.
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

    // Applies the app's shared colors and fonts.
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

    // Shows the login window and checks the password.
    private boolean authenticate() {
        JTextField username = new JTextField(16);
        JPasswordField password = new JPasswordField(16);
        styleAccentInput(username);
        styleAccentInput(password);
        JPanel panel = RoundedStyle.panel(new BorderLayout(0, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(RoundedStyle.border(new Color(220, 232, 236), 18));
        JPanel banner = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setColor(NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
                if (loginBannerImage != null) {
                    double scale = Math.min(
                        (double) getWidth() / loginBannerImage.getWidth(),
                        (double) getHeight() / loginBannerImage.getHeight()
                    );
                    int imageWidth = (int) Math.round(loginBannerImage.getWidth() * scale);
                    int imageHeight = (int) Math.round(loginBannerImage.getHeight() * scale);
                    g.drawImage(loginBannerImage,
                        (getWidth() - imageWidth) / 2, (getHeight() - imageHeight) / 2,
                        imageWidth, imageHeight, null);
                }
                int gradientStart = (int) (getHeight() * 0.56);
                g.setPaint(new GradientPaint(
                    0, gradientStart, new Color(0, 0, 0, 0),
                    0, getHeight(), new Color(0, 0, 0, 205)
                ));
                g.fillRect(0, gradientStart, getWidth(), getHeight() - gradientStart);
                g.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(560, 280));
        banner.setBackground(NAVY);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel(scaledBrandIcon(100, 100));
        brand.add(logo, BorderLayout.WEST);
        JLabel title = new JLabel("UniLost");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Administrator access  ·  Marinduque State University");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(new Color(204, 225, 235));
        JPanel brandTitle = new JPanel(new GridLayout(2, 1, 0, 3));
        brandTitle.setOpaque(false);
        brandTitle.add(title);
        brandTitle.add(subtitle);
        brand.add(brandTitle, BorderLayout.CENTER);
        banner.add(brand, BorderLayout.SOUTH);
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
        usernameLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fields.add(usernameLabel, c);
        c.gridx = 1;
        fields.add(username, c);
        c.gridx = 0;
        c.gridy = 1;
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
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
                && ADMIN_PASSWORD.equals(new String(password.getPassword()))) {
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

    // Opens the main app window after login.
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

    // Creates the app window and page layout.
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

    // Builds the top bar with title and controls.
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(0, 10));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(255, 255, 255, 220), 18),
            BorderFactory.createEmptyBorder(18, 28, 16, 28)
        ));
        JPanel titles = new JPanel(new BorderLayout(0, 4));
        titles.setOpaque(false);
        pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 25));
        pageTitle.setForeground(INK);
        pageSubtitle = new JLabel("A clear view of your campus lost and found.");
        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pageSubtitle.setForeground(MUTED);
        titles.add(pageTitle, BorderLayout.NORTH);
        titles.add(pageSubtitle, BorderLayout.SOUTH);
        header.add(titles, BorderLayout.NORTH);

        headerControls = new JPanel(new GridBagLayout());
        headerControls.setOpaque(false);
        searchField.setToolTipText("Search item names and descriptions");
        categoryFilter.addItem("All categories");
        addCategories(categoryFilter);
        statusFilter.addItem("All statuses");
        statusFilter.addItem("Lost");
        statusFilter.addItem("Found");
        statusFilter.addItem("Returned");
        dateFilter.addItem("Any date");
        dateFilter.addItem("Today");
        dateFilter.addItem("Last 7 days");
        dateFilter.addItem("This month");
        searchField.getDocument().addDocumentListener(new RefreshingDocumentListener(this::refreshPage));
        categoryFilter.addActionListener(e -> refreshPage());
        statusFilter.addActionListener(e -> refreshPage());
        dateFilter.addActionListener(e -> refreshPage());
        styleInput(searchField);
        styleInput(categoryFilter);
        styleInput(statusFilter);
        styleInput(dateFilter);
        searchField.setColumns(14);
        searchField.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(TEAL, 24),
            BorderFactory.createEmptyBorder(7, 12, 7, 12)
        ));
        categoryFilter.setPreferredSize(new Dimension(128, 34));
        statusFilter.setPreferredSize(new Dimension(100, 34));
        dateFilter.setPreferredSize(new Dimension(100, 34));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 5, 0, 5);
        c.gridx = 0;
        headerControls.add(searchField, c);
        c.gridx++;
        headerControls.add(filterControl(categoryFilter, new Dimension(128, 34)), c);
        c.gridx++;
        headerControls.add(filterControl(statusFilter, new Dimension(100, 34)), c);
        c.gridx++;
        headerControls.add(filterControl(dateFilter, new Dimension(100, 34)), c);
        c.gridx++;
        JButton clearFilters = secondaryButton("Clear");
        clearFilters.setToolTipText("Clear keyword, category, status, and date filters");
        clearFilters.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            statusFilter.setSelectedIndex(0);
            dateFilter.setSelectedIndex(0);
            refreshPage();
        });
        headerControls.add(clearFilters, c);
        c.gridx++;
        JButton undoButton = secondaryButton("Undo");
        undoButton.addActionListener(e -> undoLastChange());
        headerControls.add(undoButton, c);
        JPanel profile = new JPanel(new BorderLayout(7, 0));
        profile.setOpaque(false);
        JLabel avatar = new JLabel("A", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(TEAL);
                g.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        avatar.setFont(new Font("SansSerif", Font.BOLD, 13));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(false);
        avatar.setPreferredSize(new Dimension(30, 30));
        JLabel administrator = new JLabel("<html><b>Desk Administrator</b><br>"
            + "<span style='color:#718491'>Marinduque State University</span></html>");
        administrator.setFont(new Font("SansSerif", Font.PLAIN, 10));
        administrator.setForeground(INK);
        profile.add(avatar, BorderLayout.WEST);
        profile.add(administrator, BorderLayout.CENTER);
        titles.add(profile, BorderLayout.EAST);
        header.add(headerControls, BorderLayout.SOUTH);
        updateNavigationButtons();
        return header;
    }

    // Builds the menu used to move between pages.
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
            + "<br><span style='color:#b7d5e0;font-size:9pt'>MarSU Lost &amp; Found</span></html>");
        brandText.setForeground(Color.WHITE);
        brandText.setFont(new Font("SansSerif", Font.PLAIN, 13));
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
        GridBagConstraints bottomConstraints = new GridBagConstraints();
        bottomConstraints.gridx = 0;
        JButton aboutUs = RoundedStyle.button("About Us");
        aboutUs.setForeground(new Color(228, 238, 245));
        aboutUs.setBackground(new Color(32, 63, 88));
        aboutUs.setFont(new Font("SansSerif", Font.PLAIN, 12));
        aboutUs.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        aboutUs.addActionListener(e -> showPage("About Us"));
        bottomConstraints.gridy = 0;
        bottomConstraints.weightx = 1;
        bottomConstraints.fill = GridBagConstraints.HORIZONTAL;
        bottom.add(aboutUs, bottomConstraints);
        JButton clearHistory = RoundedStyle.button("Clear history...");
        clearHistory.setForeground(new Color(228, 238, 245));
        clearHistory.setBackground(new Color(32, 63, 88));
        clearHistory.setFont(new Font("SansSerif", Font.PLAIN, 12));
        clearHistory.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        clearHistory.addActionListener(e -> clearHistoryProtected());
        bottomConstraints.gridy++;
        bottomConstraints.insets = new Insets(6, 0, 0, 0);
        bottom.add(clearHistory, bottomConstraints);
        JLabel user = new JLabel("<html><b>Desk Administrator</b><br><span style='color:#b7d5e0'>"
            + "Marinduque State University</span></html>");
        user.setForeground(Color.WHITE);
        user.setFont(new Font("SansSerif", Font.PLAIN, 12));
        bottomConstraints.gridy++;
        bottomConstraints.insets = new Insets(18, 4, 0, 0);
        bottom.add(user, bottomConstraints);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavigationButton(JPanel navigation, GridBagConstraints c, String glyph, String page) {
        JButton button = RoundedStyle.button(glyph + "    " + page);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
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
        button.setOpaque(false);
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
        pageHost.add(buildAboutPage(), "About Us");
        pageHost.setBackground(CANVAS);
        return pageHost;
    }

    private JPanel buildAboutPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(CANVAS);

        JPanel banner = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setColor(NAVY);
                g.fillRect(0, 0, getWidth(), getHeight());
                if (loginBannerImage != null) {
                    double scale = Math.min(
                        (double) getWidth() / loginBannerImage.getWidth(),
                        (double) getHeight() / loginBannerImage.getHeight()
                    );
                    int imageWidth = (int) Math.round(loginBannerImage.getWidth() * scale);
                    int imageHeight = (int) Math.round(loginBannerImage.getHeight() * scale);
                    g.drawImage(loginBannerImage,
                        (getWidth() - imageWidth) / 2, (getHeight() - imageHeight) / 2,
                        imageWidth, imageHeight, null);
                }
                int gradientStart = (int) (getHeight() * 0.56);
                g.setPaint(new GradientPaint(
                    0, gradientStart, new Color(0, 0, 0, 0),
                    0, getHeight(), new Color(0, 0, 0, 205)
                ));
                g.fillRect(0, gradientStart, getWidth(), getHeight() - gradientStart);
                g.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(900, 245));
        banner.setBackground(NAVY);
        banner.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        brand.add(new JLabel(scaledBrandIcon(78, 78)));
        JPanel brandTitle = new JPanel(new GridLayout(2, 1, 0, 3));
        brandTitle.setOpaque(false);
        JLabel title = new JLabel("UniLost");
        title.setFont(new Font("SansSerif", Font.BOLD, 25));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("MarSU Lost & Found");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subtitle.setForeground(new Color(220, 235, 241));
        brandTitle.add(title);
        brandTitle.add(subtitle);
        brand.add(brandTitle);
        banner.add(brand, BorderLayout.SOUTH);
        page.add(banner, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 14, 0);
        c.gridy = 0;
        details.add(buildAboutEssay(), c);
        c.gridy++;
        details.add(buildTeamSection(), c);

        JScrollPane scroll = new JScrollPane(details);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildAboutEssay() {
        JPanel panel = sectionPanel();
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(224, 234, 237), 16),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        JLabel heading = new JLabel("About the system");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(INK);
        JTextArea essay = new JTextArea(
            "We at Java:RISE developed UniLost, a unified lost and found management system for Marinduque State "
                + "University’s Boac Campus. Java:RISE is the company behind the system, built to give students, "
                + "faculty, and staff a central place to report missing belongings and log found items. This system helps "
                + "campus community members find "
                + "relevant items without relying on scattered posts or separate records. Users can browse active reports, "
                + "search descriptions, and narrow results using available filters. Each report can include "
                + "details such as an item’s name, category, location, date, and status, allowing owners "
                + "to recognize their belongings. When an item is reunited "
                + "with its owner, its status can be updated and retained in returned history. Removed reports are "
                + "also kept in deleted history until an administrator clears them, supporting orderly record "
                + "management. UniLost aims to make the recovery process more visible, consistent, and convenient. "
                + "A shared digital record can reduce confusion, improve communication, and encourage responsible "
                + "reporting across campus. The system supports a more organized approach to lost property while "
                + "keeping the university community connected through a simple, accessible interface. Ultimately, "
                + "UniLost helps turn lost-item reports into a coordinated service that saves time and gives "
                + "misplaced belongings a better chance of getting home."
        );
        essay.setRows(15);
        essay.setColumns(80);
        essay.setEditable(false);
        essay.setLineWrap(true);
        essay.setWrapStyleWord(true);
        essay.setOpaque(false);
        essay.setFont(new Font("SansSerif", Font.PLAIN, 14));
        essay.setForeground(INK);
        essay.setFocusable(false);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(essay, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildTeamSection() {
        JPanel section = sectionPanel();
        section.setLayout(new BorderLayout(0, 12));
        section.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(224, 234, 237), 16),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        JLabel heading = new JLabel("Our team");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        heading.setForeground(INK);
        JPanel members = new JPanel(new GridLayout(0, 2, 10, 10));
        members.setOpaque(false);
        members.add(teamMemberCard("Aaron Charles R. Pernia", "Repository Administrator / Team Lead"));
        members.add(teamMemberCard("Shamel H. Sabida", "Lead Data Structure Architect"));
        members.add(teamMemberCard("Andrea J. Monteagudo", "UI/UX Developer"));
        members.add(teamMemberCard("Jakov Rashuan P. Dela Cruz", "Complexity Analyst"));
        members.add(teamMemberCard("Jhon Syrone D. Pedernal", "Video Editor"));
        section.add(heading, BorderLayout.NORTH);
        section.add(members, BorderLayout.CENTER);
        return section;
    }

    private JPanel teamMemberCard(String name, String role) {
        JPanel card = sectionPanel();
        card.setLayout(new GridLayout(2, 1, 0, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(224, 234, 237), 12),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));
        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        nameLabel.setForeground(INK);
        JLabel roleLabel = new JLabel(role);
        roleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        roleLabel.setForeground(MUTED);
        card.add(nameLabel);
        card.add(roleLabel);
        return card;
    }

    // Builds the dashboard summary and charts.
    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(CANVAS);
        JPanel top = new JPanel(new BorderLayout(0, 18));
        top.setOpaque(false);
        JPanel welcome = new JPanel(new BorderLayout(0, 4));
        welcome.setOpaque(false);
        JLabel greeting = new JLabel("Good day, Welcome!");
        greeting.setFont(new Font("SansSerif", Font.BOLD, 21));
        greeting.setForeground(INK);
        JLabel date = new JLabel(LocalDate.now().toString() + "   ·   Your campus items at a glance");
        date.setFont(new Font("SansSerif", Font.PLAIN, 13));
        date.setForeground(MUTED);
        welcome.add(greeting, BorderLayout.NORTH);
        welcome.add(date, BorderLayout.SOUTH);
        top.add(welcome, BorderLayout.NORTH);

        JPanel metrics = new JPanel(new GridBagLayout());
        metrics.setOpaque(false);
        activeCountLabel = new JLabel("0");
        returnedCountLabel = new JLabel("0");
        deletedCountLabel = new JLabel("0");
        lostCountLabel = new JLabel("0");
        foundCountLabel = new JLabel("0");
        addMetric(metrics, 0, "Active Reports", activeCountLabel, "Lost and found reports", TEAL);
        addMetric(metrics, 1, "Lost", lostCountLabel, "Items reported missing", new Color(20, 115, 105));
        addMetric(metrics, 2, "Found", foundCountLabel, "Items waiting to be claimed", BLUE);
        addMetric(metrics, 3, "Returned", returnedCountLabel, "Resolved and archived", ORANGE);
        top.add(metrics, BorderLayout.CENTER);
        page.add(top, BorderLayout.NORTH);
        dashboardBodyLayout = new CardLayout();
        dashboardBody = new JPanel(dashboardBodyLayout);
        dashboardBody.setOpaque(false);
        JPanel analytics = new JPanel(new GridBagLayout());
        analytics.setOpaque(false);
        GridBagConstraints analyticsConstraints = new GridBagConstraints();
        analyticsConstraints.gridy = 0;
        analyticsConstraints.weighty = 1;
        analyticsConstraints.fill = GridBagConstraints.BOTH;
        analyticsConstraints.insets = new Insets(0, 0, 0, 12);
        analyticsConstraints.gridx = 0;
        analyticsConstraints.weightx = 0.68;
        analytics.add(buildChartPanel(), analyticsConstraints);
        JPanel sideAnalytics = new JPanel(new GridBagLayout());
        sideAnalytics.setOpaque(false);
        sideAnalytics.setPreferredSize(new Dimension(250, 270));
        sideAnalytics.setMinimumSize(new Dimension(220, 230));
        GridBagConstraints sideConstraints = new GridBagConstraints();
        sideConstraints.gridx = 0;
        sideConstraints.gridy = 0;
        sideConstraints.weightx = 1;
        sideConstraints.weighty = 3;
        sideConstraints.fill = GridBagConstraints.BOTH;
        sideConstraints.insets = new Insets(0, 0, 8, 0);
        sideAnalytics.add(buildTotalReportsPanel(), sideConstraints);
        sideConstraints.gridy++;
        sideConstraints.weighty = 0.75;
        sideConstraints.insets = new Insets(0, 0, 0, 0);
        sideAnalytics.add(new DashboardClock(), sideConstraints);
        analyticsConstraints.gridx = 1;
        analyticsConstraints.weightx = 0.32;
        analyticsConstraints.insets = new Insets(0, 0, 0, 0);
        analytics.add(sideAnalytics, analyticsConstraints);
        dashboardBody.add(analytics, "analytics");

        JPanel searchPage = new JPanel(new BorderLayout(0, 10));
        searchPage.setOpaque(false);
        JLabel searchHeading = new JLabel("Matching active reports");
        searchHeading.setFont(new Font("SansSerif", Font.BOLD, 18));
        searchHeading.setForeground(INK);
        searchPage.add(searchHeading, BorderLayout.NORTH);
        dashboardSearchCards = new JPanel(new GridBagLayout());
        dashboardSearchCards.setOpaque(false);
        JScrollPane resultsScroll = new JScrollPane(dashboardSearchCards);
        resultsScroll.setBorder(BorderFactory.createEmptyBorder());
        resultsScroll.setOpaque(false);
        resultsScroll.getViewport().setOpaque(false);
        searchPage.add(resultsScroll, BorderLayout.CENTER);
        dashboardBody.add(searchPage, "search");
        dashboardBodyLayout.show(dashboardBody, "analytics");
        page.add(dashboardBody, BorderLayout.CENTER);
        return page;
    }

    private void addMetric(JPanel panel, int column, String title, JLabel value, String note, Color accent) {
        boolean featured = column == 0;
        JPanel card = new JPanel(new BorderLayout(0, 9)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (featured) {
                    g.setColor(TEAL);
                } else {
                    g.setColor(Color.WHITE);
                }
                g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 24, 24));
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        card.setOpaque(false);
        card.setBackground(featured ? TEAL : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(TEAL, 18),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 13));
        heading.setForeground(featured ? Color.WHITE : accent);
        value.setFont(new Font("SansSerif", Font.BOLD, 31));
        value.setForeground(featured ? Color.WHITE : INK);
        JLabel caption = new JLabel(note);
        caption.setFont(new Font("SansSerif", Font.PLAIN, 12));
        caption.setForeground(featured ? new Color(220, 245, 241) : MUTED);
        card.add(heading, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(caption, BorderLayout.SOUTH);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = column;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, column == 0 ? 0 : 7, 0, column == 3 ? 0 : 7);
        panel.add(card, c);
    }

    private JPanel buildTotalReportsPanel() {
        JPanel panel = sectionPanel();
        panel.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(TEAL, 18),
            BorderFactory.createEmptyBorder(16, 18, 14, 18)
        ));
        panel.setLayout(new BorderLayout(8, 4));
        JLabel title = new JLabel("Total reports");
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(INK);
        reportsDonutChart = new ReportsDonutChart(this);
        panel.add(title, BorderLayout.NORTH);
        panel.add(reportsDonutChart, BorderLayout.CENTER);
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        legend.setOpaque(false);
        legend.add(legendItem("Returned progress", TEAL));
        legend.add(legendItem("Total reports", NAVY));
        panel.add(legend, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildChartPanel() {
        JPanel panel = sectionPanel();
        panel.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(TEAL, 18),
            BorderFactory.createEmptyBorder(16, 18, 14, 18)
        ));
        panel.setLayout(new BorderLayout(12, 8));
        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        JLabel title = new JLabel("Reported items analytics");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(INK);
        JLabel caption = new JLabel("Lost reports compared with returned items");
        caption.setFont(new Font("SansSerif", Font.PLAIN, 12));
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
        heading.add(filterControl(chartPeriod, new Dimension(112, 34)), BorderLayout.EAST);
        panel.add(heading, BorderLayout.NORTH);
        panel.add(statsChart, BorderLayout.CENTER);
        JPanel legend = new JPanel(new GridBagLayout());
        legend.setOpaque(false);
        JLabel lostKey = legendItem("Lost reports", TEAL);
        JLabel returnedKey = legendItem("Returned items", ORANGE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(0, 0, 0, 18);
        legend.add(lostKey, c);
        c.gridx++;
        legend.add(returnedKey, c);
        panel.add(legend, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(560, 270));
        return panel;
    }

    private JLabel legendItem(String title, Color color) {
        JLabel label = new JLabel("●  " + title);
        label.setForeground(color);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        return label;
    }

    // Builds a page for one group of item records.
    private JPanel buildRecordsPage(String title, String scope) {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(CANVAS);
        JPanel heading = new JPanel(new BorderLayout(0, 4));
        heading.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 20));
        label.setForeground(INK);
        String noteText = "all".equals(scope)
            ? "Choose LOST or FOUND. Select a card to view its photo and full report."
            : "Select a card to view its photo and full report details.";
        JLabel note = new JLabel(noteText);
        note.setFont(new Font("SansSerif", Font.PLAIN, 12));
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
            heading.add(filterControl(reportTypeFilter, new Dimension(128, 34)), BorderLayout.EAST);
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
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(TEAL);
        return button;
    }

    private JButton secondaryButton(String text) {
        JButton button = RoundedStyle.button(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(NAVY);
        button.setBackground(new Color(231, 242, 245));
        return button;
    }

    private void styleInput(JComponent component) {
        component.setFont(new Font("SansSerif", Font.PLAIN, 13));
        component.setForeground(INK);
        component.setBackground(Color.WHITE);
        component.setOpaque(false);
        component.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(198, 218, 223), 12),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
    }

    private void styleAccentInput(JComponent component) {
        styleInput(component);
        component.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(TEAL, 12),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
    }

    private JPanel filterControl(JComboBox<String> combo, Dimension size) {
        combo.setForeground(Color.WHITE);
        combo.setBackground(TEAL);
        combo.setOpaque(false);
        combo.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 8));
        JPanel control = RoundedStyle.panel(new BorderLayout());
        control.setBackground(TEAL);
        control.setBorder(RoundedStyle.border(TEAL, 24));
        control.setPreferredSize(size);
        control.add(combo, BorderLayout.CENTER);
        return control;
    }

    private void showPage(String page) {
        pageTitle.setText(page);
        updateNavigationButtons();
        headerControls.setVisible(!"About Us".equals(page));
        headerControls.getParent().revalidate();
        headerControls.getParent().repaint();
        if ("Dashboard".equals(page)) {
            pageSubtitle.setText("A clear view of your campus lost and found.");
        } else if ("All items".equals(page)) {
            pageSubtitle.setText("Browse LOST and FOUND reports, then filter by report type.");
        } else if ("Returned history".equals(page)) {
            pageSubtitle.setText("Items with status Returned.");
        } else if ("About Us".equals(page)) {
            pageSubtitle.setText("Learn about UniLost and the team behind it.");
        } else {
            pageSubtitle.setText("Deleted reports are retained here until history is cleared.");
        }
        pageLayout.show(pageHost, page);
        refreshPage();
    }

    private void refreshPage() {
        if (activeCountLabel == null) return;
        activeCountLabel.setText(Integer.toString(mainStack.size()));
        lostCountLabel.setText(Integer.toString(countReportsOfType(mainStack, "LOST")));
        foundCountLabel.setText(Integer.toString(countReportsOfType(mainStack, "FOUND")));
        returnedCountLabel.setText(Integer.toString(archiveStack.size()));
        deletedCountLabel.setText(Integer.toString(deletedStack.size()));
        boolean searchingDashboard = "Dashboard".equals(pageTitle.getText())
            && !searchField.getText().trim().isEmpty();
        if (dashboardBodyLayout != null) {
            dashboardBodyLayout.show(dashboardBody, searchingDashboard ? "search" : "analytics");
        }
        if (searchingDashboard) fillCards(dashboardSearchCards, mainStack, "dashboard", 0);
        fillCards(allCards, mainStack, "all", 0);
        fillCards(returnedCards, archiveStack, "returned", 0);
        fillCards(deletedCards, deletedStack, "deleted", 0);
        if (statsChart != null) statsChart.repaint();
        if (reportsDonutChart != null) reportsDonutChart.repaint();
    }

    int totalReportCount() {
        return mainStack.size() + archiveStack.size() + deletedStack.size();
    }

    int returnedReportCount() {
        return archiveStack.size();
    }

    private int countReportsOfType(ItemStack stack, String reportType) {
        ItemStack temporary = new ItemStack();
        int count = 0;
        ItemNode item;
        while ((item = stack.pop()) != null) {
            if (reportType.equals(item.reportType) && !"Returned".equals(item.status)) count++;
            temporary.push(item);
        }
        while ((item = temporary.pop()) != null) stack.push(item);
        return count;
    }

    // Finds matching items and adds them to a page.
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
            boolean include = (scope.isEmpty() || "all".equals(scope) || "dashboard".equals(scope)
                    || ("returned".equals(scope) && "Returned".equals(item.status)) || "deleted".equals(scope))
                && (category.isEmpty() || category.equals(item.category))
                && matchesStatusFilter(item, status)
                && matchesDateFilter(item.date)
                && (!"all".equals(scope) || reportTypeFilter.getSelectedItem() == null
                    || "All types".equals(reportTypeFilter.getSelectedItem())
                    || reportTypeFilter.getSelectedItem().equals(item.reportType))
                && matchesSearch(item, keyword);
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
        int columns = Math.max(1, Math.min(3, (frame.getWidth() - 330) / 360));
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
            panel.add(createItemCard(matched,
                "all".equals(scope) || "dashboard".equals(scope)), c);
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

    private boolean matchesSearch(ItemNode item, String keyword) {
        return keyword.isEmpty()
            || item.itemName.toLowerCase().contains(keyword)
            || item.description.toLowerCase().contains(keyword)
            || item.location.toLowerCase().contains(keyword)
            || item.category.toLowerCase().contains(keyword)
            || item.reportType.toLowerCase().contains(keyword)
            || item.reporterName.toLowerCase().contains(keyword)
            || item.contact.toLowerCase().contains(keyword)
            || item.studentId.toLowerCase().contains(keyword);
    }

    private boolean matchesStatusFilter(ItemNode item, String status) {
        if (status.isEmpty()) return true;
        if ("Lost".equals(status)) return "LOST".equals(item.reportType);
        if ("Found".equals(status)) return "FOUND".equals(item.reportType);
        return status.equals(item.status);
    }

    private boolean matchesDateFilter(String value) {
        Object selected = dateFilter.getSelectedItem();
        if (selected == null || "Any date".equals(selected)) return true;
        try {
            LocalDate reportDate = LocalDate.parse(value.substring(0, Math.min(10, value.length())));
            LocalDate today = LocalDate.now();
            if ("Today".equals(selected)) return reportDate.equals(today);
            if ("Last 7 days".equals(selected)) {
                return !reportDate.isBefore(today.minusDays(6)) && !reportDate.isAfter(today);
            }
            if ("This month".equals(selected)) {
                return !reportDate.isBefore(today.withDayOfMonth(1)) && !reportDate.isAfter(today);
            }
        } catch (java.time.format.DateTimeParseException ex) {
            return false;
        }
        return true;
    }

    // Creates the visible card for one item.
    private JPanel createItemCard(ItemNode item, boolean highlighted) {
        JPanel card = RoundedStyle.panel(new BorderLayout(12, 0));
        card.setBackground(highlighted ? TEAL : Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(highlighted ? TEAL : new Color(223, 233, 236), 16),
            BorderFactory.createEmptyBorder(10, 12, 10, 10)
        ));
        card.setPreferredSize(new Dimension(360, 230));
        JLabel photo = new JLabel("No photo", SwingConstants.CENTER);
        photo.setOpaque(true);
        photo.setBackground(new Color(231, 241, 243));
        photo.setForeground(MUTED);
        photo.setPreferredSize(new Dimension(108, 188));
        if (!item.imagePath.isEmpty()) {
            ImageIcon icon = loadImageIcon(item.imagePath, 108, 188);
            if (icon != null) {
                photo.setText("");
                photo.setIcon(icon);
            }
        }
        JPanel details = new JPanel(new BorderLayout(0, 6));
        details.setOpaque(false);
        JLabel name = new JLabel(item.itemName);
        name.setFont(new Font("SansSerif", Font.BOLD, 19));
        name.setForeground(highlighted ? Color.WHITE : INK);
        JTextArea description = new JTextArea(item.description);
        description.setFont(new Font("SansSerif", Font.PLAIN, 14));
        description.setForeground(highlighted ? new Color(231, 251, 248) : MUTED);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setRows(2);
        JLabel meta = new JLabel(item.reportType + "  ·  " + item.category + "  ·  " + item.status);
        if (deletedStack.contains(item.id)) {
            meta.setText(item.reportType + "  ·  " + item.category + "  ·  Deleted " + item.deletedDate);
        }
        meta.setFont(new Font("SansSerif", Font.PLAIN, 13));
        meta.setForeground(highlighted ? Color.WHITE : MUTED);
        JLabel areaDate = new JLabel(item.location);
        areaDate.setFont(new Font("SansSerif", Font.PLAIN, 13));
        areaDate.setForeground(highlighted ? new Color(231, 251, 248) : MUTED);
        JLabel reportedAt = new JLabel(item.date);
        reportedAt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        reportedAt.setForeground(highlighted ? new Color(231, 251, 248) : MUTED);
        JLabel reporter = new JLabel("By " + item.reporterName + "  ·  ID " + item.studentId);
        reporter.setFont(new Font("SansSerif", Font.BOLD, 13));
        reporter.setForeground(highlighted ? Color.WHITE : (isResolved(item.status) ? BLUE : TEAL));
        JLabel collegeContact = new JLabel(compactCollegeProgram(item) + "  ·  " + item.contact);
        collegeContact.setFont(new Font("SansSerif", Font.PLAIN, 13));
        collegeContact.setForeground(highlighted ? new Color(231, 251, 248) : MUTED);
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

    private void attachCardBehavior(Component component, MouseAdapter behavior) {
        component.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        component.addMouseListener(behavior);
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                attachCardBehavior(child, behavior);
            }
        }
    }

    private ImageIcon loadImageIcon(String path, int width, int height) {
        try {
            BufferedImage image = ImageIO.read(Paths.get(path).toFile());
            if (image == null) return null;
            double scale = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
            return new ImageIcon(image.getScaledInstance(
                Math.max(1, (int) (image.getWidth() * scale)),
                Math.max(1, (int) (image.getHeight() * scale)),
                java.awt.Image.SCALE_SMOOTH
            ));
        } catch (IOException e) {
            return null;
        }
    }

    // Opens a window with the selected item's details.
    void showItemDetails(String id) {
        ItemNode item = findById(id);
        if (item == null) return;
        selectedId = id;
        JDialog dialog = new JDialog(frame, item.itemName, true);
        JPanel content = new JPanel(new BorderLayout(18, 12));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(20, 20, 18, 20));
        JLabel photo = new JLabel("No item photo", SwingConstants.CENTER);
        photo.setOpaque(true);
        photo.setBackground(new Color(233, 243, 245));
        photo.setPreferredSize(new Dimension(370, 260));
        if (!item.imagePath.isEmpty()) {
            ImageIcon icon = loadImageIcon(item.imagePath, 370, 260);
            if (icon != null) {
                photo.setText("");
                photo.setIcon(icon);
            }
        }
        content.add(photo, BorderLayout.WEST);
        JPanel info = new JPanel(new BorderLayout(0, 10));
        info.setOpaque(false);
        JLabel name = new JLabel(item.itemName);
        name.setFont(new Font("SansSerif", Font.BOLD, 28));
        name.setForeground(INK);
        JLabel badge = new JLabel(item.reportType + "   ·   " + item.status + "   ·   " + item.category);
        badge.setForeground(TEAL);
        badge.setFont(new Font("SansSerif", Font.BOLD, 15));
        JTextArea description = new JTextArea(item.description);
        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        description.setEditable(false);
        description.setOpaque(false);
        description.setFont(new Font("SansSerif", Font.PLAIN, 16));
        description.setForeground(INK);
        JLabel facts = new JLabel("<html><b>Area</b>  " + item.location + "<br><br><b>Date and time</b>  " + item.date
            + "<br><br><b>Reported by</b>  " + item.reporterName + "<br><br><b>Student ID</b>  "
            + item.studentId + "<br><br><b>College</b>  " + item.college
            + "<br><br><b>Program</b>  " + item.program
            + "<br><br><b>Contact</b>  " + item.contact + "</html>");
        facts.setFont(new Font("SansSerif", Font.PLAIN, 14));
        facts.setForeground(MUTED);
        JPanel text = new JPanel(new BorderLayout(0, 10));
        text.setOpaque(false);
        text.add(name, BorderLayout.NORTH);
        text.add(badge, BorderLayout.CENTER);
        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);
        lower.add(description, BorderLayout.NORTH);
        lower.add(facts, BorderLayout.CENTER);
        text.add(lower, BorderLayout.SOUTH);
        info.add(text, BorderLayout.NORTH);
        content.add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 4, 0, 4);
        c.gridx = 0;
        boolean deleted = deletedStack.contains(item.id);
        if (deleted) {
            JButton restore = primaryButton("Restore to active");
            restore.addActionListener(e -> {
                restoreDeleted(item.id);
                dialog.dispose();
            });
            actions.add(restore, c);
            c.gridx++;
        } else {
            JButton edit = secondaryButton("Edit report");
            edit.addActionListener(e -> {
                dialog.dispose();
                openReportDialog(true);
            });
            actions.add(edit, c);
            c.gridx++;
        }
        if (!deleted && !isResolved(item.status)) {
            JButton returned = primaryButton("Mark returned");
            returned.addActionListener(e -> {
                statusCombo.setSelectedItem("Returned");
                updateSelectedStatus();
                dialog.dispose();
            });
            actions.add(returned, c);
            c.gridx++;
        }
        if (!deleted) {
            JButton delete = secondaryButton("Move to deleted history");
            delete.addActionListener(e -> {
                deleteSelected();
                dialog.dispose();
            });
            actions.add(delete, c);
            c.gridx++;
        }
        JButton close = secondaryButton("Close");
        close.addActionListener(e -> dialog.dispose());
        actions.add(close, c);
        content.add(actions, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.setMinimumSize(new Dimension(900, 480));
        dialog.pack();
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    // Opens the report form for adding or editing.
    private void openReportDialog(boolean editing) {
        if (editing && selectedId == null) {
            showSelectMessage();
            return;
        }
        if (editing) {
            ItemNode item = findById(selectedId);
            if (item == null || deletedStack.contains(item.id)) {
                JOptionPane.showMessageDialog(frame, "Restore this record before editing it.",
                    "Record is in history", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            setFormFromItem(item);
        } else {
            clearForm();
        }
        reportDialog = new JDialog(frame, editing ? "Edit report" : "Add report", true);
        reportDialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        reportDialog.setContentPane(buildFormPanel(editing));
        reportDialog.pack();
        reportDialog.setLocationRelativeTo(frame);
        reportDialog.setVisible(true);
    }

    private void setFormFromItem(ItemNode item) {
        selectedId = item.id;
        reportTypeCombo.setSelectedItem(item.reportType);
        reporterField.setText(item.reporterName);
        studentIdField.setText(item.studentId);
        if (!containsCollege(item.college)) collegeCombo.addItem(item.college);
        collegeCombo.setSelectedItem(item.college);
        populatePrograms(item.program.isEmpty() ? PROGRAM_NOT_RECORDED : item.program);
        contactField.setText(item.contact);
        itemNameField.setText(item.itemName);
        descriptionArea.setText(item.description);
        categoryCombo.setSelectedItem(item.category);
        dateField.setText(item.date);
        locationField.setText(item.location);
        statusCombo.setSelectedItem(item.status);
        pendingImage = null;
        showSavedImage(item.imagePath);
    }

    private boolean containsCollege(String college) {
        for (int i = 0; i < collegeCombo.getItemCount(); i++) {
            if (college.equals(collegeCombo.getItemAt(i))) return true;
        }
        return false;
    }

    private static String compactCollegeProgram(ItemNode item) {
        String college = abbreviation(item.college);
        String program = item.program == null || item.program.isEmpty() ? "" : abbreviation(item.program);
        return program.isEmpty() ? college : college + " · " + program;
    }

    private static String abbreviation(String value) {
        int opening = value.lastIndexOf('(');
        int closing = value.indexOf(')', opening + 1);
        if (opening >= 0 && closing > opening) return value.substring(opening + 1, closing);
        return value.length() > 30 ? value.substring(0, 27) + "..." : value;
    }

    private void clearHistoryProtected() {
        JPasswordField password = new JPasswordField(16);
        styleAccentInput(password);
        JPanel confirmation = new JPanel(new BorderLayout(0, 10));
        confirmation.setBackground(Color.WHITE);
        JLabel instruction = new JLabel("<html>Enter the administrator password to permanently clear<br>"
            + "returned and deleted history.</html>");
        instruction.setFont(new Font("SansSerif", Font.PLAIN, 12));
        confirmation.add(instruction, BorderLayout.NORTH);
        confirmation.add(password, BorderLayout.CENTER);
        int input = JOptionPane.showConfirmDialog(frame, confirmation,
            "Clear history", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (input != JOptionPane.OK_OPTION) return;
        if (!ADMIN_PASSWORD.equals(new String(password.getPassword()))) {
            JOptionPane.showMessageDialog(frame, "Incorrect password. History was not cleared.",
                "Authentication failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (JOptionPane.showConfirmDialog(frame,
            "This permanently removes all returned and deleted records. Continue?",
            "Confirm clear history", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
            != JOptionPane.YES_OPTION) return;
        archiveStack.clear();
        deletedStack.clear();
        undoStack.clear();
        refreshPage();
        JOptionPane.showMessageDialog(frame, "Returned and deleted history has been cleared.");
    }

    // Builds all fields shown in the report form.
    private JPanel buildFormPanel(boolean editing) {
        JPanel panel = RoundedStyle.panel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(220, 226, 232), 18),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        JLabel heading = new JLabel("Report details");
        heading.setFont(new Font("SansSerif", Font.BOLD, 18));
        panel.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 0, 4, 8);
        addField(fields, c, "Report type", reportTypeCombo);
        addField(fields, c, "Reporter name", reporterField);
        addField(fields, c, "Student ID", studentIdField);
        addField(fields, c, "College", collegeCombo);
        addField(fields, c, "Program", programCombo);
        addField(fields, c, "Contact number", contactField);
        addField(fields, c, "Item name", itemNameField);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);
        descriptionScroll.setPreferredSize(new Dimension(180, 62));
        addField(fields, c, "Description", descriptionScroll);
        addField(fields, c, "Category", categoryCombo);
        addField(fields, c, "Reported date and time (automatic)", dateField);
        addField(fields, c, "Area found / last seen", locationField);
        addField(fields, c, "Status", statusCombo);
        styleInput(reporterField);
        styleInput(studentIdField);
        styleInput(contactField);
        styleInput(itemNameField);
        styleInput(dateField);
        styleInput(locationField);
        dateField.setEditable(false);
        dateField.setToolTipText("Automatically set when the report is submitted");
        styleInput(reportTypeCombo);
        styleInput(collegeCombo);
        styleInput(programCombo);
        styleInput(categoryCombo);
        styleInput(statusCombo);
        descriptionArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel imagePanel = new JPanel(new BorderLayout(4, 6));
        imagePanel.setBackground(Color.WHITE);
        imagePreview.setPreferredSize(new Dimension(150, 100));
        imagePreview.setBorder(RoundedStyle.border(new Color(220, 226, 232), 14));
        imagePanel.add(imagePreview, BorderLayout.CENTER);
        JButton uploadButton = secondaryButton("Upload item photo...");
        uploadButton.addActionListener(e -> chooseImage());
        imagePanel.add(uploadButton, BorderLayout.SOUTH);
        c.gridx = 0;
        c.gridy++;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.insets = new Insets(8, 0, 6, 0);
        fields.add(imagePanel, c);

        JScrollPane formScroll = new JScrollPane(fields);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(formScroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(0, editing ? 2 : 3, 6, 6));
        actions.setBackground(Color.WHITE);
        JButton submitButton = editing ? primaryButton("Update report") : primaryButton("Add report");
        JButton deleteButton = secondaryButton("Move to deleted history");
        JButton clearButton = secondaryButton("Clear form");
        JButton cancelButton = secondaryButton("Cancel");
        submitButton.addActionListener(e -> {
            if (editing) updateSelected();
            else addReport();
        });
        deleteButton.addActionListener(e -> deleteSelected());
        clearButton.addActionListener(e -> clearForm());
        cancelButton.addActionListener(e -> closeReportDialog());
        actions.add(submitButton);
        if (editing) actions.add(deleteButton);
        actions.add(clearButton);
        actions.add(cancelButton);
        submitButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        deleteButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        clearButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        cancelButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        panel.add(actions, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(440, 640));
        return panel;
    }

    private void addField(JPanel fields, GridBagConstraints c, String label, java.awt.Component input) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        fieldLabel.setForeground(MUTED);
        c.gridx = 0;
        c.gridwidth = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        c.insets = new Insets(4, 0, 4, 8);
        fields.add(fieldLabel, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        fields.add(input, c);
        c.gridy++;
    }

    // Lets the user select an image for an item.
    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
            "Image files (JPG, PNG, GIF, BMP)", "jpg", "jpeg", "png", "gif", "bmp"
        ));
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path chosen = chooser.getSelectedFile().toPath();
        try {
            BufferedImage image = ImageIO.read(chosen.toFile());
            if (image == null) {
                throw new IOException("The selected file is not a supported image.");
            }
            pendingImage = chosen;
            showPreview(image);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not read the selected image:\n" + e.getMessage(),
                "Image error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showPreview(BufferedImage image) {
        int width = 240;
        int height = 150;
        double scale = Math.min((double) width / image.getWidth(), (double) height / image.getHeight());
        int scaledWidth = Math.max(1, (int) (image.getWidth() * scale));
        int scaledHeight = Math.max(1, (int) (image.getHeight() * scale));
        imagePreview.setText("");
        imagePreview.setIcon(new ImageIcon(image.getScaledInstance(scaledWidth, scaledHeight, java.awt.Image.SCALE_SMOOTH)));
    }

    private void showSavedImage(String imagePath) {
        imagePreview.setIcon(null);
        imagePreview.setText("No item photo selected");
        if (imagePath == null || imagePath.isEmpty()) {
            return;
        }
        Path path = Paths.get(imagePath);
        if (!Files.isRegularFile(path)) {
            imagePreview.setText("Saved photo unavailable");
            return;
        }
        try {
            BufferedImage image = ImageIO.read(path.toFile());
            if (image != null) {
                showPreview(image);
            } else {
                imagePreview.setText("Saved photo unavailable");
            }
        } catch (IOException e) {
            imagePreview.setText("Could not load saved photo");
        }
    }

    // Adds a new report after checking the form.
    private void addReport() {
        if (!validateForm()) {
            return;
        }
        statusCombo.setSelectedItem("Active");
        if (!confirmPotentialMatches(nodeFromForm("", ""), "")) return;
        try {
            dateField.setText(currentTimestamp());
            String id = Long.toString(++nextId);
            String imagePath = storePendingImage(id, "");
            ItemNode item = nodeFromForm(id, imagePath);
            mainStack.push(item);
            clearForm();
            refreshPage();
            closeReportDialog();
            JOptionPane.showMessageDialog(frame, "Report added to the active records.");
        } catch (IOException e) {
            showError("Could not save the selected photo", e);
        }
    }

    private void updateSelected() {
        if (selectedId == null) {
            showSelectMessage();
            return;
        }
        if (!validateForm()) {
            return;
        }
        ItemNode existing = findById(selectedId);
        if (existing == null) {
            JOptionPane.showMessageDialog(frame, "The selected record no longer exists.",
                "Record unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!confirmPotentialMatches(nodeFromForm(existing.id, existing.imagePath), existing.id)) return;
        try {
            String imagePath = storePendingImage(existing.id, existing.imagePath);
            ItemNode previous = new ItemNode(existing);
            previous.undoLocation = stackLocation(existing.id);
            undoStack.push(previous);
            ItemNode updated = nodeFromForm(existing.id, imagePath);
            if (!"Returned".equals(existing.status) && "Returned".equals(updated.status)) {
                updated.returnedDate = LocalDate.now().toString();
            } else {
                updated.returnedDate = existing.returnedDate;
            }
            copyFields(updated, existing);
            moveToCorrectStack(existing);
            clearForm();
            refreshPage();
            closeReportDialog();
        } catch (IOException e) {
            showError("Could not save the selected photo", e);
        }
    }

    // Warns when a new report looks similar to one already saved.
    private boolean confirmPotentialMatches(ItemNode candidate, String ignoredId) {
        ItemStack matches = new ItemStack();
        int count = collectMatches(mainStack, candidate, ignoredId, matches, 0);
        count = collectMatches(archiveStack, candidate, ignoredId, matches, count);
        if (count == 0) return true;
        JPanel suggestionPanel = new JPanel(new BorderLayout(0, 10));
        suggestionPanel.setBackground(Color.WHITE);
        suggestionPanel.add(new JLabel("Review possible matches before saving this report:"), BorderLayout.NORTH);
        JPanel rows = new JPanel(new GridBagLayout());
        rows.setBackground(Color.WHITE);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTHWEST;
        c.insets = new Insets(4, 4, 4, 4);
        ItemNode match;
        int row = 0;
        while ((match = matches.pop()) != null) {
            ItemNode matchedItem = match;
            c.gridy = row++;
            JPanel card = createMatchCard(matchedItem);
            rows.add(card, c);
        }
        if (count > 5) {
            c.gridy = row;
            rows.add(new JLabel("And " + (count - 5) + " more possible match(es)."), c);
        }
        suggestionPanel.add(new JScrollPane(rows), BorderLayout.CENTER);
        Object[] options = { "Continue report", "Cancel" };
        int answer = JOptionPane.showOptionDialog(frame, suggestionPanel,
            "Possible lost-and-found matches", JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        return answer == 0;
    }

    private JPanel createMatchCard(ItemNode item) {
        JPanel card = RoundedStyle.panel(new BorderLayout(10, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            RoundedStyle.border(new Color(205, 221, 224), 14),
            BorderFactory.createEmptyBorder(7, 8, 7, 8)
        ));
        JLabel photo = new JLabel("No photo", SwingConstants.CENTER);
        photo.setOpaque(true);
        photo.setBackground(new Color(233, 243, 245));
        photo.setForeground(MUTED);
        photo.setPreferredSize(new Dimension(68, 68));
        if (!item.imagePath.isEmpty()) {
            ImageIcon icon = loadImageIcon(item.imagePath, 68, 68);
            if (icon != null) {
                photo.setIcon(icon);
                photo.setText("");
            }
        }
        JPanel details = new JPanel(new BorderLayout(0, 3));
        details.setOpaque(false);
        JLabel name = new JLabel(item.reportType + " · " + item.itemName);
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setForeground(INK);
        JLabel meta = new JLabel("<html>" + item.category + " · " + item.location
            + "<br>" + item.date + "</html>");
        meta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        meta.setForeground(MUTED);
        details.add(name, BorderLayout.NORTH);
        details.add(meta, BorderLayout.CENTER);
        card.add(photo, BorderLayout.WEST);
        card.add(details, BorderLayout.CENTER);
        JButton view = secondaryButton("View");
        view.addActionListener(e -> {
            String previousSelection = selectedId;
            showItemDetails(item.id);
            selectedId = previousSelection;
        });
        card.add(view, BorderLayout.EAST);
        return card;
    }

    private int collectMatches(ItemStack stack, ItemNode candidate, String ignoredId,
            ItemStack matches, int count) {
        ItemNode item;
        while ((item = stack.pop()) != null) {
            if ((ignoredId == null || !ignoredId.equals(item.id))
                    && !item.id.equals(candidate.id)
                    && isPotentialMatch(candidate, item)) {
                count++;
                if (count <= 5) matches.push(new ItemNode(item));
            }
            tempStack.push(item);
        }
        while ((item = tempStack.pop()) != null) stack.push(item);
        return count;
    }

    private boolean isPotentialMatch(ItemNode candidate, ItemNode existing) {
        String candidateName = normalizeForMatch(candidate.itemName);
        String existingName = normalizeForMatch(existing.itemName);
        boolean sameName = candidateName.length() >= 3 && existingName.length() >= 3
            && (candidateName.equals(existingName)
                || candidateName.contains(existingName) || existingName.contains(candidateName));
        String candidateText = normalizeForMatch(candidate.itemName + " " + candidate.description);
        String existingText = normalizeForMatch(existing.itemName + " " + existing.description);
        int sharedWords = countSharedWords(candidateText, existingText);
        String candidateCategory = normalizeForMatch(candidate.category);
        String existingCategory = normalizeForMatch(existing.category);
        boolean sameCategory = !candidateCategory.isEmpty() && candidateCategory.equals(existingCategory);
        String candidateLocation = normalizeForMatch(candidate.location);
        String existingLocation = normalizeForMatch(existing.location);
        boolean sameLocation = candidateLocation.length() >= 3 && existingLocation.length() >= 3
            && (candidateLocation.equals(existingLocation)
                || candidateLocation.contains(existingLocation) || existingLocation.contains(candidateLocation));
        return (sameName && (sameCategory || sameLocation || sharedWords >= 1))
            || (sameCategory && sameLocation)
            || ((sameCategory || sameLocation) && sharedWords >= 2);
    }

    private static String normalizeForMatch(String text) {
        return text.toLowerCase().replaceAll("[^a-z0-9 ]", " ").trim().replaceAll("\\s+", " ");
    }

    private static int countSharedWords(String first, String second) {
        String[] words = first.split(" ");
        int shared = 0;
        for (int index = 0; index < words.length; index++) {
            String word = words[index];
            if (word.length() < 4 || isCommonMatchWord(word) || !containsWord(second, word)) continue;
            boolean alreadyCounted = false;
            for (int i = 0; i < index; i++) if (word.equals(words[i])) alreadyCounted = true;
            if (!alreadyCounted) shared++;
        }
        return shared;
    }

    private static boolean containsWord(String text, String word) {
        for (String candidate : text.split(" ")) {
            if (word.equals(candidate)) return true;
        }
        return false;
    }

    private static boolean isCommonMatchWord(String word) {
        return "item".equals(word) || "found".equals(word) || "lost".equals(word)
            || "with".equals(word) || "this".equals(word) || "that".equals(word)
            || "from".equals(word) || "near".equals(word) || "have".equals(word)
            || "same".equals(word) || "your".equals(word) || "were".equals(word);
    }

    private void updateSelectedStatus() {
        if (selectedId == null) {
            showSelectMessage();
            return;
        }
        ItemNode existing = findById(selectedId);
        if (existing == null) {
            JOptionPane.showMessageDialog(frame, "The selected record no longer exists.",
                "Record unavailable", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String newStatus = (String) statusCombo.getSelectedItem();
        if (newStatus.equals(existing.status)) {
            return;
        }
        ItemNode previous = new ItemNode(existing);
        previous.undoLocation = stackLocation(existing.id);
        undoStack.push(previous);
        String oldStatus = existing.status;
        existing.status = newStatus;
        if ("Returned".equals(newStatus)) existing.returnedDate = LocalDate.now().toString();
        else if ("Returned".equals(oldStatus)) existing.returnedDate = "";
        moveToCorrectStack(existing);
        refreshPage();
    }

    // Moves the selected item into deleted history.
    private void deleteSelected() {
        if (selectedId == null) {
            showSelectMessage();
            return;
        }
        ItemNode existing = findById(selectedId);
        if (existing == null) {
            return;
        }
        if (deletedStack.contains(existing.id)) return;
        int answer = JOptionPane.showConfirmDialog(frame,
            "Move \"" + existing.itemName + "\" to deleted history?",
            "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        ItemNode previous = new ItemNode(existing);
        previous.undoLocation = stackLocation(existing.id);
        undoStack.push(previous);
        removeById(mainStack, existing.id);
        removeById(archiveStack, existing.id);
        existing.deletedDate = LocalDate.now().toString();
        deletedStack.push(existing);
        refreshPage();
    }

    private void undoLastChange() {
        ItemNode entry = undoStack.pop();
        if (entry == null) {
            JOptionPane.showMessageDialog(frame, "There are no administrative changes to undo.");
            return;
        }
        removeById(mainStack, entry.id);
        removeById(archiveStack, entry.id);
        removeById(deletedStack, entry.id);
        if (!"DELETED".equals(entry.undoLocation)) entry.deletedDate = "";
        stackForLocation(entry.undoLocation).push(entry);
        refreshPage();
        JOptionPane.showMessageDialog(frame, "The previous record state has been restored.");
    }

    private void restoreDeleted(String id) {
        ItemNode item = removeById(deletedStack, id);
        if (item == null) return;
        ItemNode previous = new ItemNode(item);
        previous.undoLocation = "DELETED";
        undoStack.push(previous);
        item.deletedDate = "";
        item.status = "Active";
        item.returnedDate = "";
        mainStack.push(item);
        refreshPage();
    }

    private String stackLocation(String id) {
        if (archiveStack.contains(id)) return "ARCHIVE";
        if (deletedStack.contains(id)) return "DELETED";
        return "MAIN";
    }

    private ItemStack stackForLocation(String location) {
        if ("ARCHIVE".equals(location)) return archiveStack;
        if ("DELETED".equals(location)) return deletedStack;
        return mainStack;
    }

    private void moveToCorrectStack(ItemNode item) {
        boolean shouldArchive = isResolved(item.status);
        boolean currentlyArchived = archiveStack.contains(item.id);
        if (shouldArchive == currentlyArchived) {
            return;
        }
        ItemNode moved = removeById(currentlyArchived ? archiveStack : mainStack, item.id);
        if (moved != null) {
            (shouldArchive ? archiveStack : mainStack).push(moved);
        }
    }

    private static boolean isResolved(String status) {
        return "Claimed".equals(status) || "Returned".equals(status);
    }

    // Checks that required report fields are complete.
    private boolean validateForm() {
        String missing = "";
        if (reporterField.getText().trim().isEmpty()) missing = "Reporter name";
        else if (studentIdField.getText().trim().isEmpty()) missing = "Student ID";
        else if (collegeCombo.getSelectedItem() == null
                || "Select college".equals(collegeCombo.getSelectedItem())
                || ((String) collegeCombo.getSelectedItem()).trim().isEmpty()) missing = "College";
        else if (programCombo.getSelectedItem() == null
                || "Select program".equals(programCombo.getSelectedItem())
                || (PROGRAM_NOT_RECORDED.equals(programCombo.getSelectedItem()) && selectedId == null)) {
            missing = "Program";
        }
        else if (contactField.getText().trim().isEmpty()) missing = "Contact number";
        else if (itemNameField.getText().trim().isEmpty()) missing = "Item name";
        else if (descriptionArea.getText().trim().isEmpty()) missing = "Description";
        else if (dateField.getText().trim().isEmpty()) missing = "Date";
        else if (locationField.getText().trim().isEmpty()) missing = "Area found / last seen";
        if (!missing.isEmpty()) {
            JOptionPane.showMessageDialog(frame, missing + " is required.",
                "Incomplete report", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private ItemNode nodeFromForm(String id, String imagePath) {
        ItemNode item = new ItemNode(id, (String) reportTypeCombo.getSelectedItem(),
            reporterField.getText().trim(), studentIdField.getText().trim(),
            (String) collegeCombo.getSelectedItem(), contactField.getText().trim(),
            itemNameField.getText().trim(), descriptionArea.getText().trim(),
            (String) categoryCombo.getSelectedItem(), dateField.getText().trim(),
            locationField.getText().trim(), (String) statusCombo.getSelectedItem(), imagePath);
        String program = (String) programCombo.getSelectedItem();
        item.program = PROGRAM_NOT_RECORDED.equals(program) ? "" : program;
        return item;
    }

    private String storePendingImage(String id, String currentPath) throws IOException {
        if (pendingImage == null) {
            return currentPath == null ? "" : currentPath;
        }
        String sourceName = pendingImage.getFileName().toString();
        int extensionIndex = sourceName.lastIndexOf('.');
        String extension = extensionIndex >= 0 ? sourceName.substring(extensionIndex) : ".img";
        Path directory = Paths.get(IMAGE_DIRECTORY);
        Files.createDirectories(directory);
        Path destination = directory.resolve(id + "_" + System.nanoTime() + extension);
        Files.copy(pendingImage, destination, StandardCopyOption.REPLACE_EXISTING);
        pendingImage = null;
        return IMAGE_DIRECTORY + "/" + destination.getFileName();
    }

    private void clearForm() {
        selectedId = null;
        pendingImage = null;
        reporterField.setText("");
        studentIdField.setText("");
        collegeCombo.removeAllItems();
        collegeCombo.addItem("Select college");
        for (String college : COLLEGES) collegeCombo.addItem(college);
        collegeCombo.setSelectedIndex(0);
        populatePrograms(null);
        contactField.setText("");
        itemNameField.setText("");
        descriptionArea.setText("");
        dateField.setText(currentTimestamp());
        locationField.setText("");
        reportTypeCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        showSavedImage("");
    }

    private ItemNode findById(String id) {
        ItemNode item = findInStack(mainStack, id);
        if (item == null) item = findInStack(archiveStack, id);
        return item == null ? findInStack(deletedStack, id) : item;
    }

    private ItemNode findInStack(ItemStack stack, String id) {
        ItemNode found = null;
        ItemNode item;
        while ((item = stack.pop()) != null) {
            if (item.id.equals(id)) {
                found = item;
            }
            tempStack.push(item);
        }
        while ((item = tempStack.pop()) != null) {
            stack.push(item);
        }
        return found;
    }

    private ItemNode removeById(ItemStack stack, String id) {
        ItemNode removed = null;
        ItemNode item;
        while ((item = stack.pop()) != null) {
            if (item.id.equals(id)) {
                removed = item;
                break;
            }
            tempStack.push(item);
        }
        while ((item = tempStack.pop()) != null) {
            stack.push(item);
        }
        return removed;
    }

    private void showSelectMessage() {
        JOptionPane.showMessageDialog(frame, "Select a record from the table first.",
            "No record selected", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message, IOException e) {
        JOptionPane.showMessageDialog(frame, message + ":\n" + e.getMessage(),
            "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    private void closeReportDialog() {
        if (reportDialog != null) {
            reportDialog.dispose();
            reportDialog = null;
        }
    }

    CountStack createCountStack(int slots) {
        CountStack values = new CountStack();
        for (int i = slots - 1; i >= 0; i--) values.push(0);
        return values;
    }

    // Saves all item lists to the data file.
    void saveData() throws IOException {
        Path file = Paths.get(DATA_FILE);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeStack(writer, mainStack, "MAIN");
            writeStack(writer, archiveStack, "ARCHIVE");
            writeStack(writer, deletedStack, "DELETED");
        }
    }

    private void writeStack(BufferedWriter writer, ItemStack stack, String stackName) throws IOException {
        ItemNode item;
        try {
            while ((item = stack.pop()) != null) {
                tempStack.push(item);
                writer.write(encode(stackName));
                writer.write(',');
                writer.write(encode(item.id));
                writer.write(',');
                writer.write(encode(item.reportType));
                writer.write(',');
                writer.write(encode(item.reporterName));
                writer.write(',');
                writer.write(encode(item.studentId));
                writer.write(',');
                writer.write(encode(item.college));
                writer.write(',');
                writer.write(encode(item.contact));
                writer.write(',');
                writer.write(encode(item.itemName));
                writer.write(',');
                writer.write(encode(item.description));
                writer.write(',');
                writer.write(encode(item.category));
                writer.write(',');
                writer.write(encode(item.date));
                writer.write(',');
                writer.write(encode(item.location));
                writer.write(',');
                writer.write(encode(item.status));
                writer.write(',');
                writer.write(encode(item.imagePath));
                writer.write(',');
                writer.write(encode(item.deletedDate));
                writer.write(',');
                writer.write(encode(item.returnedDate));
                writer.write(',');
                writer.write(encode(item.program));
                writer.newLine();
            }
        } finally {
            restoreStack(tempStack, stack);
        }
    }

    private void loadData() throws IOException {
        Path file = Paths.get(DATA_FILE);
        if (!Files.exists(file)) {
            return;
        }
        ItemStack mainBuffer = new ItemStack();
        ItemStack archiveBuffer = new ItemStack();
        ItemStack deletedBuffer = new ItemStack();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                CsvLineReader fields = new CsvLineReader(line);
                int fieldCount = fields.fieldCount();
                if (fieldCount != 14 && fieldCount != 15 && fieldCount != 16 && fieldCount != 17) {
                    throw new IOException("Invalid record format in the data file.");
                }
                try {
                    String stackName = decode(fields.nextField());
                    ItemNode item = new ItemNode(decode(fields.nextField()), decode(fields.nextField()),
                        decode(fields.nextField()), decode(fields.nextField()), decode(fields.nextField()),
                        decode(fields.nextField()), decode(fields.nextField()), decode(fields.nextField()),
                        decode(fields.nextField()), decode(fields.nextField()), decode(fields.nextField()),
                        decode(fields.nextField()), decode(fields.nextField()));
                    if (fieldCount >= 15) item.deletedDate = decode(fields.nextField());
                    if (fieldCount >= 16) {
                        item.returnedDate = decode(fields.nextField());
                    }
                    if (fieldCount >= 17) item.program = decode(fields.nextField());
                    if ("MAIN".equals(stackName)) {
                        mainBuffer.push(item);
                    } else if ("ARCHIVE".equals(stackName)) {
                        archiveBuffer.push(item);
                    } else if ("DELETED".equals(stackName)) {
                        deletedBuffer.push(item);
                    } else {
                        throw new IOException("Unknown stack in the data file: " + stackName);
                    }
                    try {
                        nextId = Math.max(nextId, Long.parseLong(item.id));
                    } catch (NumberFormatException ignored) {
                        // IDs remain usable as strings even if a legacy record is non-numeric.
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid encoded value in the data file.", e);
                }
            }
        }
        restoreStack(mainBuffer, mainStack);
        restoreStack(archiveBuffer, archiveStack);
        restoreStack(deletedBuffer, deletedStack);
    }

    private static void restoreStack(ItemStack buffer, ItemStack destination) {
        ItemNode item;
        while ((item = buffer.pop()) != null) {
            destination.push(item);
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static void copyFields(ItemNode source, ItemNode destination) {
        destination.reportType = source.reportType;
        destination.reporterName = source.reporterName;
        destination.studentId = source.studentId;
        destination.college = source.college;
        destination.program = source.program;
        destination.contact = source.contact;
        destination.itemName = source.itemName;
        destination.description = source.description;
        destination.category = source.category;
        destination.date = source.date;
        destination.location = source.location;
        destination.status = source.status;
        destination.imagePath = source.imagePath;
        destination.deletedDate = source.deletedDate;
        destination.returnedDate = source.returnedDate;
    }

}

// This refreshes the displayed records when a search field changes.
final class RefreshingDocumentListener implements DocumentListener {
    private final Runnable refresh;

    // Saves a refresh action for later text changes.
    RefreshingDocumentListener(Runnable refresh) {
        this.refresh = refresh;
    }

    // Refreshes after text is inserted.
    @Override
    public void insertUpdate(DocumentEvent event) {
        refresh.run();
    }

    // Refreshes after text is removed.
    @Override
    public void removeUpdate(DocumentEvent event) {
        refresh.run();
    }

    // Refreshes after the text change style is used.
    @Override
    public void changedUpdate(DocumentEvent event) {
        refresh.run();
    }
}

// This provides common rounded panel and button styles.
final class RoundedStyle implements Border {
    private static final int PANEL_ARC = 18;

    private final Color color;
    private final int arc;

    // Saves the style settings for a rounded item.
    private RoundedStyle(Color color, int arc) {
        this.color = color;
        this.arc = arc;
    }

    static JPanel panel() {
        return panel(new FlowLayout());
    }

    // Creates a rounded panel with the given layout.
    static JPanel panel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    // Creates a rounded custom button.
    static JButton button(String text) {
        JButton button = new JButton(text) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getBackground();
                if (getModel().isPressed()) {
                    fill = fill.darker();
                } else if (getModel().isRollover()) {
                    fill = fill.brighter();
                }
                g.setColor(fill);
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                if (hasFocus()) {
                    g.setColor(new Color(249, 115, 22));
                    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 22, 22);
                }
                g.setFont(getFont());
                g.setColor(isEnabled() ? getForeground() : getForeground().darker());
                java.awt.FontMetrics metrics = g.getFontMetrics();
                Insets insets = getInsets();
                int textWidth = metrics.stringWidth(getText());
                int availableWidth = getWidth() - insets.left - insets.right;
                int textX = insets.left;
                if (getHorizontalAlignment() == SwingConstants.CENTER) {
                    textX += (availableWidth - textWidth) / 2;
                } else if (getHorizontalAlignment() == SwingConstants.RIGHT) {
                    textX += availableWidth - textWidth;
                }
                int textY = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
                g.drawString(getText(), textX, textY);
                g.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return button;
    }

    // Creates a rounded border with the chosen color.
    static Border border(Color color, int arc) {
        return new RoundedStyle(color, arc);
    }

    @Override
    public void paintBorder(Component component, Graphics graphics, int x, int y, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(x + 1, y + 1, width - 3, height - 4, arc, arc);
        if (component instanceof JPanel && !component.isOpaque()) {
            g.setColor(new Color(16, 43, 69, 18));
            g.fill(new RoundRectangle2D.Float(x + 1, y + 4, width - 3, height - 4, arc, arc));
            Color surface = component.getBackground();
            if (App.TEAL.equals(surface)) {
                g.setColor(surface);
            } else {
                g.setPaint(new GradientPaint(
                    x, y, blend(surface, Color.WHITE, 0.48f),
                    x, y + height, blend(surface, new Color(225, 246, 245), 0.30f)
                ));
            }
            g.fill(shape);
            if (!App.TEAL.equals(surface)) {
                g.setColor(new Color(255, 255, 255, 185));
                g.draw(new RoundRectangle2D.Float(x + 2, y + 2, width - 5, height - 5, arc, arc));
            }
        }
        g.setColor(color);
        g.draw(shape);
        g.dispose();
    }

    private static Color blend(Color base, Color tint, float amount) {
        return new Color(
            Math.round(base.getRed() * (1 - amount) + tint.getRed() * amount),
            Math.round(base.getGreen() * (1 - amount) + tint.getGreen() * amount),
            Math.round(base.getBlue() * (1 - amount) + tint.getBlue() * amount)
        );
    }

    @Override
    public Insets getBorderInsets(Component component) {
        return new Insets(1, 1, 1, 1);
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
