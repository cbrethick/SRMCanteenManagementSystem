import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;
import java.net.URL;
import java.awt.image.BufferedImage;

public class SRMCanteenSystem extends JFrame {
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/srm_canteen";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Rcb@2007";

    // Image directory path - relative to project root or use resource loading
    private static final String IMAGE_DIR = "images/";

    // Food items data (now including image filenames directly)
    private List<FoodItem> foodItems = new ArrayList<>();

    // UI Components
    private JTabbedPane tabbedPane;
    private JPanel homePanel, menuPanel, orderPanel, ordersPanel, contactPanel;
    private JButton loginButton, profileButton, cartButton;

    // Data structures
    private Map<Integer, Integer> cart = new HashMap<>();
    private List<Order> orders = new ArrayList<>();

    // User info
    private boolean isLoggedIn = false;
    private boolean isAdmin = false;
    private String currentUser = null;
    private int currentUserId = -1;

    public SRMCanteenSystem() {
        initializeDatabase();
        initializeFoodItems(); // Initialize food items directly instead of loading from DB
        initializeUI();
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            Statement stmt = conn.createStatement();

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100), " +
                    "is_admin BOOLEAN DEFAULT FALSE)");

            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT NOT NULL, " +
                    "total DECIMAL(10,2) NOT NULL, " +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "prep_time INT, " +
                    "status VARCHAR(20) DEFAULT 'Preparing', " +
                    "FOREIGN KEY (user_id) REFERENCES users(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "order_id INT NOT NULL, " +
                    "food_item_name VARCHAR(100) NOT NULL, " +
                    "quantity INT NOT NULL, " +
                    "price DECIMAL(10,2) NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(id))");

            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE username = 'admin'");
            rs.next();
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO users (username, password, is_admin) VALUES ('admin', 'admin123', TRUE)");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeFoodItems() {
        foodItems.clear();

        // South Indian
        foodItems.add(new FoodItem(1, "Masala Dosa", 80.0, "South Indian", "masala_dosa.jpg"));
        foodItems.add(new FoodItem(2, "Idli Sambar", 60.0, "South Indian", "idli_sambar.jpg"));
        foodItems.add(new FoodItem(3, "Vada", 40.0, "South Indian", "vada.jpg"));
        foodItems.add(new FoodItem(4, "Uttapam", 70.0, "South Indian", "uttapam.jpg"));
        foodItems.add(new FoodItem(5, "Pongal", 65.0, "South Indian", "pongal.jpg"));
        foodItems.add(new FoodItem(6, "Rava Upma", 55.0, "South Indian", "rava_upma.jpg"));
        foodItems.add(new FoodItem(7, "Mysore Bonda", 45.0, "South Indian", "mysore_bonda.jpg"));
        foodItems.add(new FoodItem(8, "Medu Vada", 50.0, "South Indian", "medu_vada.jpg"));
        foodItems.add(new FoodItem(9, "Ven Pongal", 60.0, "South Indian", "ven_pongal.jpg"));
        foodItems.add(new FoodItem(10, "Appam", 75.0, "South Indian", "appam.jpg"));

        // North Indian
        foodItems.add(new FoodItem(11, "Butter Chicken", 180.0, "North Indian", "butter_chicken.jpg"));
        foodItems.add(new FoodItem(12, "Paneer Tikka", 160.0, "North Indian", "paneer_tikka.jpg"));
        foodItems.add(new FoodItem(13, "Dal Makhani", 120.0, "North Indian", "dal_makhani.jpg"));
        foodItems.add(new FoodItem(14, "Chole Bhature", 120.0, "North Indian", "chole_bhature.jpg"));
        foodItems.add(new FoodItem(15, "Aloo Paratha", 70.0, "North Indian", "aloo_paratha.jpg"));
        foodItems.add(new FoodItem(16, "Palak Paneer", 150.0, "North Indian", "palak_paneer.jpg"));
        foodItems.add(new FoodItem(17, "Malai Kofta", 160.0, "North Indian", "malai_kofta.jpg"));
        foodItems.add(new FoodItem(18, "Rajma Chawal", 110.0, "North Indian", "rajma_chawal.jpg"));
        foodItems.add(new FoodItem(19, "Kadai Chicken", 170.0, "North Indian", "kadai_chicken.jpg"));
        foodItems.add(new FoodItem(20, "Matar Paneer", 140.0, "North Indian", "matar_paneer.jpg"));

        // Chinese
        foodItems.add(new FoodItem(21, "Veg Fried Rice", 120.0, "Chinese", "veg_fried_rice.jpg"));
        foodItems.add(new FoodItem(22, "Chicken Manchurian", 160.0, "Chinese", "chicken_manchurian.jpg"));
        foodItems.add(new FoodItem(23, "Veg Noodles", 100.0, "Chinese", "veg_noodles.jpg"));
        foodItems.add(new FoodItem(24, "Schezwan Chicken", 170.0, "Chinese", "schezwan_chicken.jpg"));
        foodItems.add(new FoodItem(25, "Gobi Manchurian", 130.0, "Chinese", "gobi_manchurian.jpg"));
        foodItems.add(new FoodItem(26, "Chilli Paneer", 140.0, "Chinese", "chilli_paneer.jpg"));
        foodItems.add(new FoodItem(27, "Egg Fried Rice", 130.0, "Chinese", "egg_fried_rice.jpg"));
        foodItems.add(new FoodItem(28, "Veg Spring Roll", 90.0, "Chinese", "veg_spring_roll.jpg"));
        foodItems.add(new FoodItem(29, "Chicken Noodles", 140.0, "Chinese", "chicken_noodles.jpg"));
        foodItems.add(new FoodItem(30, "Sweet and Sour Veg", 120.0, "Chinese", "sweet_sour_veg.jpg"));

        // Snacks
        foodItems.add(new FoodItem(31, "Vada Pav", 30.0, "Snacks", "vada_pav.jpg"));
        foodItems.add(new FoodItem(32, "Samosa", 25.0, "Snacks", "samosa.jpg"));
        foodItems.add(new FoodItem(33, "Pani Puri", 40.0, "Snacks", "pani_puri.jpg"));
        foodItems.add(new FoodItem(34, "Bhel Puri", 50.0, "Snacks", "bhel_puri.jpg"));
        foodItems.add(new FoodItem(35, "Dabeli", 35.0, "Snacks", "dabeli.jpg"));
        foodItems.add(new FoodItem(36, "Kachori", 30.0, "Snacks", "kachori.jpg"));
        foodItems.add(new FoodItem(37, "Aloo Tikki", 40.0, "Snacks", "aloo_tikki.jpg"));
        foodItems.add(new FoodItem(38, "Dhokla", 45.0, "Snacks", "dhokla.jpg"));
        foodItems.add(new FoodItem(39, "Pakora", 35.0, "Snacks", "pakora.jpg"));
        foodItems.add(new FoodItem(40, "Bread Pakora", 40.0, "Snacks", "bread_pakora.jpg"));

        // Desserts
        foodItems.add(new FoodItem(41, "Gulab Jamun", 50.0, "Desserts", "gulab_jamun.jpg"));
        foodItems.add(new FoodItem(42, "Rasgulla", 45.0, "Desserts", "rasgulla.jpg"));
        foodItems.add(new FoodItem(43, "Kheer", 40.0, "Desserts", "kheer.jpg"));
        foodItems.add(new FoodItem(44, "Jalebi", 55.0, "Desserts", "jalebi.jpg"));
        foodItems.add(new FoodItem(45, "Kulfi", 35.0, "Desserts", "kulfi.jpg"));

        // Beverages
        foodItems.add(new FoodItem(46, "Tea", 20.0, "Beverages", "tea.jpg"));
        foodItems.add(new FoodItem(47, "Coffee", 25.0, "Beverages", "coffee.jpg"));
        foodItems.add(new FoodItem(48, "Masala Chai", 30.0, "Beverages", "masala_chai.jpg"));
        foodItems.add(new FoodItem(49, "Cold Coffee", 50.0, "Beverages", "cold_coffee.jpg"));
        foodItems.add(new FoodItem(50, "Mango Lassi", 60.0, "Beverages", "mango_lassi.jpg"));

        // Juices
        foodItems.add(new FoodItem(51, "Orange Juice", 40.0, "Juices", "orange_juice.jpg"));
        foodItems.add(new FoodItem(52, "Apple Juice", 45.0, "Juices", "apple_juice.jpg"));
        foodItems.add(new FoodItem(53, "Pineapple Juice", 50.0, "Juices", "pineapple_juice.jpg"));
        foodItems.add(new FoodItem(54, "Watermelon Juice", 35.0, "Juices", "watermelon_juice.jpg"));
        foodItems.add(new FoodItem(55, "Grape Juice", 45.0, "Juices", "grape_juice.jpg"));
        foodItems.add(new FoodItem(56, "Pomegranate Juice", 55.0, "Juices", "pomegranate_juice.jpg"));
        foodItems.add(new FoodItem(57, "Mango Juice", 50.0, "Juices", "mango_juice.jpg"));
        foodItems.add(new FoodItem(58, "Lemon Juice", 30.0, "Juices", "lemon_juice.jpg"));
        foodItems.add(new FoodItem(59, "Carrot Juice", 35.0, "Juices", "carrot_juice.jpg"));
        foodItems.add(new FoodItem(60, "Mixed Fruit Juice", 55.0, "Juices", "mixed_fruit_juice.jpg"));
        foodItems.add(new FoodItem(61, "Strawberry Juice", 60.0, "Juices", "strawberry_juice.jpg"));
        foodItems.add(new FoodItem(62, "Kiwi Juice", 65.0, "Juices", "kiwi_juice.jpg"));
        foodItems.add(new FoodItem(63, "Papaya Juice", 40.0, "Juices", "papaya_juice.jpg"));
        foodItems.add(new FoodItem(64, "Guava Juice", 45.0, "Juices", "guava_juice.jpg"));
        foodItems.add(new FoodItem(65, "Cucumber Juice", 30.0, "Juices", "cucumber_juice.jpg"));
        foodItems.add(new FoodItem(66, "Beetroot Juice", 40.0, "Juices", "beetroot_juice.jpg"));
        foodItems.add(new FoodItem(67, "Coconut Water", 25.0, "Juices", "coconut_water.jpg"));
        foodItems.add(new FoodItem(68, "Sugarcane Juice", 30.0, "Juices", "sugarcane_juice.jpg"));
        foodItems.add(new FoodItem(69, "Mosambi Juice", 35.0, "Juices", "mosambi_juice.jpg"));
        foodItems.add(new FoodItem(70, "Chikoo Juice", 50.0, "Juices", "chikoo_juice.jpg"));

        // Continental
        foodItems.add(new FoodItem(71, "Grilled Chicken Sandwich", 120.0, "Continental", "grilled_chicken_sandwich.jpg"));
        foodItems.add(new FoodItem(72, "Vegetable Pasta", 110.0, "Continental", "vegetable_pasta.jpg"));
        foodItems.add(new FoodItem(73, "Cheese Pizza", 180.0, "Continental", "cheese_pizza.jpg"));
        foodItems.add(new FoodItem(74, "Vegetable Burger", 90.0, "Continental", "vegetable_burger.jpg"));
        foodItems.add(new FoodItem(75, "French Fries", 60.0, "Continental", "french_fries.jpg"));

        // Salads
        foodItems.add(new FoodItem(76, "Greek Salad", 100.0, "Salads", "greek_salad.jpg"));
        foodItems.add(new FoodItem(77, "Caesar Salad", 120.0, "Salads", "caesar_salad.jpg"));
        foodItems.add(new FoodItem(78, "Fruit Salad", 80.0, "Salads", "fruit_salad.jpg"));
        foodItems.add(new FoodItem(79, "Sprouts Salad", 70.0, "Salads", "sprouts_salad.jpg"));
        foodItems.add(new FoodItem(80, "Cucumber Tomato Salad", 60.0, "Salads", "cucumber_tomato_salad.jpg"));
    }

    private ImageIcon loadImage(String imageName) {
        try {
            // First try to load from file system (for development)
            File imageFile = new File(IMAGE_DIR + imageName);
            if (imageFile.exists()) {
                ImageIcon icon = new ImageIcon(imageFile.getAbsolutePath());
                Image scaledImage = icon.getImage().getScaledInstance(250, 180, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }

            // If not found in file system, try to load from resources
            URL imageUrl = getClass().getClassLoader().getResource(IMAGE_DIR + imageName);
            if (imageUrl != null) {
                ImageIcon icon = new ImageIcon(imageUrl);
                Image scaledImage = icon.getImage().getScaledInstance(250, 180, Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImage);
            }

            // If image not found, return placeholder
            return createPlaceholderIcon();
        } catch (Exception e) {
            return createPlaceholderIcon();
        }
    }

    private ImageIcon createPlaceholderIcon() {
        // Create a placeholder image with text
        BufferedImage image = new BufferedImage(250, 180, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = image.createGraphics();

        // Set background
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.fillRect(0, 0, 250, 180);

        // Set text
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.BOLD, 14));
        String text = "No Image";
        FontMetrics fm = g2d.getFontMetrics();
        int x = (250 - fm.stringWidth(text)) / 2;
        int y = (180 - fm.getHeight()) / 2 + fm.getAscent();
        g2d.drawString(text, x, y);

        g2d.dispose();
        return new ImageIcon(image);
    }

    private void initializeUI() {
        setTitle("SRM Kattankulathur Canteen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(34, 139, 34));
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));

        JLabel titleLabel = new JLabel("SRM Kattankulathur Canteen");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        loginButton = new JButton("Login");
        loginButton.addActionListener(e -> showLoginDialog());

        profileButton = new JButton("Profile");
        profileButton.addActionListener(e -> showProfileDialog());
        profileButton.setVisible(false);

        cartButton = new JButton("Cart (0)");
        cartButton.addActionListener(e -> showCartDialog());

        buttonPanel.add(loginButton);
        buttonPanel.add(profileButton);
        buttonPanel.add(cartButton);

        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(buttonPanel, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();
        homePanel = createHomePanel();
        menuPanel = createMenuPanel();
        orderPanel = createOrderPanel();
        ordersPanel = createOrdersPanel();
        contactPanel = createContactPanel();

        tabbedPane.addTab("Home", homePanel);
        tabbedPane.addTab("Menu", menuPanel);
        tabbedPane.addTab("Order Now", orderPanel);
        tabbedPane.addTab("Your Orders", ordersPanel);
        tabbedPane.addTab("Contact", contactPanel);

        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        setVisible(true);
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        // Header Section
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 250, 252));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JLabel welcomeLabel = new JLabel("Welcome to SRM Kattankulathur Canteen", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        welcomeLabel.setForeground(new Color(15, 46, 83));
        welcomeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, new Color(34, 139, 34)),
                BorderFactory.createEmptyBorder(0, 0, 15, 0)
        ));

        JLabel taglineLabel = new JLabel("Serving Excellence, One Meal at a Time", SwingConstants.CENTER);
        taglineLabel.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        taglineLabel.setForeground(new Color(106, 114, 128));
        taglineLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        headerPanel.add(welcomeLabel, BorderLayout.CENTER);
        headerPanel.add(taglineLabel, BorderLayout.SOUTH);

        // Main Content Panel
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(248, 250, 252));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));

        // Introduction Text
        JTextArea introArea = new JTextArea();
        introArea.setText("SRM Canteen is committed to providing a diverse culinary experience with " +
                "emphasis on quality, hygiene, and affordability. Our dedicated team works " +
                "tirelessly to serve nutritious and delicious meals that cater to the " +
                "diverse tastes of our SRM community.");
        introArea.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        introArea.setEditable(false);
        introArea.setBackground(contentPanel.getBackground());
        introArea.setLineWrap(true);
        introArea.setWrapStyleWord(true);
        introArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));
        introArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Features Panel with modern cards
        JPanel featuresPanel = new JPanel(new GridLayout(2, 3, 25, 25));
        featuresPanel.setBackground(contentPanel.getBackground());
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 40, 0));
        featuresPanel.setMaximumSize(new Dimension(1000, 300));

        String[] features = {
                "South Indian Specialties",
                "North Indian Cuisine",
                "Chinese Food",
                "Fresh Juices & Beverages",
                "Desserts & Snacks",
                "Hygienic Kitchen"
        };

        String[] icons = {"🍛", "🍲", "🍜", "🥤", "🍰", "⭐"};

        for (int i = 0; i < features.length; i++) {
            JPanel featureCard = createFeatureCard(features[i], icons[i]);
            featuresPanel.add(featureCard);
        }

        // Bottom Info Panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(new Color(15, 46, 83));
        infoPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(34, 139, 34), 2),
                BorderFactory.createEmptyBorder(25, 40, 25, 40)
        ));

        JTextArea promiseArea = new JTextArea();
        promiseArea.setText("✓ 100% Hygiene Standards\n" +
                "✓ Fresh Ingredients Daily\n" +
                "✓ Affordable Pricing\n" +
                "✓ Quick Service\n" +
                "✓ Student-Friendly Environment");
        promiseArea.setFont(new Font("Segoe UI", Font.BOLD, 16));
        promiseArea.setForeground(Color.WHITE);
        promiseArea.setEditable(false);
        promiseArea.setBackground(new Color(15, 46, 83));
        promiseArea.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel commitmentLabel = new JLabel("Our Commitment to You", SwingConstants.CENTER);
        commitmentLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        commitmentLabel.setForeground(new Color(34, 139, 34));
        commitmentLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        infoPanel.add(commitmentLabel, BorderLayout.NORTH);
        infoPanel.add(promiseArea, BorderLayout.CENTER);

        // Assemble content panel
        contentPanel.add(introArea);
        contentPanel.add(featuresPanel);
        contentPanel.add(infoPanel);

        // Add all components to main panel
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(contentPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFeatureCard(String title, String icon) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        // Add shadow effect
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        iconLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(new Color(15, 46, 83));

        card.add(iconLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Our Menu", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel menuGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        menuGrid.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        menuGrid.setBackground(Color.WHITE);

        for (FoodItem item : foodItems) {
            menuGrid.add(createFoodItemPanel(item, false));
        }

        JScrollPane scrollPane = new JScrollPane(menuGrid);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Order Food", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel foodGrid = new JPanel(new GridLayout(0, 2, 15, 15));
        foodGrid.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        foodGrid.setBackground(Color.WHITE);

        for (FoodItem item : foodItems) {
            foodGrid.add(createFoodItemPanel(item, true));
        }

        JScrollPane scrollPane = new JScrollPane(foodGrid);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Your Orders", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel ordersPanel = new JPanel();
        ordersPanel.setLayout(new BoxLayout(ordersPanel, BoxLayout.Y_AXIS));
        ordersPanel.setBackground(Color.WHITE);

        loadUserOrders();
        for (Order order : orders) {
            ordersPanel.add(createOrderPanel(order));
        }

        JScrollPane scrollPane = new JScrollPane(ordersPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createContactPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Contact Us", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        JPanel contactInfo = new JPanel(new GridLayout(4, 1, 10, 10));
        contactInfo.setBorder(BorderFactory.createEmptyBorder(50, 100, 50, 100));
        contactInfo.setBackground(Color.WHITE);

        JLabel address = new JLabel("📍 Location: SRM Kattankulathur Campus, Building 12", SwingConstants.CENTER);
        JLabel phone = new JLabel("📞 Phone: +91 9876543210", SwingConstants.CENTER);
        JLabel email = new JLabel("📧 Email: srmcanteen@srm.edu.in", SwingConstants.CENTER);
        JLabel hours = new JLabel("⏰ Hours: 8:00 AM - 8:00 PM (Mon-Sat)", SwingConstants.CENTER);

        address.setFont(new Font("Arial", Font.PLAIN, 16));
        phone.setFont(new Font("Arial", Font.PLAIN, 16));
        email.setFont(new Font("Arial", Font.PLAIN, 16));
        hours.setFont(new Font("Arial", Font.PLAIN, 16));

        contactInfo.add(address);
        contactInfo.add(phone);
        contactInfo.add(email);
        contactInfo.add(hours);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(contactInfo, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFoodItemPanel(FoodItem item, boolean showAddButton) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 2));
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(300, 250));

        // Load image using the improved method with larger size
        JLabel imageLabel = new JLabel(loadImage(item.getImageUrl()));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(250, 180));

        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        detailsPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel categoryLabel = new JLabel(item.getCategory());
        categoryLabel.setForeground(Color.GRAY);
        categoryLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        JLabel priceLabel = new JLabel("₹" + item.getPrice());
        priceLabel.setForeground(Color.BLUE);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBackground(Color.WHITE);
        southPanel.add(priceLabel, BorderLayout.CENTER);

        if (showAddButton) {
            JButton addButton = new JButton("Add to Cart");
            addButton.setFont(new Font("Arial", Font.BOLD, 14));
            addButton.setBackground(new Color(34, 139, 34));
            addButton.setForeground(Color.WHITE);
            addButton.addActionListener(e -> addToCart(item.getId()));
            southPanel.add(addButton, BorderLayout.EAST);
        }

        detailsPanel.add(nameLabel, BorderLayout.NORTH);
        detailsPanel.add(categoryLabel, BorderLayout.CENTER);
        detailsPanel.add(southPanel, BorderLayout.SOUTH);

        panel.add(imageLabel, BorderLayout.CENTER);
        panel.add(detailsPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createOrderPanel(Order order) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setBackground(Color.WHITE);

        JLabel orderLabel = new JLabel("Order #" + order.getId() + " - ₹" + order.getTotal());
        orderLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel detailsLabel = new JLabel("Date: " + order.getDate() + " | Status: " + order.getStatus());
        detailsLabel.setForeground(Color.GRAY);

        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.add(orderLabel, BorderLayout.NORTH);
        infoPanel.add(detailsLabel, BorderLayout.SOUTH);

        panel.add(infoPanel, BorderLayout.CENTER);

        return panel;
    }

    private void showLoginDialog() {
        JDialog loginDialog = new JDialog(this, "Login", true);
        loginDialog.setSize(300, 200);
        loginDialog.setLayout(new GridLayout(4, 2, 10, 10));
        loginDialog.setLocationRelativeTo(this);

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");
        JButton cancelBtn = new JButton("Cancel");

        loginDialog.add(userLabel);
        loginDialog.add(userField);
        loginDialog.add(passLabel);
        loginDialog.add(passField);
        loginDialog.add(loginBtn);
        loginDialog.add(registerBtn);
        loginDialog.add(new JLabel());
        loginDialog.add(cancelBtn);

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());

            if (authenticateUser(username, password)) {
                isLoggedIn = true;
                currentUser = username;
                loginButton.setText("Logout");
                profileButton.setVisible(true);
                loginDialog.dispose();
                JOptionPane.showMessageDialog(this, "Login successful!");
            } else {
                JOptionPane.showMessageDialog(loginDialog, "Invalid credentials!");
            }
        });

        registerBtn.addActionListener(e -> showRegistrationDialog(loginDialog));
        cancelBtn.addActionListener(e -> loginDialog.dispose());

        loginDialog.setVisible(true);
    }

    private void showRegistrationDialog(JDialog parent) {
        JDialog registerDialog = new JDialog(parent, "Register", true);
        registerDialog.setSize(350, 250);
        registerDialog.setLayout(new GridLayout(5, 2, 10, 10));
        registerDialog.setLocationRelativeTo(parent);

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();
        JLabel emailLabel = new JLabel("Email:");
        JTextField emailField = new JTextField();
        JButton registerBtn = new JButton("Register");
        JButton cancelBtn = new JButton("Cancel");

        registerDialog.add(userLabel);
        registerDialog.add(userField);
        registerDialog.add(passLabel);
        registerDialog.add(passField);
        registerDialog.add(emailLabel);
        registerDialog.add(emailField);
        registerDialog.add(registerBtn);
        registerDialog.add(cancelBtn);
        registerDialog.add(new JLabel());
        registerDialog.add(new JLabel());

        registerBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            String email = emailField.getText();

            if (registerUser(username, password, email)) {
                JOptionPane.showMessageDialog(registerDialog, "Registration successful!");
                registerDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(registerDialog, "Registration failed! Username may already exist.");
            }
        });

        cancelBtn.addActionListener(e -> registerDialog.dispose());

        registerDialog.setVisible(true);
    }

    private boolean authenticateUser(String username, String password) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("SELECT id, is_admin FROM users WHERE username = ? AND password = ?")) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                currentUserId = rs.getInt("id");
                isAdmin = rs.getBoolean("is_admin");
                return true;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }
        return false;
    }

    private boolean registerUser(String username, String password, String email) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, password, email) VALUES (?, ?, ?)")) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, email);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private void showProfileDialog() {
        JOptionPane.showMessageDialog(this,
                "Username: " + currentUser + "\n" +
                        "User ID: " + currentUserId + "\n" +
                        "Status: " + (isAdmin ? "Admin" : "Regular User"),
                "Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showCartDialog() {
        if (!isLoggedIn) {
            JOptionPane.showMessageDialog(this, "Please login first!");
            return;
        }

        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        JDialog cartDialog = new JDialog(this, "Shopping Cart", true);
        cartDialog.setSize(400, 300);
        cartDialog.setLayout(new BorderLayout());
        cartDialog.setLocationRelativeTo(this);

        DefaultListModel<String> listModel = new DefaultListModel<>();
        double total = 0;

        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            FoodItem item = getFoodItemById(entry.getKey());
            if (item != null) {
                int quantity = entry.getValue();
                double itemTotal = item.getPrice() * quantity;
                total += itemTotal;
                listModel.addElement(item.getName() + " x " + quantity + " = ₹" + itemTotal);
            }
        }

        JList<String> cartList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(cartList);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        JLabel totalLabel = new JLabel("Total: ₹" + total);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton checkoutBtn = new JButton("Checkout");
        JButton clearBtn = new JButton("Clear Cart");
        JButton closeBtn = new JButton("Close");

        buttonPanel.add(checkoutBtn);
        buttonPanel.add(clearBtn);
        buttonPanel.add(closeBtn);

        bottomPanel.add(totalLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        cartDialog.add(scrollPane, BorderLayout.CENTER);
        cartDialog.add(bottomPanel, BorderLayout.SOUTH);

        checkoutBtn.addActionListener(e -> {
            if (checkoutOrder()) {
                cart.clear();
                updateCartButton();
                cartDialog.dispose();
                JOptionPane.showMessageDialog(this, "Order placed successfully!");
            }
        });

        clearBtn.addActionListener(e -> {
            cart.clear();
            updateCartButton();
            cartDialog.dispose();
            JOptionPane.showMessageDialog(this, "Cart cleared!");
        });

        closeBtn.addActionListener(e -> cartDialog.dispose());

        cartDialog.setVisible(true);
    }

    private void addToCart(int itemId) {
        if (!isLoggedIn) {
            JOptionPane.showMessageDialog(this, "Please login first!");
            return;
        }

        cart.put(itemId, cart.getOrDefault(itemId, 0) + 1);
        updateCartButton();
        JOptionPane.showMessageDialog(this, "Item added to cart!");
    }

    private void updateCartButton() {
        int totalItems = cart.values().stream().mapToInt(Integer::intValue).sum();
        cartButton.setText("Cart (" + totalItems + ")");
    }

    private FoodItem getFoodItemById(int id) {
        return foodItems.stream().filter(item -> item.getId() == id).findFirst().orElse(null);
    }

    private boolean checkoutOrder() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            conn.setAutoCommit(false);

            // Calculate total
            double total = 0;
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                FoodItem item = getFoodItemById(entry.getKey());
                if (item != null) {
                    total += item.getPrice() * entry.getValue();
                }
            }

            // Insert order
            PreparedStatement orderStmt = conn.prepareStatement(
                    "INSERT INTO orders (user_id, total, prep_time) VALUES (?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            orderStmt.setInt(1, currentUserId);
            orderStmt.setDouble(2, total);
            orderStmt.setInt(3, 20); // 20 minutes prep time
            orderStmt.executeUpdate();

            ResultSet rs = orderStmt.getGeneratedKeys();
            int orderId = -1;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // Insert order items
            PreparedStatement itemStmt = conn.prepareStatement(
                    "INSERT INTO order_items (order_id, food_item_name, quantity, price) VALUES (?, ?, ?, ?)"
            );

            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                FoodItem item = getFoodItemById(entry.getKey());
                if (item != null) {
                    itemStmt.setInt(1, orderId);
                    itemStmt.setString(2, item.getName());
                    itemStmt.setInt(3, entry.getValue());
                    itemStmt.setDouble(4, item.getPrice());
                    itemStmt.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Checkout error: " + e.getMessage());
            return false;
        }
    }

    private void loadUserOrders() {
        if (!isLoggedIn) return;

        orders.clear();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC")) {

            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = new Order(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getDouble("total"),
                        rs.getString("order_date"),
                        rs.getInt("prep_time"),
                        rs.getString("status")
                );
                orders.add(order);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) { e.printStackTrace(); }
        SwingUtilities.invokeLater(() -> new SRMCanteenSystem());
    }

    class FoodItem {
        private int id;
        private String name;
        private double price;
        private String category;
        private String imageUrl;

        public FoodItem(int id, String name, double price, String category, String imageUrl) {
            this.id = id; this.name = name; this.price = price;
            this.category = category; this.imageUrl = imageUrl;
        }
        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
        public String getImageUrl() { return imageUrl; }
    }

    class Order {
        private int id, userId, prepTime;
        private double total;
        private String date, status;
        public Order(int id, int userId, double total, String date, int prepTime, String status) {
            this.id=id; this.userId=userId; this.total=total;
            this.date=date; this.prepTime=prepTime; this.status=status;
        }
        public int getId() { return id; }
        public int getUserId() { return userId; }
        public double getTotal() { return total; }
        public String getDate() { return date; }
        public int getPrepTime() { return prepTime; }
        public String getStatus() { return status; }
    }
}