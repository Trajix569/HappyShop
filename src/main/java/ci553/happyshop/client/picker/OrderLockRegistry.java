package ci553.happyshop.client.picker;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;




public final class OrderLockRegistry {
    private static final Set<Integer> LOCKED_ORDER_IDS = ConcurrentHashMap.newKeySet();

    private OrderLockRegistry() {
    }

    




    public static boolean tryLock(int orderId) {
        return LOCKED_ORDER_IDS.add(orderId);
    }

    public static void unlock(int orderId) {
        LOCKED_ORDER_IDS.remove(orderId);
    }

    public static boolean isLocked(int orderId) {
        return LOCKED_ORDER_IDS.contains(orderId);
    }
}
