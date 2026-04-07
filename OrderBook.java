import java.util.*;
import java.util.concurrent.*;

public class OrderBook {

    private NavigableMap<Double, List<Order>> bids =
            new ConcurrentSkipListMap<>(Collections.reverseOrder());

    private NavigableMap<Double, List<Order>> asks =
            new ConcurrentSkipListMap<>();

    public synchronized List<Execution> match(Order incoming) {
        List<Execution> executions = new ArrayList<>();

        if (incoming.getSide() == '1') {
            matchOrder(incoming, asks, executions);
        } else {
            matchOrder(incoming, bids, executions);
        }

        if (incoming.getQuantity() > 0) {
            addToBook(incoming);
        }

        return executions;
    }

    private void addToBook(Order order) {
        NavigableMap<Double, List<Order>> side =
                (order.getSide() == '1') ? bids : asks;

        side.computeIfAbsent(order.getPrice(),
                k -> new LinkedList<>()).add(order);
    }

    private void matchOrder(Order incoming,
                            NavigableMap<Double, List<Order>> oppositeSide,
                            List<Execution> trades) {

        while (incoming.getQuantity() > 0 && !oppositeSide.isEmpty()) {

            Double bestPrice = oppositeSide.firstKey();
            boolean isBuy = (incoming.getSide() == '1');

            // 🔹 Price condition (CRITICAL)
            if (isBuy && incoming.getPrice() < bestPrice) break;
            if (!isBuy && incoming.getPrice() > bestPrice) break;

            List<Order> ordersAtLevel = oppositeSide.get(bestPrice);
            Order resting = ordersAtLevel.get(0);

            double tradeQty = Math.min(
                    incoming.getQuantity(),
                    resting.getQuantity()
            );

            // 🔹 Trade at RESTING PRICE (Lab requirement)
            Execution exec = new Execution(
                    incoming.getClOrdID(),
                    resting.getClOrdID(),
                    incoming.getSymbol(),
                    incoming.getSide(),
                    tradeQty,
                    bestPrice
            );

            trades.add(exec);

            // 🔹 Update quantities (THIS is why setter is needed in Order.java)
            incoming.setQuantity(incoming.getQuantity() - tradeQty);
            resting.setQuantity(resting.getQuantity() - tradeQty);

            System.out.println("TRADE EXECUTED: "
                    + incoming.getSymbol()
                    + " Qty=" + tradeQty
                    + " Price=" + bestPrice);

            // 🔹 Cleanup
            if (resting.getQuantity() == 0) {
                ordersAtLevel.remove(0);

                if (ordersAtLevel.isEmpty()) {
                    oppositeSide.remove(bestPrice);
                }
            }
        }
    }
}