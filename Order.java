public class Order {

    private String orderId;
    private String clOrdID;
    private String symbol;
    private char side;
    private double price;
    private double quantity;

    public Order(String clOrdID, String symbol, char side, double price, double quantity) {
    this.clOrdID = clOrdID;
    this.symbol = symbol;
    this.side = side;
    this.price = price;
    this.quantity = quantity;
}

    public String getOrderId() { return orderId; }
    public String getClOrdID() { return clOrdID; }
    public String getSymbol() { return symbol; }
    public char getSide() { return side; }
    public double getPrice() { return price; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) {
    this.quantity = quantity;
}
}