import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class OrderViewer extends JFrame {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/srm_canteen";
    private static final String DB_USER = "abc";
    private static final String DB_PASSWORD = "123";

    private JTable ordersTable;
    private JTable orderItemsTable;
    private DefaultTableModel ordersModel;
    private DefaultTableModel orderItemsModel;

    public OrderViewer() {
        setTitle("SRM Canteen - Order Viewer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        initializeUI();
        loadOrders();

        setVisible(true);
    }

    private void initializeUI() {
        // Main panel with split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(300);

        // Orders panel (top)
        JPanel ordersPanel = new JPanel(new BorderLayout());
        ordersPanel.setBorder(BorderFactory.createTitledBorder("Orders"));

        ordersModel = new DefaultTableModel(new String[]{
                "Order ID", "User ID", "Total", "Order Date", "Prep Time", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ordersTable = new JTable(ordersModel);
        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = ordersTable.getSelectedRow();
                if (selectedRow != -1) {
                    int orderId = (Integer) ordersModel.getValueAt(selectedRow, 0);
                    loadOrderItems(orderId);
                }
            }
        });

        JScrollPane ordersScrollPane = new JScrollPane(ordersTable);
        ordersPanel.add(ordersScrollPane, BorderLayout.CENTER);

        // Order items panel (bottom)
        JPanel itemsPanel = new JPanel(new BorderLayout());
        itemsPanel.setBorder(BorderFactory.createTitledBorder("Order Items"));

        orderItemsModel = new DefaultTableModel(new String[]{
                "Item ID", "Food Item", "Quantity", "Price", "Subtotal"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderItemsTable = new JTable(orderItemsModel);
        JScrollPane itemsScrollPane = new JScrollPane(orderItemsTable);
        itemsPanel.add(itemsScrollPane, BorderLayout.CENTER);

        // Refresh button
        JButton refreshButton = new JButton("Refresh Orders");
        refreshButton.addActionListener(e -> loadOrders());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(refreshButton);

        // Add components to split pane
        splitPane.setTopComponent(ordersPanel);
        splitPane.setBottomComponent(itemsPanel);

        // Add to main frame
        setLayout(new BorderLayout());
        add(splitPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadOrders() {
        ordersModel.setRowCount(0); // Clear existing data

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM orders ORDER BY order_date DESC")) {

            while (rs.next()) {
                ordersModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getDouble("total"),
                        rs.getTimestamp("order_date"),
                        rs.getInt("prep_time"),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading orders: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadOrderItems(int orderId) {
        orderItemsModel.setRowCount(0); // Clear existing data

        String sql = "SELECT oi.*, fi.name as food_name " +
                "FROM order_items oi " +
                "JOIN food_items fi ON oi.food_item_id = fi.id " +
                "WHERE oi.order_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int quantity = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double subtotal = quantity * price;

                orderItemsModel.addRow(new Object[]{
                        rs.getInt("food_item_id"),
                        rs.getString("food_name"),
                        quantity,
                        price,
                        subtotal
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading order items: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Set look and feel to system default
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new OrderViewer());
    }
}