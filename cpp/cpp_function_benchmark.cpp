#include <iostream>
#include <vector>
#include <chrono>
using namespace std;

int multiply(int a, int b) {
    return a * b;
}

int main() {
    vector<int> sizes = {50, 120, 300};

    cout << "C++ Benchmark 2 Results\n";
    cout << "Method\t\tSize\t\tAvg Time (ms)\n";

    for (int n : sizes) {
        int m = (n == 50) ? 80 : (n == 120 ? 150 : 400);
        int q = (n == 50) ? 60 : (n == 120 ? 100 : 250);

        vector<vector<int>> A(n, vector<int>(m, 1));
        vector<vector<int>> B(m, vector<int>(q, 1));
        vector<vector<int>> C(n, vector<int>(q, 0));

        double directTotal = 0;
        double functionTotal = 0;

        for (int run = 0; run < 5; run++) {
            auto start = chrono::high_resolution_clock::now();

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < q; j++) {
                    for (int k = 0; k < m; k++) {
                        C[i][j] += A[i][k] * B[k][j];
                    }
                }
            }

            auto end = chrono::high_resolution_clock::now();
            directTotal += chrono::duration<double, milli>(end - start).count();
        }

        for (int run = 0; run < 5; run++) {
            auto start = chrono::high_resolution_clock::now();

            for (int i = 0; i < n; i++) {
                for (int j = 0; j < q; j++) {
                    for (int k = 0; k < m; k++) {
                        C[i][j] += multiply(A[i][k], B[k][j]);
                    }
                }
            }

            auto end = chrono::high_resolution_clock::now();
            functionTotal += chrono::duration<double, milli>(end - start).count();
        }

        cout << "Direct\t\t" << n << "x" << m << "x" << q << "\t" << directTotal / 5 << endl;
        cout << "Function Call\t" << n << "x" << m << "x" << q << "\t" << functionTotal / 5 << endl;
    }

    return 0;
}
