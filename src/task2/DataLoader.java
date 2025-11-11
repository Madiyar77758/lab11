package task2;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class DataLoader {
    private static final String[] SOURCES = {"База данных", "Конфигурация", "Кэш", "API"};

    public static void main(String[] args) {
        CountDownLatch latch = new CountDownLatch(SOURCES.length);
        Random rnd = new Random();

        for (String src : SOURCES) {
            new Thread(() -> {
                try {
                    System.out.println(src + ": Начинается загрузка...");
                    TimeUnit.SECONDS.sleep(1 + rnd.nextInt(4)); // 1..4 сек
                    System.out.println(src + ": Загрузка завершена");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println(src + ": Прервано");
                } finally {
                    latch.countDown();
                }
            }, "Loader-" + src).start();
        }

        System.out.println("Главный поток: Ожидание завершения всех загрузок...");
        try {
            latch.await();
            System.out.println("Главный поток: Все данные загружены! Приложение запущено.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Главный поток: Прервано ожидание");
        }
    }
}
