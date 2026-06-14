import time
import sys

def multiply_number(x, y):
    return x * y

def multiply_direct(A, B):
    result =[]

    for i in range(len(A)):
        row = []

        for j in range(len(B[0])):
            total = 0

            for k in range(len(B)):
                total += A[i][k] * B[k][j]
            
            row.append(total)

        result.append(row)

    return result

def multiply_function_call(A, B):
    result =[]

    for i in range(len(A)):
        row = []

        for j in range(len(B[0])):
            total = 0

            for k in range(len(B)):
                total += multiply_number(A[i][k], B[k][j])

            row.append(total)

        result.append(row)

    return result

def read_matrix(lines, index):
    rows, cols = map(int, lines[index].split())
    index += 1

    matrix = []

    for _ in range(rows):
        values = lines[index].split()

        if len(values) < cols:
            raise ValueError("Missing element in a row")

        if len(values) > cols:
            raise ValueError("Extra element in a row")

        row = []

        for value in values:
            if not value.isdigit():
                raise ValueError("Non-numeric value found")
            row.append(int(value))

        matrix.append(row)
        index += 1

    return matrix, rows, cols, index


filename = sys.argv[1]

try:
    with open(filename, "r") as file:
        lines = [line.strip() for line in file.readlines() if line.strip() != ""]

    A, a_rows, a_cols, index = read_matrix(lines, 0)
    B, b_rows, b_cols, index = read_matrix(lines, index)

    if a_cols != b_rows:
        raise ValueError("Incompatible matrix dimensions")


    repeat = 5

    direct_total = 0
    function_total = 0


    for _ in range(repeat):
        start = time.perf_counter()
        direct_result = multiply_direct(A, B)
        end = time.perf_counter()
        direct_total += (end - start)

        start = time.perf_counter()
        function_result = multiply_function_call(A, B)
        end = time.perf_counter()
        function_total += (end - start)

        if direct_result != function_result:
            raise ValueError("Results do not match")
    
    direct_average = (direct_total / repeat) * 1000
    function_average = (function_total / repeat) * 1000

    print("Matrix multiplication completed.")
    print("Result matrix size:", len(direct_result), "x", len(direct_result[0]))
    print("Direct computation average:", round(direct_average, 3), "ms")
    print("Function call average:", round(function_average, 3), "ms")

except ValueError as error:
    print("Error:", error)

except FileNotFoundError:
    print("Error: File not found.")
