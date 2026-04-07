import java.util.concurrent.BlockingQueue;

public class OrderPersister implements Runnable {

    private BlockingQueue<Order> queue;

    public OrderPersister(BlockingQueue<Order> queue) {
        this.queue = queue;
    }

    public void run() {

        while (true) {
            try {
                Order order = queue.take();
                DatabaseManager.insertOrder(order);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}