import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class InsertFoodItems {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/srm_canteen";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Rcb@2007";

    public static void main(String[] args) {
        String[][] foodItems = {
                // South Indian
                {"Masala Dosa","80","South Indian","images/masala_dosa.jpg"},
                {"Idli Sambar","60","South Indian","images/idli_sambar.jpg"},
                {"Vada","40","South Indian","images/vada.jpg"},
                {"Uttapam","70","South Indian","images/uttapam.jpg"},
                {"Pongal","65","South Indian","images/pongal.jpg"},
                {"Rava Upma","55","South Indian","images/rava_upma.jpg"},
                {"Mysore Bonda","50","South Indian","images/mysore_bonda.jpg"},
                {"Medu Vada","45","South Indian","images/medu_vada.jpg"},
                {"Ven Pongal","75","South Indian","images/ven_pongal.jpg"},
                {"Appam","60","South Indian","images/appam.jpg"},

                // North Indian
                {"Butter Chicken","180","North Indian","images/butter_chicken.jpg"},
                {"Paneer Tikka","160","North Indian","images/paneer_tikka.jpg"},
                {"Dal Makhani","120","North Indian","images/dal_makhani.jpg"},
                {"Chole Bhature","100","North Indian","images/chole_bhature.jpg"},
                {"Aloo Paratha","70","North Indian","images/aloo_paratha.jpg"},
                {"Palak Paneer","150","North Indian","images/palak_paneer.jpg"},
                {"Malai Kofta","160","North Indian","images/malai_kofta.jpg"},
                {"Rajma Chawal","110","North Indian","images/rajma_chawal.jpg"},
                {"Kadai Chicken","190","North Indian","images/kadai_chicken.jpg"},
                {"Matar Paneer","140","North Indian","images/matar_paneer.jpg"},

                // Chinese
                {"Veg Fried Rice","120","Chinese","images/veg_fried_rice.jpg"},
                {"Chicken Manchurian","160","Chinese","images/chicken_manchurian.jpg"},
                {"Veg Noodles","110","Chinese","images/veg_noodles.jpg"},
                {"Schezwan Chicken","180","Chinese","images/schezwan_chicken.jpg"},
                {"Gobi Manchurian","130","Chinese","images/gobi_manchurian.jpg"},
                {"Chilli Paneer","150","Chinese","images/chilli_paneer.jpg"},
                {"Egg Fried Rice","130","Chinese","images/egg_fried_rice.jpg"},
                {"Veg Spring Roll","90","Chinese","images/veg_spring_roll.jpg"},
                {"Chicken Noodles","140","Chinese","images/chicken_noodles.jpg"},
                {"Sweet and Sour Veg","120","Chinese","images/sweet_sour_veg.jpg"},

                // Snacks
                {"Vada Pav","30","Snacks","images/vada_pav.jpg"},
                {"Samosa","20","Snacks","images/samosa.jpg"},
                {"Pani Puri","40","Snacks","images/pani_puri.jpg"},
                {"Bhel Puri","50","Snacks","images/bhel_puri.jpg"},
                {"Dabeli","35","Snacks","images/dabeli.jpg"},
                {"Kachori","25","Snacks","images/kachori.jpg"},
                {"Aloo Tikki","40","Snacks","images/aloo_tikki.jpg"},
                {"Dhokla","45","Snacks","images/dhokla.jpg"},
                {"Pakora","30","Snacks","images/pakora.jpg"},
                {"Bread Pakora","35","Snacks","images/bread_pakora.jpg"},

                // Desserts
                {"Gulab Jamun","50","Desserts","images/gulab_jamun.jpg"},
                {"Rasgulla","45","Desserts","images/rasgulla.jpg"},
                {"Kheer","60","Desserts","images/kheer.jpg"},
                {"Jalebi","40","Desserts","images/jalebi.jpg"},
                {"Kulfi","55","Desserts","images/kulfi.jpg"},

                // Beverages
                {"Tea","20","Beverages","images/tea.jpg"},
                {"Coffee","30","Beverages","images/coffee.jpg"},
                {"Masala Chai","25","Beverages","images/masala_chai.jpg"},
                {"Cold Coffee","50","Beverages","images/cold_coffee.jpg"},
                {"Mango Lassi","60","Beverages","images/mango_lassi.jpg"},

                // Juices
                {"Orange Juice","40","Juices","images/orange_juice.jpg"},
                {"Apple Juice","45","Juices","images/apple_juice.jpg"},
                {"Pineapple Juice","50","Juices","images/pineapple_juice.jpg"},
                {"Watermelon Juice","40","Juices","images/watermelon_juice.jpg"},
                {"Grape Juice","45","Juices","images/grape_juice.jpg"},
                {"Pomegranate Juice","60","Juices","images/pomegranate_juice.jpg"},
                {"Mango Juice","55","Juices","images/mango_juice.jpg"},
                {"Lemon Juice","30","Juices","images/lemon_juice.jpg"},
                {"Carrot Juice","40","Juices","images/carrot_juice.jpg"},
                {"Mixed Fruit Juice","55","Juices","images/mixed_fruit_juice.jpg"},
                {"Strawberry Juice","60","Juices","images/strawberry_juice.jpg"},
                {"Kiwi Juice","65","Juices","images/kiwi_juice.jpg"},
                {"Papaya Juice","45","Juices","images/papaya_juice.jpg"},
                {"Guava Juice","40","Juices","images/guava_juice.jpg"},
                {"Cucumber Juice","35","Juices","images/cucumber_juice.jpg"},
                {"Beetroot Juice","45","Juices","images/beetroot_juice.jpg"},
                {"Coconut Water","30","Juices","images/coconut_water.jpg"},
                {"Sugarcane Juice","25","Juices","images/sugarcane_juice.jpg"},
                {"Mosambi Juice","40","Juices","images/mosambi_juice.jpg"},
                {"Chikoo Juice","45","Juices","images/chikoo_juice.jpg"},

                // Continental
                {"Grilled Chicken Sandwich","120","Continental","images/grilled_chicken_sandwich.jpg"},
                {"Vegetable Pasta","140","Continental","images/vegetable_pasta.jpg"},
                {"Cheese Pizza","180","Continental","images/cheese_pizza.jpg"},
                {"Vegetable Burger","100","Continental","images/vegetable_burger.jpg"},
                {"French Fries","80","Continental","images/french_fries.jpg"},

                // Salads
                {"Greek Salad","110","Salads","images/greek_salad.jpg"},
                {"Caesar Salad","130","Salads","images/caesar_salad.jpg"},
                {"Fruit Salad","90","Salads","images/fruit_salad.jpg"},
                {"Sprouts Salad","70","Salads","images/sprouts_salad.jpg"},
                {"Cucumber Tomato Salad","60","Salads","images/cucumber_tomato_salad.jpg"}
        };

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            String sql = "INSERT INTO food_items (name, price, category, image_url) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);

            for (String[] item : foodItems) {
                pstmt.setString(1, item[0]);
                pstmt.setDouble(2, Double.parseDouble(item[1]));
                pstmt.setString(3, item[2]);
                pstmt.setString(4, item[3]);
                pstmt.executeUpdate();
            }

            System.out.println("All food items inserted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}