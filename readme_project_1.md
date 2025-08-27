# Delphi Interpreter

This project implements a Delphi-like interpreter in Java using ANTLR, supporting object-oriented features such as classes, encapsulation, inheritance, and interfaces. Below is an explanation of the test cases and instructions for compilation and execution.

## Project Structure
- **src/delphi**: Java source files.
  - **src/delphi/delphi.g4**: ANTLR grammar file for Delphi syntax.
- **test**: Delphi test cases:
  - `test1_classes_objects.pas`
  - `test2_constructors_destructors.pas`
  - `test3_encapsulation.pas`
  - `test4_inheritance.pas` (Bonus)
  - `test5_interfaces.pas` (Bonus)
  - `test_num_read.pas` (ReadLn Input Test)

## How to Compile and Run
- **Note:** Update the ANTLR JAR path according to your device.
- **Generate Parser and Visitor:**
  ```bash
  antlr4 -Dlanguage=Java -visitor delphi.g4
  ```
- **Compile Java Files:**
  ```bash
  javac -cp "/usr/local/lib/antlr-4.13.2-complete.jar" -d src/ src/delphi/*.java
  ```
- **Run a Test Case:**
  ```bash
  java -cp "/usr/local/lib/antlr-4.13.2-complete.jar:src/" Main test/<test_file>.pas
  ```

## Test Case Explanations
### Test1: Classes and Objects
- **Purpose:** Demonstrates class creation and object instantiation.
- **Highlights:** Uses constructors for initialization and methods for displaying object details.

### Test2: Constructors and Destructors
- **Purpose:** Tests constructors for initialization and destructors for cleanup.
- **Highlights:** Displays messages during object creation and destruction.

### Test3: Encapsulation (with Private State)
- **Purpose:** Illustrates encapsulation and access control.
- **Highlights:**
  - `BankAccount` class with private fields (`accountNumber`, `balance`).
  - Public methods (`ShowAccountInfo`, `Deposit`) access and modify state.
  - Demonstrates secure access to private state using public methods.

### Test4: Inheritance *(Bonus)*
- **Purpose:** Demonstrates inheritance where a derived class extends a base class.
- **Highlights:** A `Dog` class inherits from `Animal`, overriding the `Speak()` method.

### Test5: Interfaces *(Bonus)*
- **Purpose:** Shows the use of interfaces for abstraction.
- **Highlights:** A `Car` class implements a `Vehicle` interface, providing `Drive` and `Stop` methods.

### Test_Num_Read: `ReadLn` Input Handling
- **Purpose:** Demonstrates user input handling with `ReadLn`.
- **Highlights:**
  - Prompts the user to enter a number.
  - Displays the entered number using `WriteLn`.

## Summary
- **Interpreter:** A Java-based interpreter for a Delphi-like language using ANTLR.
- **Test Suite:** Covers classes, constructors/destructors, encapsulation, with bonus tests for inheritance and interfaces.
- **Usage:** Follow the commands above to generate the parser, compile the code, and run the tests.

Happy Testing!

