package task3;

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.atomic.AtomicInteger;

public class MatrixProcessor {
    // Стартовая матрица 9x3 из задания
    private static final int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9},
            {10, 11, 12},
            {13, 14, 15},
            {16, 17, 18},
            {19, 20, 21},
            {22, 23, 24},
            {25, 26, 27}
    };

    private static final Object PRINT_LOCK = new Object();

    public static void main(String[] args) {
        final int parts = 3; // три куска по 3 строки
        final AtomicInteger stage = new AtomicInteger(0);

        CyclicBarrier barrier = new CyclicBarrier(parts, () -> {
            int s = stage.incrementAndGet();
            System.out.println("=== Этап " + s + " завершён ===");
            printMatrix();
        });

        // Три рабочих потока: [0..2], [3..5], [6..8]
        for (int p = 0; p < parts; p++) {
            final int startRow = p * 3;
            final int endRow = startRow + 3; // exclusive

            new Thread(() -> {
                try {
                    // Этап 1: умножение на 2
                    for (int i = startRow; i < endRow; i++) {
                        for (int j = 0; j < matrix[i].length; j++) {
                            matrix[i][j] *= 2;
                        }
                    }
                    barrier.await();

                    // Этап 2: прибавление 10
                    for (int i = startRow; i < endRow; i++) {
                        for (int j = 0; j < matrix[i].length; j++) {
                            matrix[i][j] += 10;
                        }
                    }
                    barrier.await();

                    // Этап 3: деление на 3 (целочисленное для простоты демонстрации)
                    for (int i = startRow; i < endRow; i++) {
                        for (int j = 0; j < matrix[i].length; j++) {
                            matrix[i][j] /= 3;
                        }
                    }
                    barrier.await();

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (BrokenBarrierException e) {
                    System.out.println("Барьер сломан: " + e.getMessage());
                }
            }, "Worker-" + (p + 1)).start();
        }
    }

    private static void printMatrix() {
        synchronized (PRINT_LOCK) {
            for (int[] row : matrix) {
                System.out.print("[");
                for (int j = 0; j < row.length; j++) {
                    System.out.print(row[j] + (j + 1 < row.length ? ", " : ""));
                }
                System.out.println("]");
            }
            System.out.println();
        }
    }
}
