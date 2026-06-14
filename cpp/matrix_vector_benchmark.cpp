#include <chrono>
#include <fstream>
#include <sstream>
#include <vector>
#include <stdexcept>
#include <iostream>
using namespace std;

vector<vector<int> > readMatrix (ifstream& file){
    string line;

    // Skip the empty lines

    while(getline(file, line)){

        if(!line.empty()) break;
        
    }
    if(line.empty()){
        throw runtime_error("Error: Missing elements in row.");
    }

    stringstream dimStream(line);
    int rows, cols;

    if(!(dimStream >> rows >> cols)){
        throw runtime_error("Error: Extra elemnts in row.");

    }

    vector<vector<int> > matrix(rows , vector<int>(cols));
    
    for (int i = 0; i < rows; i++){
        if(!getline(file, line)){
            throw runtime_error("Error: Missing elements in row.");

        }
        stringstream rowStream(line);
        vector<int> row;
        string value;

        while(rowStream >> value){
            try{
                size_t pos;
                int num = stoi(value, &pos);

                if (pos != value.length()){
                    throw runtime_error("Error: Non-numeric value found.");
                }

                row.push_back(num);
            } catch(...){
                throw runtime_error("Error: Non-numeric value found.");
            }
        }

        if((int)row.size() < cols){
            throw runtime_error("Error: Missing elements in a row.");
        }
        if ((int)row.size() > cols){
            throw runtime_error("Error: Extra elements in a row.");

        }
        matrix[i] = row;

    }
    return matrix;
}

vector<vector<int> > multiplyMatrices(
    const vector<vector<int> >& A,
    const vector<vector<int> >& B
){
    int n = A.size();
    int m = A[0].size();
    int p = B.size();
    int q = B[0].size();

    if (m != p){
        throw runtime_error("Error: Incompatible matrix dimensions for multiplications.");

    }

    vector<vector<int> > result(n, vector<int>(q, 0));

    for(int i = 0; i < n; i++){
        for(int j = 0; j < q; j++){
            for(int k = 0; k < m; k++){
                result[i][j] += A[i][k] * B[k][j];
            }
        }
    }
    return result;
}

void printMatrix(const vector<vector<int> >& matrix) {
    for (const auto& row : matrix){
        for (int value : row){
            cout << value << " ";
        }
        cout << endl;
    }
}

int main(int argc, char* argv[]){
    if (argc < 2){
        cout << "Usage: ./matrix_vector <input_files>" << endl;
        return 1;
    }

    try{
        ifstream file(argv[1]);

        if (!file.is_open()){
            throw runtime_error("Error: Could not open input file.");
        }

        vector<vector<int> > A = readMatrix(file);
        vector<vector<int> > B = readMatrix(file);

        auto start = chrono::high_resolution_clock::now();

        vector<vector<int>> result = multiplyMatrices(A, B);

        auto end = chrono::high_resolution_clock::now();

        auto duration =
        chrono::duration_cast<chrono::milliseconds>(end - start);

        cout << "Execution Time: "
             << duration.count()
             << " ms" << endl;

        cout << "Result Matrix:" << endl;
        printMatrix(result);

        file.close();

    }catch (const exception& e){
        cout << e.what() << endl;
        return 1;
    }
    return 0;
}