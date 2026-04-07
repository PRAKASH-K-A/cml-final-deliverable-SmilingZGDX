public class Security {

    private String symbol;
    private String securityType;
    private int lotSize;

    public String getsecurityType() { return securityType; }
    public int getlotSize() { return lotSize; }

    public Security(String symbol, String securityType, int lotSize) {
        this.symbol = symbol;
        this.securityType = securityType;
        this.lotSize = lotSize;
    }

    public String getSymbol() { return symbol; }
}