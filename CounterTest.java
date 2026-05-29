class Counter {
    private int c = 0;
    public void increment() { c++; }
    public void decrement() { c--; }
    public int value() { return c; }
}

class SynchronizedCounter {
    private int c = 0;
    public synchronized void increment() { c++; }
    public synchronized void decrement() { c--; }
    public synchronized int value() { return c; }
}

public class CounterTest {

    static final int NUM_THREADS = 10;
    static final int OPERATIONS_PER_THREAD = 1_000_000;

    static int testUnsynchronized() throws InterruptedException {
        Counter counter = new Counter();
        Thread[] threads = new Thread[NUM_THREADS];
        for (int i = 0; i < NUM_THREADS; i++) {
            final int id = i;
            threads[i] = new Thread(() -> {
                for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                    if ((j & 1) == 0) counter.increment();
                    else counter.decrement();
                    counter.increment(); 
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        return counter.value();
    }

    static int testSynchronized() throws InterruptedException {
        SynchronizedCounter counter = new SynchronizedCounter();
        Thread[] threads = new Thread[NUM_THREADS];
        for (int i = 0; i < NUM_THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                    if ((j & 1) == 0) counter.increment();
                    else counter.decrement();
                    counter.increment();
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        return counter.value();
    }

    public static void main(String[] args) throws InterruptedException {
        int expected = NUM_THREADS * OPERATIONS_PER_THREAD;
        System.out.println("=== Teste de Concorrência: Counter ===");
        System.out.println("Threads: " + NUM_THREADS + " | Operações por thread: " + OPERATIONS_PER_THREAD);
        System.out.println("Valor esperado: " + expected);
        System.out.println();

        System.out.println("--- Sem Sincronização (5 execuções) ---");
        for (int i = 1; i <= 5; i++) {
            int result = testUnsynchronized();
            long diff = (long)expected - result;
            System.out.printf("Execução %d: valor = %,12d | esperado = %,12d | diferença = %,d %s%n",
                i, result, expected, diff, result != expected ? "  <<< RACE CONDITION >>>" : "(OK por acaso)");
        }

        System.out.println();
        System.out.println("--- Com Sincronização (5 execuções) ---");
        for (int i = 1; i <= 5; i++) {
            int result = testSynchronized();
            long diff = (long)expected - result;
            System.out.printf("Execução %d: valor = %,12d | esperado = %,12d | diferença = %,d %s%n",
                i, result, expected, diff, result == expected ? "  ✓ CORRETO" : "  *** ERRO ***");
        }
    }
}
