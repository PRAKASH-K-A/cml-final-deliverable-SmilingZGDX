public class Execution {

    private String buyOrderId;
    private String sellOrderId;
    private String symbol;
    private char side;
    private double quantity;
    private double price;

    public Execution(String buyOrderId, String sellOrderId,
                     String symbol, char side,
                     double quantity, double price) {
        this.buyOrderId = buyOrderId;
        this.sellOrderId = sellOrderId;
        this.symbol = symbol;
        this.side = side;
        this.quantity = quantity;
        this.price = price;
    }

    public String getSymbol() { return symbol; }
    public double getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getBuyOrderId() { return buyOrderId; }
public String getSellOrderId() { return sellOrderId; }
public char getSide() { return side; }
}