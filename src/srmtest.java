import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.File;

public class srmtest extends JFrame {
    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/srm_canteen";
    private static final String DB_USER = "abc";
    private static final String DB_PASSWORD = "123";

    // UI Components
    private JTabbedPane tabbedPane;
    private JPanel homePanel, menuPanel, orderPanel, ordersPanel, contactPanel;
    private JButton loginButton, profileButton, cartButton;
    private JLabel cartCountLabel;

    // Data structures
    private List<FoodItem> foodItems = new ArrayList<>();
    private Map<Integer, Integer> cart = new HashMap<>();
    private List<Order> orders = new ArrayList<>();

    // User info
    private boolean isLoggedIn = false;
    private boolean isAdmin = false;
    private String currentUser = null;

    // Image directory
    private static final String IMAGE_DIR = "/Users/rethickcb/IdeaProjects/SRM Canteen Management System/images";

    public srmtest() {
        initializeDatabase();
        loadFoodItems();
        initializeUI();
    }

    private void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Create tables if they don't exist
            Statement stmt = conn.createStatement();

            // Users table
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "password VARCHAR(100) NOT NULL, " +
                    "email VARCHAR(100), " +
                    "is_admin BOOLEAN DEFAULT FALSE)");

            // Food items table
            stmt.execute("CREATE TABLE IF NOT EXISTS food_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "price DECIMAL(10,2) NOT NULL, " +
                    "category VARCHAR(50) NOT NULL, " +
                    "image_url VARCHAR(255))");

            // Orders table
            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "user_id INT NOT NULL, " +
                    "total DECIMAL(10,2) NOT NULL, " +
                    "order_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "prep_time INT, " +
                    "status VARCHAR(20) DEFAULT 'Preparing', " +
                    "FOREIGN KEY (user_id) REFERENCES users(id))");

            // Order items table
            stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "order_id INT NOT NULL, " +
                    "food_item_id INT NOT NULL, " +
                    "quantity INT NOT NULL, " +
                    "price DECIMAL(10,2) NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(id), " +
                    "FOREIGN KEY (food_item_id) REFERENCES food_items(id))");

            // Insert default admin user if not exists
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE username = 'admin'");
            rs.next();
            if (rs.getInt(1) == 0) {
                stmt.execute("INSERT INTO users (username, password, is_admin) VALUES " +
                        "('admin', 'admin123', TRUE)");
            }

            // Insert sample food items if table is empty
            rs = stmt.executeQuery("SELECT COUNT(*) FROM food_items");
            rs.next();
            if (rs.getInt(1) == 0) {
                insertSampleFoodItems(stmt);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void insertSampleFoodItems(Statement stmt) throws SQLException {
        String[] items = {
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Masala Dosa', 80, 'South Indian', 'masala_dosa.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Idli Sambar', 60, 'South Indian', 'idli_sambar.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Butter Chicken', 180, 'North Indian', 'butter_chicken.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Paneer Tikka', 160, 'North Indian', 'paneer_tikka.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Veg Fried Rice', 120, 'Chinese', 'veg_fried_rice.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Gulab Jamun', 50, 'Desserts', 'gulab_jamun.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Tea', 20, 'Beverages', 'tea.jpg')",
                "INSERT INTO food_items (name, price, category, image_url) VALUES " +
                        "('Orange Juice', 40, 'Juices', 'orange_juice.jpg')"
        };

        for (String sql : items) {
            stmt.execute(sql);
        }
    }

    private void loadFoodItems() {
        foodItems.clear();
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM food_items")) {

            while (rs.next()) {
                FoodItem item = new FoodItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getString("category"),
                        rs.getString("image_url")
                );
                foodItems.add(item);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading food items: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void initializeUI() {
        setTitle("SRM Kattankulathur Canteen");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        // Create header panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(34, 139, 34)); // Forest green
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

        // Create tabbed pane
        tabbedPane = new JTabbedPane();

        // Create panels for each tab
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

        // Add components to frame
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 255, 240)); // Honeydew

        // Welcome message
        JLabel welcomeLabel = new JLabel("Welcome to SRM Kattankulathur Canteen");
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // Description
        JTextArea description = new JTextArea("Indulge in a diverse range of cuisines 🍴 right on campus, " +
                "with a vast selection of mouthwatering dishes 🤤 available at your fingertips. " +
                "From street food 🌮 to gourmet meals 🍴, enjoy your favorite food 🍔 whenever you want, " +
                "delivered straight to you 🚪 with no lines or waiting ⏰.      " +
                "\n" +
                "\n \t By:    " +
                "    \n \t  \t Jeffery - RA2411056010001" +
                "    \n \t  \t Dheepak - RA2411056010007" +
                "    \n \t  \t Rethick - RA2411056010016 ");


        description.setFont(new Font("Arial", Font.PLAIN, 16));
        description.setWrapStyleWord(true);
        description.setLineWrap(true);
        description.setOpaque(false);
        description.setEditable(false);
        description.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // Top selling items
        JLabel topSellingLabel = new JLabel("Top Selling Items");
        topSellingLabel.setFont(new Font("Arial", Font.BOLD, 20));
        topSellingLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 0));

        JPanel itemsPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        // Add some sample items (in a real app, these would be loaded from DB)
        for (int i = 0; i < 8 && i < foodItems.size(); i++) {
            FoodItem item = foodItems.get(i);
            JPanel itemPanel = createFoodItemPanel(item, false);
            itemsPanel.add(itemPanel);
        }

        // Quote panel
        JPanel quotePanel = new JPanel(new BorderLayout());
        quotePanel.setBackground(Color.WHITE);
        quotePanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JLabel quoteLabel = new JLabel("<html><i>\"At SRM Kattankulathur Canteen, we are dedicated to serving you the finest " +
                "flavors from across India, crafted with love using fresh ingredients and traditional recipes, " +
                "bringing you joy and comfort with every bite.\"</i></html>");
        quoteLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        quotePanel.add(quoteLabel, BorderLayout.CENTER);

        // Add components to home panel
        panel.add(welcomeLabel, BorderLayout.NORTH);
        panel.add(description, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(topSellingLabel, BorderLayout.NORTH);
        southPanel.add(itemsPanel, BorderLayout.CENTER);
        southPanel.add(quotePanel, BorderLayout.SOUTH);

        panel.add(southPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Group food items by category
        Map<String, List<FoodItem>> categorizedItems = new HashMap<>();
        for (FoodItem item : foodItems) {
            categorizedItems.computeIfAbsent(item.getCategory(), k -> new ArrayList<>()).add(item);
        }

        JPanel categoriesPanel = new JPanel();
        categoriesPanel.setLayout(new BoxLayout(categoriesPanel, BoxLayout.Y_AXIS));

        for (String category : categorizedItems.keySet()) {
            JLabel categoryLabel = new JLabel(category);
            categoryLabel.setFont(new Font("Arial", Font.BOLD, 18));
            categoryLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 0));

            JPanel itemsPanel = new JPanel(new GridLayout(0, 1, 5, 5));
            itemsPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 10));

            for (FoodItem item : categorizedItems.get(category)) {
                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

                JLabel nameLabel = new JLabel(item.getName());
                JLabel priceLabel = new JLabel("₹" + item.getPrice());
                priceLabel.setForeground(Color.BLUE);

                itemPanel.add(nameLabel, BorderLayout.WEST);
                itemPanel.add(priceLabel, BorderLayout.EAST);
                itemPanel.setPreferredSize(new Dimension(300, 30));

                itemsPanel.add(itemPanel);
            }

            categoriesPanel.add(categoryLabel);
            categoriesPanel.add(itemsPanel);
        }

        JScrollPane scrollPane = new JScrollPane(categoriesPanel);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createOrderPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Filter by category
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel filterLabel = new JLabel("Filter by Category:");
        JComboBox<String> categoryCombo = new JComboBox<>();
        categoryCombo.addItem("All");

        // Get unique categories
        for (FoodItem item : foodItems) {
            String category = item.getCategory();
            if (!categoryCombo.getItemAt(0).equals(category)) {
                boolean found = false;
                for (int i = 0; i < categoryCombo.getItemCount(); i++) {
                    if (categoryCombo.getItemAt(i).equals(category)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    categoryCombo.addItem(category);
                }
            }
        }

        categoryCombo.addActionListener(e -> filterItems((String) categoryCombo.getSelectedItem()));

        filterPanel.add(filterLabel);
        filterPanel.add(categoryCombo);

        // Food items panel
        JPanel itemsPanel = new JPanel(new GridLayout(0, 4, 10, 10));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (FoodItem item : foodItems) {
            JPanel itemPanel = createFoodItemPanel(item, true);
            itemsPanel.add(itemPanel);
        }

        JScrollPane scrollPane = new JScrollPane(itemsPanel);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFoodItemPanel(FoodItem item, boolean showAddButton) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        panel.setBackground(Color.WHITE);

        // Load image
        ImageIcon imageIcon = loadImage(item.getImageUrl());
        JLabel imageLabel = new JLabel(imageIcon);
        imageLabel.setPreferredSize(new Dimension(150, 100));
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Details panel
        JPanel detailsPanel = new JPanel(new BorderLayout());
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel nameLabel = new JLabel(item.getName());
        JLabel categoryLabel = new JLabel(item.getCategory());
        categoryLabel.setForeground(Color.GRAY);
        JLabel priceLabel = new JLabel("₹" + item.getPrice());
        priceLabel.setForeground(Color.BLUE);
        priceLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(priceLabel, BorderLayout.CENTER);

        if (showAddButton) {
            JButton addButton = new JButton("Add to Cart");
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

    private ImageIcon loadImage(String imageName) {
        try {
            String imagePath = IMAGE_DIR + imageName;
            File imageFile = new File(imagePath);

            if (imageFile.exists()) {
                ImageIcon icon = new ImageIcon(imagePath);
                Image image = icon.getImage().getScaledInstance(150, 100, Image.SCALE_SMOOTH);
                return new ImageIcon(image);
            } else {
                // Return a placeholder if image doesn't exist
                return createPlaceholderIcon();
            }
        } catch (Exception e) {
            return createPlaceholderIcon();
        }
    }

    private ImageIcon createPlaceholderIcon() {
        // Create a placeholder image with text
        Image image = new ImageIcon().getImage();
        return new ImageIcon(image);
    }

    private JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel titleLabel = new JLabel("Your Orders");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JTextArea ordersArea = new JTextArea();
        ordersArea.setEditable(false);
        ordersArea.setText("No orders yet. Please place an order first.");

        // In a real app, you would load orders from database for the current user
        JScrollPane scrollPane = new JScrollPane(ordersArea);

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createContactPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(Color.WHITE);

        JLabel addressLabel = new JLabel("Address: SRM Institute of Science and Technology, Kattankulathur Campus, Chennai");
        JLabel phoneLabel = new JLabel("Phone: +91 1234567890");
        JLabel emailLabel = new JLabel("Email: canteen@srmkattankulathur.edu.in");
        JLabel hoursLabel = new JLabel("Hours: Monday to Friday, 8:00 AM to 5:00 PM");

        panel.add(addressLabel);
        panel.add(phoneLabel);
        panel.add(emailLabel);
        panel.add(hoursLabel);

        return panel;
    }

    private void filterItems(String category) {
        // This would filter the items in the order panel based on category
        // Implementation would update the order panel to show only items from selected category
        JOptionPane.showMessageDialog(this, "Filtering by: " + category);
    }

    private void addToCart(int itemId) {
        cart.put(itemId, cart.getOrDefault(itemId, 0) + 1);
        updateCartCount();
        JOptionPane.showMessageDialog(this, "Item added to cart!");
    }

    private void updateCartCount() {
        int total = 0;
        for (int count : cart.values()) {
            total += count;
        }
        cartButton.setText("Cart (" + total + ")");
    }

    private void showCartDialog() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Your cart is empty!");
            return;
        }

        JDialog cartDialog = new JDialog(this, "Your Cart", true);
        cartDialog.setSize(400, 500);
        cartDialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout());

        // Cart items
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        double total = 0;
        for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
            int itemId = entry.getKey();
            int quantity = entry.getValue();

            FoodItem item = findFoodItemById(itemId);
            if (item != null) {
                double itemTotal = item.getPrice() * quantity;
                total += itemTotal;

                JPanel itemPanel = new JPanel(new BorderLayout());
                itemPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));

                JLabel nameLabel = new JLabel(item.getName() + " x " + quantity);
                JLabel priceLabel = new JLabel("₹" + itemTotal);

                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                JButton removeButton = new JButton("-");
                JButton addButton = new JButton("+");

                removeButton.addActionListener(e -> {
                    if (quantity > 1) {
                        cart.put(itemId, quantity - 1);
                    } else {
                        cart.remove(itemId);
                    }
                    cartDialog.dispose();
                    showCartDialog();
                });

                addButton.addActionListener(e -> {
                    cart.put(itemId, quantity + 1);
                    cartDialog.dispose();
                    showCartDialog();
                });

                buttonPanel.add(removeButton);
                buttonPanel.add(addButton);

                itemPanel.add(nameLabel, BorderLayout.WEST);
                itemPanel.add(priceLabel, BorderLayout.CENTER);
                itemPanel.add(buttonPanel, BorderLayout.EAST);

                itemsPanel.add(itemPanel);
            }
        }

        JScrollPane scrollPane = new JScrollPane(itemsPanel);

        // Total and place order button
        JPanel totalPanel = new JPanel(new BorderLayout());
        totalPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel totalLabel = new JLabel("Total: ₹" + total);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton placeOrderButton = new JButton("Place Order");
        double finalTotal = total;
        placeOrderButton.addActionListener(e -> {
            placeOrder(finalTotal);
            cartDialog.dispose();
        });

        totalPanel.add(totalLabel, BorderLayout.WEST);
        totalPanel.add(placeOrderButton, BorderLayout.EAST);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(totalPanel, BorderLayout.SOUTH);

        cartDialog.add(panel);
        cartDialog.setVisible(true);
    }

    private void placeOrder(double total) {
        if (!isLoggedIn) {
            JOptionPane.showMessageDialog(this, "Please login to place an order!");
            showLoginDialog();
            return;
        }

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            // Get user ID
            int userId = getUserId(currentUser);

            // Insert order
            String sql = "INSERT INTO orders (user_id, total, prep_time) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            pstmt.setInt(1, userId);
            pstmt.setDouble(2, total);
            pstmt.setInt(3, (int) (Math.random() * 20) + 10); // Random prep time 10-30 mins

            pstmt.executeUpdate();

            // Get generated order ID
            ResultSet rs = pstmt.getGeneratedKeys();
            int orderId = -1;
            if (rs.next()) {
                orderId = rs.getInt(1);
            }

            // Insert order items
            sql = "INSERT INTO order_items (order_id, food_item_id, quantity, price) VALUES (?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);

            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                int itemId = entry.getKey();
                int quantity = entry.getValue();
                FoodItem item = findFoodItemById(itemId);

                pstmt.setInt(1, orderId);
                pstmt.setInt(2, itemId);
                pstmt.setInt(3, quantity);
                pstmt.setDouble(4, item.getPrice());
                pstmt.addBatch();
            }

            pstmt.executeBatch();

            // Clear cart
            cart.clear();
            updateCartCount();

            JOptionPane.showMessageDialog(this, "Order placed successfully! Total: ₹" + total);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error placing order: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getUserId(String username) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement("SELECT id FROM users WHERE username = ?")) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        return -1;
    }

    private FoodItem findFoodItemById(int id) {
        for (FoodItem item : foodItems) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private void showLoginDialog() {
        JDialog loginDialog = new JDialog(this, "Login", true);
        loginDialog.setSize(350, 250);
        loginDialog.setLocationRelativeTo(this);
        loginDialog.setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField();

        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField();

        JLabel typeLabel = new JLabel("Login Type:");
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"User", "Admin"});

        JButton loginBtn = new JButton("Login");
        JButton cancelBtn = new JButton("Cancel");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(loginBtn);
        buttonPanel.add(cancelBtn);

        panel.add(userLabel);
        panel.add(userField);
        panel.add(passLabel);
        panel.add(passField);
        panel.add(typeLabel);
        panel.add(typeCombo);
        panel.add(new JLabel()); // Empty cell
        panel.add(new JLabel()); // Empty cell

        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            String loginType = (String) typeCombo.getSelectedItem();

            if (authenticateUser(username, password, "Admin".equals(loginType))) {
                isLoggedIn = true;
                isAdmin = "Admin".equals(loginType);
                currentUser = username;

                loginButton.setVisible(false);
                profileButton.setVisible(true);
                profileButton.setText(username);

                loginDialog.dispose();
                JOptionPane.showMessageDialog(this, "Login successful!");
            } else {
                JOptionPane.showMessageDialog(loginDialog, "Invalid credentials!",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> loginDialog.dispose());

        loginDialog.add(panel, BorderLayout.CENTER);
        loginDialog.add(buttonPanel, BorderLayout.SOUTH);
        loginDialog.setVisible(true);
    }

    private boolean authenticateUser(String username, String password, boolean isAdmin) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(
                     "SELECT * FROM users WHERE username = ? AND password = ? AND is_admin = ?")) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.setBoolean(3, isAdmin);

            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Authentication error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void showProfileDialog() {
        JOptionPane.showMessageDialog(this,
                "Username: " + currentUser + "\n" +
                        "Account Type: " + (isAdmin ? "Admin" : "User"),
                "Profile", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new SRMCanteenSystem());
    }

    // FoodItem class to represent food items
    class FoodItem {
        private int id;
        private String name;
        private double price;
        private String category;
        private String imageUrl;

        public FoodItem(int id, String name, double price, String category, String imageUrl) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.category = category;
            this.imageUrl = imageUrl;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public double getPrice() { return price; }
        public String getCategory() { return category; }
        public String getImageUrl() { return imageUrl; }
    }

    // Order class to represent orders
    class Order {
        private int id;
        private int userId;
        private double total;
        private String date;
        private int prepTime;
        private String status;

        public Order(int id, int userId, double total, String date, int prepTime, String status) {
            this.id = id;
            this.userId = userId;
            this.total = total;
            this.date = date;
            this.prepTime = prepTime;
            this.status = status;
        }

        public int getId() { return id; }
        public int getUserId() { return userId; }
        public double getTotal() { return total; }
        public String getDate() { return date; }
        public int getPrepTime() { return prepTime; }
        public String getStatus() { return status; }
    }
}