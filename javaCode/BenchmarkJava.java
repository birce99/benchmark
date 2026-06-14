import java.util.ArrayList;
import java.util.Random;

public class BenchmarkJava {

    static Random rand = new Random();

    public static void main(String[] args) {
        int[][] sizes = {
            {50, 80, 60},
            {120, 150, 100},
            {300, 400, 250}
        };

        System.out.println("Java Benchmark Results");
        System.out.println("Implementation\t\tSize\t\tAvg Time (ms)");

        for (int[] s : sizes) {
            int n = s[0], m = s[1], q = s[2];

            benchmarkArray(n, m, q);
            benchmarkArrayList(n, m, q);
            benchmarkDirect(n, m, q);
            benchmarkFunctionCall(n, m, q);
        }
    }

    static int[][] generateArray(int rows, int cols) {
        int[][] matrix = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix[i][j] = rand.nextInt(10);
            }
        }
        return matrix;
    }

    static ArrayList<ArrayList<Integer>> generateArrayList(int rows, int cols) {
        ArrayList<ArrayList<Integer>> matrix = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            ArrayList<Integer> row = new ArrayList<>();
            for (int j = 0; j < cols; j++) {
                row.add(rand.nextInt(10));
            }
            matrix.add(row);
        }
        return matrix;
    }

    static int[][] multiplyArray(int[][] A, int[][] B) {
        int n = A.length;
        int m = A[0].length;
        int q = B[0].length;
        int[][] C = new int[n][q];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < q; j++) {
                for (int k = 0; k < m; k++) {
                    C[i][j] += A[i][k] * B[k][j];
                }
            }
        }
        return C;
    }

    static ArrayList<ArrayList<Integer>> multiplyArrayList(
            ArrayList<ArrayList<Integer>> A,
            ArrayList<ArrayList<Integer>> B) {

        int n = A.size();
        int m = A.get(0).size();
        int q = B.get(0).size();

        ArrayList<ArrayList<Integer>> C = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            ArrayList<Integer> row = new ArrayList<>();
            for (int j = 0; j < q; j++) {
                int sum = 0;
                for (int k = 0; k < m; k++) {
                    sum += A.get(i).get(k) * B.get(k).get(j);
                }
                row.add(sum);
            }
            C.add(row);
        }
        return C;
    }

    static int multiply(int a, int b) {
        return a * b;
    }

    static int[][] multiplyWithFunctionCall(int[][] A, int[][] B) {
        int n = A.length;
        int m = A[0].length;
        int q = B[0].length;
        int[][] C = new int[n][q];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < q; j++) {
                for (int k = 0; k < m; k++) {
                    C[i][j] += multiply(A[i][k], B[k][j]);
                }
            }
        }
        return C;
    }

    static void benchmarkArray(int n, int m, int q) {
        double total = 0;

        for (int run = 0; run < 5; run++) {
            int[][] A = generateArray(n, m);
            int[][] B = generateArray(m, q);

            long start = System.nanoTime();
            multiplyArray(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        System.out.printf("Java int[][]\t\t%dx%dx%d\t%.3f%n", n, m, q, total / 5);
    }

    static void benchmarkArrayList(int n, int m, int q) {
        double total = 0;

        for (int run = 0; run < 5; run++) {
            ArrayList<ArrayList<Integer>> A = generateArrayList(n, m);
            ArrayList<ArrayList<Integer>> B = generateArrayList(m, q);

            long start = System.nanoTime();
            multiplyArrayList(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        System.out.printf("Java ArrayList\t\t%dx%dx%d\t%.3f%n", n, m, q, total / 5);
    }

    static void benchmarkDirect(int n, int m, int q) {
        double total = 0;

        for (int run = 0; run < 5; run++) {
            int[][] A = generateArray(n, m);
            int[][] B = generateArray(m, q);

            long start = System.nanoTime();
            multiplyArray(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        System.out.printf("Java Direct\t\t%dx%dx%d\t%.3f%n", n, m, q, total / 5);
    }

    static void benchmarkFunctionCall(int n, int m, int q) {
        double total = 0;

        for (int run = 0; run < 5; run++) {
            int[][] A = generateArray(n, m);
            int[][] B = generateArray(m, q);

            long start = System.nanoTime();
            multiplyWithFunctionCall(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        System.out.printf("Java Function Call\t%dx%dx%d\t%.3f%n", n, m, q, total / 5);
    }
}