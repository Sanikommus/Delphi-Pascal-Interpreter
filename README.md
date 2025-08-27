# Delphi → WebAssembly Compiler

This project implements a compiler for a subset of the Delphi/Pascal language that generates LLVM Intermediate Representation (IR) and compiles it to WebAssembly (WASM) for execution in web browsers.

---

---
## Video - https://youtu.be/IgcCYZwIzyk

## 🚀 Features

- **Basic Types & Expressions**  
  Integer, Boolean, String, arithmetic (`+`, `-`, `*`, `/`), comparisons (`=`, `<>`, `<`, `<=`, `>`, `>=`).

- **Control Flow**  
  - `if` / `then` / `else`  
  - `while … do` and `for … to/downto … do` loops  
  - `break` and `continue`  

- **Procedures & Functions**  
  - User‐defined global procedures & functions  
  - Formal parameter passing  
  - Static (lexical) scoping  
  - **AST‐based evaluation** & **constant propagation**

- **Classes & Objects**  
  - Constructors & destructors  
  - Private/public fields & methods (encapsulation)  
  - Inheritance (single) — derived classes inherit fields & methods  
  - Interface support (abstract method tables)  

- **I/O**  
  - `ReadLn` for reading integers  
  - `WriteLn` for writing strings/integers  

---

## 📋 Prerequisites

- **Java** JDK 11+ (for ANTLR4 & the compiler)  
- **ANTLR4** runtime  
- **LLVM toolchain**  
  - `llc` —— compile LLVM IR to object code  
  - `clang` —— assemble/link object to `*.wasm`  
  - `wasm-ld` —— alternative WebAssembly linker  
- A modern web browser with WebAssembly support  

---

## 📁 Project Structure

```
- `src/delphi/` - Contains the grammar and compiler source files
- `DelphiLLVMCompiler.java` - Main compiler class that generates LLVM IR
- `Main.java` - Entry point that handles command-line options
- `wasm-runner.html` - Browser interface for running compiled WASM modules
- `build_wasm.sh` - Helper script to automate the compilation pipeline

```

---

## 🛠️ Building & Running

### 1. Compile a Delphi program to LLVM IR & WASM
```bash
./build_wasm.sh path/to/Program.pas
```

### 2. (Manual) Using LLVM & Clang
## Generate LLVM IR
```bash
# From your project root, using ANTLR + your Java compiler:
java -cp "src:/usr/local/lib/antlr-4.13.2-complete.jar" \
  Main path/to/Program.pas --mode=llvm [--optimize]
```
This emits Program.ll next to your .pas file.

## Compile LLVM IR → WebAssembly
```bash
# Ensure Homebrew LLVM is first on your PATH:
export PATH="/opt/homebrew/opt/llvm/bin:/opt/homebrew/bin:$PATH"

# Invoke clang for wasm32 with lld:
clang --target=wasm32 -nostdlib -fuse-ld=lld \
  -B/opt/homebrew/bin \
  -Wl,--no-entry \
  -Wl,--export-all \
  -Wl,--allow-undefined \
  -o Program.wasm Program.ll
```

### 3. Run in Browser
1. Open `wasm-runner.html` in your browser.  
2. Click **Choose File**, select `Program.wasm`.  
3. Provide any stdin inputs.  
4. Click **Run WASM** to see output.

---

## 🔧 Implementation Details

1. **Parsing & AST**  
   - ANTLR4 grammar (`delphi.g4`) → parse tree → AST nodes  
   - Performs simple optimizations (constant folding)

2. **LLVM IR Generation**  
   - `AdvancedDelphiLLVMCompiler` uses a visitor pattern  
   - Tracks symbol tables, register naming, label creation  
   - Maps Delphi types → LLVM types, statements → IR instructions  

3. **WebAssembly Emission**  
   - LLVM IR → `.ll` → `llc` → `.o` → `clang`/`wasm-ld` → `.wasm`  
   - JavaScript runtime binds imports (`printInt`, `printString`, `malloc`, etc.)

---

## ⚠️ Known Limitations

- Limited string handling & no dynamic arrays  
- Only integer input via `ReadLn`  
- No exception handling, RTTI, or generics  
- Basic error recovery  
