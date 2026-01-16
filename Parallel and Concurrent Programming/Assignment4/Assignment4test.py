import numpy as np
import pandas as pd
import pycuda.autoinit
import pycuda.driver as cuda
from pycuda.compiler import SourceModule

# Read data
df = pd.read_csv("/Assignment4/data.csv")

# Separate input features and target output
input_features = df.iloc[:, :-1].values.astype(np.float32)  # All columns except the last one
target_output = df.iloc[:, -1].values.astype(np.float32)    # Last column

# Read expressions from file
funs = [line.strip() for line in open("/Assignment4/functions.txt").readlines()]

# Transfer input features and target output to GPU
data_gpu = cuda.mem_alloc(input_features.nbytes)
cuda.memcpy_htod(data_gpu, input_features)

output_gpu = cuda.mem_alloc(target_output.nbytes)
cuda.memcpy_htod(output_gpu, target_output)

# Define CUDA Kernel template
cuda_kernel_template = """
#include <math.h>

__global__ void evaluateExpressions(float *data, float *output, int data_size) {
    int tid = blockIdx.x * blockDim.x + threadIdx.x;

    if (tid < data_size) {
        float _x_ = data[tid];
        output[tid] = _expression_;
    }
}
"""

# Compile and run CUDA Kernels for each expression
best_score = float('inf')
best_expression = ""

for expression in funs:
    # Prepare CUDA Kernel code by replacing placeholder with expressionoutput[tid] = sqrtf(sqrtf(_j_));

    expression = expression.replace("sinf", "sin").replace("cosf", "cos").replace("tanf", "tan").replace("sqrtf", "sqrt").replace("expf", "exp")

    cuda_kernel_code = cuda_kernel_template.replace("_expression_", expression)

    for col in df.columns[:-1]:
        cuda_kernel_code = cuda_kernel_code.replace(f"_{col}_", f"data[tid * {len(df.columns[:-1])} + {list(df.columns).index(col)}]")


    print("Código do Kernel CUDA gerado:\n", cuda_kernel_code)

    # Compile CUDA Kernel
    mod = SourceModule(cuda_kernel_code)
    kernel = mod.get_function("evaluateExpressions")

    # Evaluate expression on GPU
    data_size = len(input_features)
    block_size = 256
    grid_size = (data_size + block_size - 1) // block_size

    output = np.empty_like(target_output)
    kernel(data_gpu, output_gpu, np.int32(data_size), block=(block_size, 1, 1), grid=(grid_size, 1))

    # Copy results back from GPU
    cuda.memcpy_dtoh(output, output_gpu)

    # Calculate MSE
    mse = np.square(np.subtract(output, target_output)).mean()

    # Check if this expression yields the best score
    if mse < best_score:
        best_score = mse
        best_expression = expression

print("Best score (MSE):", best_score)
print("Best expression:", best_expression)