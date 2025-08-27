if [ "$#" -lt 1 ]; then
    echo "Usage: $0 <input.pas> [--optimize]"
    exit 1
fi

# Convert input file to absolute path
INPUT_FILE="$1"
if [[ ! "$INPUT_FILE" = /* ]]; then
    # If it's a relative path, make it absolute based on the current directory
    INPUT_FILE="$(pwd)/$INPUT_FILE"
fi

OPTIMIZE_FLAG=""
if [ "$#" -gt 1 ] && [ "$2" = "--optimize" ]; then
    OPTIMIZE_FLAG="--optimize"
fi

# Extract base name without extension and setup file paths
BASE_NAME=$(basename "$INPUT_FILE" .pas)
INPUT_DIR=$(dirname "$INPUT_FILE")
LLVM_FILE="$INPUT_DIR/$BASE_NAME.ll"
WASM_FILE="$INPUT_DIR/$BASE_NAME.wasm"

echo "===== Step 1: Generating LLVM IR ====="
# Navigate to the project root (adjust as necessary)
cd "$(dirname "$0")/../.."

# Set the ANTLR jar path and build the classpath
ANTLR_JAR="/usr/local/lib/antlr-4.13.2-complete.jar"
CLASSPATH="./src:$ANTLR_JAR"

echo "Using classpath: $CLASSPATH"
echo "Processing input file: $INPUT_FILE"
# Run your Main class to generate LLVM IR in LLVM mode.
java -cp "$CLASSPATH" Main "$INPUT_FILE" --mode=llvm $OPTIMIZE_FLAG

# Verify that the LLVM IR file was generated
if [ ! -f "$LLVM_FILE" ]; then
    echo "Error: LLVM IR file was not generated at $LLVM_FILE"
    exit 1
fi

echo "===== Step 2: Compiling LLVM IR to WebAssembly Module using Clang ====="
# Use Homebrew LLVM's clang located at /opt/homebrew/opt/llvm/bin/clang
CLANG_PATH="/opt/homebrew/opt/llvm/bin/clang"
# Prepend Homebrew LLVM's bin and the directory where wasm-ld is found.
export PATH="/opt/homebrew/opt/llvm/bin:/opt/homebrew/bin:$PATH"

# Invoke clang with the WebAssembly target.
# Flags explanation:
#  --target=wasm32       : Set target to wasm32.
#  -nostdlib             : Do not link the standard library.
#  -fuse-ld=lld          : Use LLVM's lld linker.
#  -B/opt/homebrew/bin    : Search /opt/homebrew/bin for linker executables (e.g. wasm-ld).
#  -Wl,--no-entry       : Do not require a traditional entry point (main).
#  -Wl,--export-all     : Export all symbols.
#  -Wl,--allow-undefined: Allow undefined symbols (they become imports).
$CLANG_PATH --target=wasm32 -nostdlib -fuse-ld=lld -B/opt/homebrew/bin -Wl,--no-entry -Wl,--export-all -Wl,--allow-undefined -o "$WASM_FILE" "$LLVM_FILE"

# Verify that the WebAssembly module was generated
if [ ! -f "$WASM_FILE" ]; then
    echo "Error: WebAssembly module was not generated at $WASM_FILE"
    exit 1
fi

echo "===== Successfully compiled $INPUT_FILE to WebAssembly ====="
echo "LLVM IR: $LLVM_FILE"
echo "WebAssembly module: $WASM_FILE"
echo ""
echo "To run in browser: Open wasm-runner.html and load $WASM_FILE"

# Copy wasm-runner.html to the same directory as the WASM file (if it exists)
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
if [ -f "$SCRIPT_DIR/wasm-runner.html" ]; then
    cp "$SCRIPT_DIR/wasm-runner.html" "$INPUT_DIR/"
    echo "wasm-runner.html copied to $INPUT_DIR/"
fi
