#include <iostream>
#include <fstream>
#include <sstream>
#include <stdexcept>

using namespace std;

struct Matrix {
    int rows, cols;
    int** data;
};

Matrix createMatrix(int rows, int cols){
    Matrix matrix;
    matrix.rows = rows;
    matrix.cols = cols;

    matrix.data = new int*[rows];

    for(int i = 0; i < rows; i++){
        matrix.data[i] = new int[cols];
    }
    return matrix;
}

void deleteMatrix(Matrix matrix){
    for (int i = 0; i < matrix.rows; i++){
        delete[] matrix.data[i];
    }
    delete[] matrix.data;
}

Matrix readMatrix(ifstream& file){
    string line;

    while(getline(file, line)){
        if(!line.empty()){
            break;
        }
    }

    if(line.empty()){
        throw runtime_error("Error: Matrix size line is missing.");
    }

    stringstream dimStream(line);
    int rows, cols;

    if(!(dimStream >> rows >> cols)){
        throw runtime_error("Error: Invalid matrix size.");
    }

    Matrix matrix = createMatrix(rows, cols);

    for(int i = 0; i < rows; i++){
        if(!getline(file, line)){
            deleteMatrix(matrix);
            throw runtime_error("Error: Missing matrix row.");
        }

        stringstream rowStream(line);
        string(value);
        int count = 0;

        while (rowStream >> value){
            if(count >= cols){
                deleteMatrix(matrix);
                throw runtime_error("Error: Extra elements in row.");
            }

            try{
                size_t pos;
                int num = stoi(value, &pos);

                if(pos != value.length()){
                    deleteMatrix (matrix);
                    throw runtime_error("Error: Non numeric value found.");
                }

                matrix.data[i][count] = num;
                count++;

            } catch(...){
                deleteMatrix(matrix);
                throw runtime_error("Error: Non-numeric value found.");
            }
        }

        if (count < cols){
            deleteMatrix(matrix);
            throw runtime_error("Error: Missing elements in row.");
        }
    }
    return matrix;
}

Matrix multiplyMatrices(Matrix A, Matrix B){
    if (A.cols != B.rows){
        throw runtime_error("Error: Incompatible matrix dimensions for multiplication.");
    }

    Matrix C = createMatrix(A.rows, B.cols);

    for (int i = 0; i < A.rows; i++){
        for (int j = 0; j < B.cols; j++){
            C.data[i][j] = 0;

            for (int k = 0; k < A.cols; k++){
                C.data[i][j] += A.data[i][k]* B.data[k][j];
            }
        }      
    }

    return C;
}

void printMatrix(Matrix matrix){
    for (int i = 0; i < matrix.rows; i++){
        for (int j = 0; j < matrix.cols; j++){
            cout << matrix.data[i][j] << " ";
        }
        cout << endl;
    }
}

int main(int argc, char* argv[]){
    if (argc < 2){
        cout << "Usage: ./matrix_dynamic <input_file> " << endl;
        return 1;
    }

    Matrix A, B, C;

    A.data = nullptr;
    B.data = nullptr;
    C.data = nullptr;

    try{
        ifstream file(argv[1]);

        if(!file.is_open()){
            throw runtime_error("Error: Could not open input file");
        }

        A = readMatrix(file);
        B = readMatrix(file);

        C = multiplyMatrices(A, B);

        cout << "Result Matrix:" << endl;
        printMatrix(C);

        deleteMatrix(A);
        deleteMatrix(B);
        deleteMatrix(C);

        file.close();

    }catch (const exception& e){
        cout << e.what() << endl;

        if (A.data != nullptr) deleteMatrix(A);
        if (B.data != nullptr) deleteMatrix(B);
        if (C.data != nullptr) deleteMatrix(C);

        return 1;
    }

    return 0;
}