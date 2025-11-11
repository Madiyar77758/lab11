package task1;

import java.util.Random;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class PrinterManager {
    private static final int PRINTERS = 3;
    private static final int EMPLOYEES = 7;

    public static void main(String[] args) {
        Semaphore semaphore = new Semaphore(PRINTERS, true); // fair = true для честной очереди
        Random rnd = new Random();

        for (int i = 1; i <= EMPLOYEES; i++) {
            final int id = i;
            Thread t = new Thread(() -> {
                String name = "Сотрудник-" + id;
                System.out.println(name + ": Ожидает доступа к принтеру...");
                try {
                    semaphore.acquire();
                    System.out.println(name + ": Начинает печать");
                    TimeUnit.SECONDS.sleep(1 + rnd.nextInt(3)); // 1..3 сек
                    System.out.println(name + ": Завершил печать");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(name + ": Прервано");
                } finally {
                    // Гарантированно освобождаем разрешение семафора
                    if (semaphore.availablePermits() < PRINTERS) {
                        semaphore.release();
                    }
                }
            }, "Employee-" + i);
            t.start();
        }
    }
}
