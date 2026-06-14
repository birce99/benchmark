import random
import time


def generate_matrix(rows, cols):
    return [[random.randint(0, 9) for _ in range(cols)] for _ in range(rows)]


def multiply_direct(A, B):
    n = len(A)
    m = len(A[0])
    q = len(B[0])

    C = [[0 for _ in range(q)] for _ in range(n)]

    for i in range(n):
        for j in range(q):
            for k in range(m):
                C[i][j] += A[i][k] * B[k][j]

    return C


def multiply(a, b):
    return a * b


def multiply_function_call(A, B):
    n = len(A)
    m = len(A[0])
    q = len(B[0])

    C = [[0 for _ in range(q)] for _ in range(n)]

    for i in range(n):
        for j in range(q):
            for k in range(m):
                C[i][j] += multiply(A[i][k], B[k][j])

    return C


def benchmark_direct(n, m, q):
    total = 0

    for _ in range(5):
        A = generate_matrix(n, m)
        B = generate_matrix(m, q)

        start = time.perf_counter()
        multiply_direct(A, B)
        end = time.perf_counter()

        total += (end - start) * 1000

    return total / 5


def benchmark_function_call(n, m, q):
    total = 0

    for _ in range(5):
        A = generate_matrix(n, m)
        B = generate_matrix(m, q)

        start = time.perf_counter()
        multiply_function_call(A, B)
        end = time.perf_counter()

        total += (end - start) * 1000

    return total / 5


def main():
    sizes = [
        (50, 80, 60),
        (120, 150, 100),
        (300, 400, 250)
    ]

    print("Python Benchmark Results")
    print("Implementation\t\tSize\t\tAvg Time (ms)")

    for n, m, q in sizes:
        direct_time = benchmark_direct(n, m, q)
        function_time = benchmark_function_call(n, m, q)

        print(f"Python Direct\t\t{n}x{m}x{q}\t{direct_time:.3f}")
        print(f"Python Function Call\t{n}x{m}x{q}\t{function_time:.3f}")


if __name__ == "__main__":
    main()