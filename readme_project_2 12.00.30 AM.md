# Delphi / Turbo Pascal Interpreter - Project 2

This project implements advanced features of the Delphi/Turbo Pascal language using ANTLR and Java. It extends Project 1 with additional constructs like loops, procedures/functions, scoping, and introduces symbolic analysis using an Abstract Syntax Tree (AST). The visitor pattern is used to evaluate the parse tree.

---

## ✅ Features Implemented


(bonus)

---

## 🧪 Test Cases

### 🔁 Control Flow
- **TestForLoops.pas**: Tests `for` loops with `break` and `continue`.
- **TestWhileBreakContinue.pas**: Validates `while` loop with `break`.

### 📐 Scoping
- **TestScopes.pas**: Ensures inner blocks create new scopes with variable shadowing.
- **TestGlobals.pas**: Checks visibility of global variables inside procedures and functions.

### ➗ Functions and Parameters
- **TestParameters.pas**: Evaluates functions with formal parameters and nested expressions.

### ⚡ Constant Propagation (Bonus)
- **TestConstantPropagation.pas**: Verifies compile-time evaluation of constant expressions.

### 🧪 Project 1 Tests
Includes tests covering:
- Object-oriented features: Classes, Objects, Constructors, Destructors
- Encapsulation, Inheritance, Interfaces
- User input handling via `ReadLn`

---

## ▶️ How to Run

### 1. Generate ANTLR files

```bash
antlr4 -Dlanguage=Java -visitor delphi.g4
```

### 2. Compile the Java files

```bash
javac -cp "/usr/local/lib/antlr-4.13.2-complete.jar" -d src/ src/delphi/*.java
```

### 3. Run the Interpreter

```bash
java -cp "/usr/local/lib/antlr-4.13.2-complete.jar:src/" Main test/<test_file>.pas
```

Replace `<test_file>.pas` with any test case file to run others.

### 4. Run with AST Optimization (optional)

The AST optimization is automatically applied for constant propagation tests, but you can enable it for any test case:

```bash
java -cp "/usr/local/lib/antlr-4.13.2-complete.jar:src/" Main test/<test_file>.pas --optimize
```

---

#
### 🧠 Constant Propagation (Bonus Feature)
The AST enables static analysis and optimization of code:

#### Before Optimization:
```
v := 
  *
    2
    +
      10
      11
v := 
  +
    v
    *
      2
      3
```

#### After Optimization:
```
v := 
  42
v := 
  +
    v
    6
```

This demonstrates how constant expressions are evaluated at compile-time rather than runtime, improving execution efficiency.

---

## 🔧 Requirements

- Java 11 or later
- ANTLR 4.x

---




