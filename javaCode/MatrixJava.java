import java.io.*;
import java.util.*;

public class MatrixJava {

    static class Matrix {
        int rows;
        int cols;
        int[][] data;

        Matrix(int rows, int cols) {
            this.rows = rows;
            this.cols = cols;
            this.data = new int[rows][cols];
        }
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java MatrixJava <input_file>");
            return;
        }

        try {
            Matrix[] matrices = readMatrices(args[0]);

            Matrix A = matrices[0];
            Matrix B = matrices[1];

            if (A.cols != B.rows) {
                throw new Exception("Error: Incompatible matrix dimensions.");
            }

            long start = System.nanoTime();
            Matrix result = multiplyArray(A, B);
            long end = System.nanoTime();

            double timeMs = (end - start) / 1_000_000.0;

            System.out.println("Execution Time: " + timeMs + " ms");

            if (result.rows <= 10 && result.cols <= 10) {
                System.out.println("Result Matrix:");
                printMatrix(result);
            }

            runBenchmarks();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    static Matrix[] readMatrices(String fileName) throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(fileName));

        Matrix A = readOneMatrix(reader);
        Matrix B = readOneMatrix(reader);

        reader.close();

        return new Matrix[]{A, B};
    }

    static Matrix readOneMatrix(BufferedReader reader) throws Exception {
        String line;

        do {
            line = reader.readLine();

            if (line == null) {
                throw new Exception("Error: Missing matrix data.");
            }

            line = line.trim();

        } while (line.isEmpty());

        String[] dimensions = line.split("\\s+");

        if (dimensions.length != 2) {
            throw new Exception("Error: Invalid matrix dimension line.");
        }

        int rows;
        int cols;

        try {
            rows = Integer.parseInt(dimensions[0]);
            cols = Integer.parseInt(dimensions[1]);
        } catch (NumberFormatException e) {
            throw new Exception("Error: Non-numeric matrix dimension.");
        }

        Matrix matrix = new Matrix(rows, cols);

        for (int i = 0; i < rows; i++) {
            line = reader.readLine();

            if (line == null) {
                throw new Exception("Error: Missing row in matrix.");
            }

            line = line.trim();
            String[] values = line.split("\\s+");

            if (values.length < cols) {
                throw new Exception("Error: Missing elements in row " + (i + 1) + ".");
            }

            if (values.length > cols) {
                throw new Exception("Error: Extra elements in row " + (i + 1) + ".");
            }

            for (int j = 0; j < cols; j++) {
                try {
                    matrix.data[i][j] = Integer.parseInt(values[j]);
                } catch (NumberFormatException e) {
                    throw new Exception("Error: Non-numeric value in row " + (i + 1) + ".");
                }
            }
        }

        return matrix;
    }

    static Matrix multiplyArray(Matrix A, Matrix B) {
        Matrix result = new Matrix(A.rows, B.cols);

        for (int i = 0; i < A.rows; i++) {
            for (int j = 0; j < B.cols; j++) {
                int sum = 0;

                for (int k = 0; k < A.cols; k++) {
                    sum += A.data[i][k] * B.data[k][j];
                }

                result.data[i][j] = sum;
            }
        }

        return result;
    }

    static int multiply(int a, int b) {
        return a * b;
    }

    static Matrix multiplyArrayWithFunction(Matrix A, Matrix B) {
        Matrix result = new Matrix(A.rows, B.cols);

        for (int i = 0; i < A.rows; i++) {
            for (int j = 0; j < B.cols; j++) {
                int sum = 0;

                for (int k = 0; k < A.cols; k++) {
                    sum += multiply(A.data[i][k], B.data[k][j]);
                }

                result.data[i][j] = sum;
            }
        }

        return result;
    }

    static ArrayList<ArrayList<Integer>> convertToArrayList(Matrix matrix) {
        ArrayList<ArrayList<Integer>> list = new ArrayList<>();

        for (int i = 0; i < matrix.rows; i++) {
            ArrayList<Integer> row = new ArrayList<>();

            for (int j = 0; j < matrix.cols; j++) {
                row.add(matrix.data[i][j]);
            }

            list.add(row);
        }

        return list;
    }

    static ArrayList<ArrayList<Integer>> multiplyArrayList(
            ArrayList<ArrayList<Integer>> A,
            ArrayList<ArrayList<Integer>> B) {

        int rows = A.size();
        int common = A.get(0).size();
        int cols = B.get(0).size();

        ArrayList<ArrayList<Integer>> result = new ArrayList<>();

        for (int i = 0; i < rows; i++) {
            ArrayList<Integer> row = new ArrayList<>();

            for (int j = 0; j < cols; j++) {
                int sum = 0;

                for (int k = 0; k < common; k++) {
                    sum += A.get(i).get(k) * B.get(k).get(j);
                }

                row.add(sum);
            }

            result.add(row);
        }

        return result;
    }

    static Matrix generateMatrix(int rows, int cols) {
        Matrix matrix = new Matrix(rows, cols);
        Random random = new Random(1);

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix.data[i][j] = random.nextInt(10);
            }
        }

        return matrix;
    }

    static void runBenchmarks() {
        int[][] sizes = {
                {50, 80, 60},
                {120, 150, 100},
                {300, 400, 250}
        };

        System.out.println();
        System.out.println("Benchmark Results:");
        System.out.println("Implementation\t\tSize\t\t\tAvg Time (ms)");

        for (int i = 0; i < sizes.length; i++) {
            int n = sizes[i][0];
            int m = sizes[i][1];
            int q = sizes[i][2];

            Matrix A = generateMatrix(n, m);
            Matrix B = generateMatrix(m, q);

            double arrayTime = averageArrayTime(A, B);
            double functionTime = averageFunctionTime(A, B);

            ArrayList<ArrayList<Integer>> listA = convertToArrayList(A);
            ArrayList<ArrayList<Integer>> listB = convertToArrayList(B);

            double arrayListTime = averageArrayListTime(listA, listB);

            String sizeText = n + "x" + m + " * " + m + "x" + q;

            System.out.println("Java int[][]\t\t" + sizeText + "\t\t" + arrayTime);
            System.out.println("Java Function\t\t" + sizeText + "\t\t" + functionTime);
            System.out.println("Java ArrayList\t\t" + sizeText + "\t\t" + arrayListTime);
        }
    }

    static double averageArrayTime(Matrix A, Matrix B) {
        double total = 0;

        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            multiplyArray(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    static double averageFunctionTime(Matrix A, Matrix B) {
        double total = 0;

        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            multiplyArrayWithFunction(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    static double averageArrayListTime(
            ArrayList<ArrayList<Integer>> A,
            ArrayList<ArrayList<Integer>> B) {

        double total = 0;

        for (int i = 0; i < 5; i++) {
            long start = System.nanoTime();
            multiplyArrayList(A, B);
            long end = System.nanoTime();

            total += (end - start) / 1_000_000.0;
        }

        return total / 5;
    }

    static void printMatrix(Matrix matrix) {
        for (int i = 0; i < matrix.rows; i++) {
            for (int j = 0; j < matrix.cols; j++) {
                System.out.print(matrix.data[i][j] + " ");
            }
            System.out.println();
        }
    }
}