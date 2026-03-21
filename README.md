# MicroJava Compiler (JFlex + CUP)

## Overview
This project is a compiler for a simplified Java-like language called MicroJava. It implements the full compilation pipeline, including lexical analysis, parsing, semantic analysis, and code generation.

The compiler is built using tools such as JFlex for lexing and CUP for parsing, along with custom logic for semantic checks and code generation. MicroJava supports a subset of Java features, making it suitable for learning and experimenting with compiler design.

---

## Features
- Lexical analysis using JFlex  
- Syntax analysis using CUP (LALR parser)  
- Semantic analysis with symbol table management  
- Code generation for a target virtual machine  
- Support for core language constructs:
  - Variables (global and local)
  - Functions/methods
  - Conditional statements (ternary operator)
  - Expressions (arithmetic and logical)
  - Arrays
  - Enums
  - Function calls  

---

## Compilation Pipeline

### 1. Lexical Analysis
- Implemented using JFlex  
- Tokenizes source code into a stream of tokens  
- Handles identifiers, keywords, literals, and operators  

### 2. Syntax Analysis
- Implemented using CUP  
- Builds a parse tree based on grammar rules  
- Detects syntax errors  

### 3. Semantic Analysis
- Performs type checking  
- Validates variable and function declarations  
- Ensures correct scope handling  
- Uses a symbol table for tracking identifiers  

### 4. Code Generation
- Generates bytecode (or target instructions)  
- Translates parsed and validated input into executable form  
- Supports expressions, control flow, and function calls  

---

## Supported Language Features

### Data Types
- Integer
- Char
- Boolean
- Arrays
- Enums

### Control Flow
- Ternary operator

### Program Structure
- Global variables  
- Local variables  
- Functions / methods  

### Expressions
- Arithmetic operations (+, -, *, /)  
- Relational operations (==, !=, <, >, etc.)  
- Logical expressions  

---

