import quickfix.*;
import quickfix.field.*;

import java.util.*;
import java.util.concurrent.BlockingQueue;

public class OrderApplication implements Application {

    // 🔹 OrderBooks (one per symbol)
    private Map<String, OrderBook> orderBooks = new HashMap<>();

    public OrderApplication(BlockingQueue<Order> dbQueue) {
        //TODO Auto-generated constructor stub
    }

    @Override
    public void onCreate(SessionID sessionId) {
        System.out.println("Session Created: " + sessionId);
    }

    @Override
    public void onLogon(SessionID sessionId) {
        System.out.println("LOGON Success: " + sessionId);
    }

    @Override
    public void onLogout(SessionID sessionId) {
        System.out.println("LOGOUT: " + sessionId);
    }

    @Override
    public void toAdmin(Message message, SessionID sessionId) {
        // No change needed
    }

    @Override
    public void fromAdmin(Message message, SessionID sessionId)
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, RejectLogon {
        // No change needed
    }

    @Override
    public void toApp(Message message, SessionID sessionId) throws DoNotSend {
        // Outgoing business messages
    }

    @Override
    public void fromApp(Message message, SessionID sessionId)
            throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {

        String msgType = message.getHeader().getString(MsgType.FIELD);

        if (msgType.equals(MsgType.ORDER_SINGLE)) {
            processNewOrder(message, sessionId);
        } else {
            System.out.println("Unknown Message Type: " + msgType);
        }
    }

    // 🔹 CORE ORDER PROCESSING
    private void processNewOrder(Message message, SessionID sessionId) {

        try {
            // 🔹 Extract FIX fields
            String clOrdId = message.getString(ClOrdID.FIELD);
            String symbol = message.getString(Symbol.FIELD);
            char side = message.getChar(Side.FIELD);
            double quantity = message.getDouble(OrderQty.FIELD);
            double price = message.getDouble(Price.FIELD);

            System.out.println("\n--- NEW ORDER RECEIVED ---");
            System.out.println("ID: " + clOrdId +
                    " | Symbol: " + symbol +
                    " | Side: " + (side == '1' ? "BUY" : "SELL") +
                    " | Qty: " + quantity +
                    " | Price: " + price);

            // 🔹 Basic validation
            if (quantity <= 0 || price <= 0) {
                sendReject(message, sessionId, "Invalid Price or Quantity");
                return;
            }

            // 🔹 Create Order Object
            Order order = new Order(clOrdId, symbol, side, price, quantity);

            // 🔹 ACK FIRST (low latency)
            acceptOrder(message, sessionId);

            // 🔹 Get/Create OrderBook for symbol
            OrderBook book = orderBooks.computeIfAbsent(symbol, k -> new OrderBook());

            // 🔹 MATCHING ENGINE (Lab 7)
            List<Execution> trades = book.match(order);

            // 🔹 Print trades (VERY IMPORTANT for evaluation)
            for (Execution trade : trades) {
                System.out.println("TRADE EXECUTED -> "
        + trade.getSymbol()
        + " | Qty=" + trade.getQuantity()
        + " | Price=" + trade.getPrice()
        + " | BuyOrder=" + trade.getBuyOrderId()
        + " | SellOrder=" + trade.getSellOrderId());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 SEND ACK (ExecutionReport NEW)
    private void acceptOrder(Message request, SessionID sessionId) {

        try {
            quickfix.fix44.ExecutionReport ack = new quickfix.fix44.ExecutionReport();

            ack.set(new OrderID("ORD_" + System.currentTimeMillis()));
            ack.set(new ExecID("EXEC_" + System.currentTimeMillis()));
            ack.set(new ClOrdID(request.getString(ClOrdID.FIELD)));
            ack.set(new Symbol(request.getString(Symbol.FIELD)));
            ack.set(new Side(request.getChar(Side.FIELD)));

            ack.set(new ExecType(ExecType.NEW));
            ack.set(new OrdStatus(OrdStatus.NEW));

            ack.set(new LeavesQty(request.getDouble(OrderQty.FIELD)));
            ack.set(new CumQty(0));
            ack.set(new AvgPx(0));

            Session.sendToTarget(ack, sessionId);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔹 SEND REJECT
    private void sendReject(Message request, SessionID sessionId, String reason) {

        try {
            Message reject = new Message();

            reject.getHeader().setString(MsgType.FIELD, MsgType.REJECT);

            reject.setString(Text.FIELD, reason);
            reject.setString(ClOrdID.FIELD, request.getString(ClOrdID.FIELD));

            Session.sendToTarget(reject, sessionId);

            System.out.println("ORDER REJECTED: " + reason);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void loadSecurities() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'loadSecurities'");
    }

    public void start() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'start'");
    }
}