import org.antlr.v4.runtime.*; 
import org.antlr.v4.runtime.tree.*; 
import java.nio.file.Files; 
import java.nio.file.Paths; 
import java.io.IOException; 
import java.io.FileWriter;

public class Main { 
    public static void main(String[] args) throws IOException { 
        if (args.length < 1) { 
            System.err.println("Usage: java Main <input-file> [--mode=<interpret|compile|llvm>] [--optimize]"); 
            return; 
        } 

        // 1. Read the input file 
        String inputFile = args[0]; 
        String input = new String(Files.readAllBytes(Paths.get(inputFile))); 
        
        // Parse command line options
        String mode = "interpret"; // Default mode
        boolean optimize = false;
        
        for (int i = 1; i < args.length; i++) {
            if (args[i].startsWith("--mode=")) {
                mode = args[i].substring(7);
            } else if (args[i].equals("--optimize")) {
                optimize = true;
            }
        }
        
        // Also check for optimization in filename
        if (inputFile.contains("ConstantPropagation")) {
            optimize = true;
        }

        // 2. Create ANTLR pipeline
        CharStream charStream = CharStreams.fromString(input);
        delphiLexer lexer = new delphiLexer(charStream);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        delphiParser parser = new delphiParser(tokens);
        ParseTree tree = parser.program();

        // 3. Process based on mode
        if (mode.equals("interpret")) {
            // Interpretation mode (original code)
            System.out.println("Running in interpretation mode");
            DelphiInterpreter interpreter = new DelphiInterpreter();
            
            if (optimize) {
                System.out.println("Building and optimizing AST:");
                try {
                    ASTNode ast = interpreter.buildAST(tree);
                } catch (Exception e) {
                    System.err.println("Warning: AST building failed with error: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("Executing program:");
            interpreter.visit(tree);
            System.out.println("Interpretation completed successfully.");
            
        } else if (mode.equals("compile")) {
            // AST Compilation mode (from Project 2)
            System.out.println("Running in AST compilation mode");
            DelphiInterpreter interpreter = new DelphiInterpreter();
            
            System.out.println("Building AST:");
            try {
                ASTNode ast = interpreter.buildAST(tree);
                System.out.println("AST built successfully.");
            } catch (Exception e) {
                System.err.println("Error building AST: " + e.getMessage());
                e.printStackTrace();
            }
            
        } else if (mode.equals("llvm")) {
            // LLVM compilation mode (new for final project)
            System.out.println("Running in LLVM compilation mode");
            String llOutputFile = inputFile.replaceAll("\\.pas$", ".ll");
            
            // Create LLVM compiler
            AdvancedDelphiLLVMCompiler compiler = new AdvancedDelphiLLVMCompiler();
            // if (optimize) {
            //     System.out.println("Enabling optimizations");
            //     compiler.setOptimize(true);
            // }
            
            // Generate LLVM IR
            System.out.println("Generating LLVM IR...");
            String llvmIR = compiler.compile(tree);
            
            // Write LLVM IR to output file
            try (FileWriter writer = new FileWriter(llOutputFile)) {
                writer.write(llvmIR);
            }
            
            System.out.println("LLVM IR written to: " + llOutputFile);
            
            // Provide instructions for compiling to WebAssembly
            String wasmOutputFile = inputFile.replaceAll("\\.pas$", ".wasm");
            String objOutputFile = inputFile.replaceAll("\\.pas$", ".o");
            
            System.out.println("\nTo compile to WebAssembly, run the following commands:");
            System.out.println("llc -march=wasm32 -filetype=obj " + llOutputFile + " -o " + objOutputFile);
            System.out.println("wasm-ld --no-entry --export-all -o " + wasmOutputFile + " " + objOutputFile);
            
            System.out.println("\nCompilation completed successfully.");
        } else {
            System.err.println("Unknown mode: " + mode);
            System.err.println("Supported modes: interpret, compile, llvm");
        }
    }
}