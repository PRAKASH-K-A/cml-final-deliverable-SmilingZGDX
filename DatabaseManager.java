import java.sql.*;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/trading_system";
    private static final String USER = "root";
    private static final String PASS = "saumyamysql";

    public static void insertOrder(Order order) {

        String sql = "INSERT INTO orders (order_id, cl_ord_id, symbol, side, price, quantity, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, order.getOrderId());
            pstmt.setString(2, order.getClOrdID());
            pstmt.setString(3, order.getSymbol());
            pstmt.setString(4, String.valueOf(order.getSide()));
            pstmt.setDouble(5, order.getPrice());
            pstmt.setDouble(6, order.getQuantity());
            pstmt.setString(7, "NEW");

            pstmt.executeUpdate();

            System.out.println("Inserted: " + order.getClOrdID());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}