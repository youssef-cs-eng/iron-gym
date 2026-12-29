package gym.service;

import gym.ds.ArrayStack;
import gym.ds.CircularArrayQueue;
import gym.ds.DoublyLinkedListTail;
import gym.ds.LinkedQueue;
import gym.ds.LinkedStack;
import gym.ds.MyQueue;
import gym.ds.MyStack;
import gym.ds.SinglyLinkedList;
import gym.ds.SinglyLinkedListTail;

import java.util.Comparator;
import java.util.Random;

/**
 * Performance experiments on 100, 1,000 and 10,000 elements.
 * Each test is repeated and we keep the best time (less noise from the JVM).
 * Run from the console:  java -cp out gym.service.Benchmark
 */
public class Benchmark {

    public static final int[] SIZES = {100, 1000, 10000};

    /** Names of the tests, same order as the columns returned by run(). */
    public static final String[] TESTS = {
        "addLast  - Singly Linked List (no tail)",
        "addLast  - Singly Linked List (with tail)",
        "sortedInsert  - Doubly Linked List (with tail)",
        "Linear Search x100 (last element)",
        "push + pop  - Stack (Array)",
        "push + pop  - Stack (Linked List)",
        "enqueue + dequeue  - Queue (Circular Array)",
        "enqueue + dequeue  - Queue (Linked List)",
    };

    public static final String[] COMPLEXITY = {"O(n²)", "O(n)", "O(n²)", "O(n)", "O(n)", "O(n)", "O(n)", "O(n)"};

    private static final Comparator<Integer> ASC = new Comparator<Integer>() {
        public int compare(Integer a, Integer b) { return Integer.compare(a, b); }
    };

    /** Returns time in milliseconds for each test (same order as TESTS). */
    public static double[] run(int n) {
        double[] ms = new double[TESTS.length];
        for (int t = 0; t < TESTS.length; t++) {
            double best = Double.MAX_VALUE;
            for (int repeat = 0; repeat < 3; repeat++) {
                long start = System.nanoTime();
                runTest(t, n);
                best = Math.min(best, (System.nanoTime() - start) / 1_000_000.0);
            }
            ms[t] = best;
        }
        return ms;
    }

    private static void runTest(int test, int n) {
        switch (test) {
            case 0: {
                SinglyLinkedList<Integer> list = new SinglyLinkedList<>();
                for (int i = 0; i < n; i++) list.addLast(i);
                break;
            }
            case 1: {
                SinglyLinkedListTail<Integer> list = new SinglyLinkedListTail<>();
                for (int i = 0; i < n; i++) list.addLast(i);
                break;
            }
            case 2: {
                DoublyLinkedListTail<Integer> list = new DoublyLinkedListTail<>();
                Random r = new Random(42);
                for (int i = 0; i < n; i++) list.sortedInsert(r.nextInt(n * 10), ASC);
                break;
            }
            case 3: {
                SinglyLinkedListTail<Integer> list = new SinglyLinkedListTail<>();
                for (int i = 0; i < n; i++) list.addLast(i);
                final int target = n - 1;
                for (int k = 0; k < 100; k++) list.find(x -> x == target);   // 100 worst-case searches
                break;
            }
            case 4: stackTest(new ArrayStack<Integer>(n), n); break;
            case 5: stackTest(new LinkedStack<Integer>(), n); break;
            case 6: queueTest(new CircularArrayQueue<Integer>(n), n); break;
            case 7: queueTest(new LinkedQueue<Integer>(), n); break;
            default: break;
        }
    }

    private static void stackTest(MyStack<Integer> s, int n) {
        for (int i = 0; i < n; i++) s.push(i);
        while (!s.isEmpty()) s.pop();
    }

    private static void queueTest(MyQueue<Integer> q, int n) {
        for (int i = 0; i < n; i++) q.enqueue(i);
        while (!q.isEmpty()) q.dequeue();
    }

    public static void main(String[] args) {
        run(1000);   // warm-up the JVM
        System.out.printf("%-52s", "Test");
        for (int n : SIZES) System.out.printf("%12s", "n=" + n);
        System.out.println();
        double[][] all = new double[SIZES.length][];
        for (int i = 0; i < SIZES.length; i++) all[i] = run(SIZES[i]);
        for (int t = 0; t < TESTS.length; t++) {
            System.out.printf("%-52s", TESTS[t] + "  " + COMPLEXITY[t].replace("²", "^2"));
            for (int i = 0; i < SIZES.length; i++) System.out.printf("%10.3fms", all[i][t]);
            System.out.println();
        }
    }
}
