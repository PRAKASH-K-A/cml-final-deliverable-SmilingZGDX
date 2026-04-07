import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class AppLauncher {

    public static void main(String[] args) throws Exception {

        // Step 1: Create queue
        BlockingQueue<Order> dbQueue = new LinkedBlockingQueue<>();

        // Step 2: Start DB worker thread
        OrderPersister persister = new OrderPersister(dbQueue);
        new Thread(persister).start();

        // Step 3: Create OrderApplication
        OrderApplication app = new OrderApplication(dbQueue);

        //  IMPORTANT: Load securities BEFORE starting
        app.loadSecurities();

        // Step 4: Start processing
        app.start();
    }
}
