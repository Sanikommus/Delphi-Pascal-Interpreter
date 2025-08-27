import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.*;
import java.io.*;

// Simple Value class for storing various data types (int, float, boolean, string, or object references)
class Value {
    public static final Value VOID = new Value(new Object());
    public static final Value NULL = new Value((Object)null);

    private Object value;

    public Value(Object v) {
        this.value = v;
    }

    public boolean isFloat() {
        return value instanceof Number;
    }

    public float asFloat() {
        if (isFloat()) {
            return ((Number)value).floatValue();
        }
        throw new RuntimeException("Value is not numeric: " + value);
    }

    public int asInt() {
        return (int)asFloat();
    }

    public boolean asBoolean() {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        // If numeric, treat 0 as false, non-zero as true
        if (isFloat()) {
            return Math.abs(asFloat()) > 1e-9;
        }
        if (value == null) {
            return false;
        }
        throw new RuntimeException("Value cannot be converted to boolean: " + value);
    }

    public String asString() {
        if (value == null) {
            return "null";
        }
        return value.toString();
    }

    public Object asObject() {
        return value;
    }

    @Override
    public String toString() {
        return asString();
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Value) {
            Value other = (Value)o;
            return Objects.equals(this.value, other.value);
        }
        return false;
    }
}

class ClassDefinition {
    Map<String, MethodDefinition> methods = new HashMap<>();
    MethodDefinition constructor = null; 
    MethodDefinition destructor = null;
    String name;

    // NEW: store declared fields as fieldName -> fieldType
    Map<String, String> fields = new HashMap<>();

    public ClassDefinition(String n) {
        this.name = n;
    }
}

class MethodDefinition {
    String name;            // e.g., "Create"
    List<String> paramNames;
    List<String> paramTypes;
    ParseTree body;         // the block parse tree

    MethodDefinition(String name) {
        this.name = name;
        this.paramNames = new ArrayList<>();
        this.paramTypes = new ArrayList<>();
    }
}

// Represents an instance of a class, with fields and a reference to its ClassDefinition
class ObjectInstance {
    ClassDefinition classDef;
    // Field map: fieldName -> Value
    Map<String, Value> fields = new HashMap<>();

    public ObjectInstance(ClassDefinition def) {
        this.classDef = def;
    }
}

public class DelphiInterpreter extends delphiBaseVisitor<Value> {

    // Exception classes for loop control
    public static class BreakException extends RuntimeException {}
    public static class ContinueException extends RuntimeException {}

    // Debug toggles
    private static final boolean DEBUG_ASSIGN = true;
    private static final boolean DEBUG_OBJECT = true;
    private static final boolean DEBUG_METHOD = true;
    private static final boolean DEBUG_SCOPE = true;

    // Global scope + local scopes
    private Map<String, Value> globalScope = new HashMap<>();
    private Stack<Map<String, Value>> scopeStack = new Stack<>();

    // For storing classes: className -> ClassDefinition
    private Map<String, ClassDefinition> classes = new HashMap<>();

    // For storing global procedures and functions: name -> MethodDefinition
    private Map<String, MethodDefinition> globalProcedures = new HashMap<>();

    // For controlling loops (no longer used for break/continue)
    private boolean evalLoop = true;
    private boolean evalLoopBlock = true;

    // Track the current object context, if needed
    private String currentObjectContext = null;

    private ProgramNode currentProgram;
    private boolean buildingAST = false;

    // Method to build and optimize AST
    public ASTNode buildAST(ParseTree tree) {
        currentProgram = null;
        buildingAST = true;
        ASTNode ast = buildASTNode(tree);
        if (ast != null) {
            System.out.println("Original AST:");
            System.out.println(ast.toString(0));
            System.out.println("\nOptimized AST:");
            ast = ast.optimize();
            System.out.println(ast.toString(0));
        }else {
            System.out.println("Failed to build AST");
        }
        buildingAST = false;
        return ast;
    }

    // Recursive method to build AST nodes
    private ASTNode buildASTNode(ParseTree tree) {
        if (tree instanceof delphiParser.ProgramContext) {
            return buildASTNode(((delphiParser.ProgramContext) tree).programUnit());
        }
        else if (tree instanceof delphiParser.ProgramUnitContext) {
            delphiParser.ProgramUnitContext ctx = (delphiParser.ProgramUnitContext) tree;
            currentProgram = new ProgramNode(ctx.ID().getText());
            
            // Add declarations
            if (ctx.declarations() != null) {
                for (int i = 0; i < ctx.declarations().getChildCount(); i++) {
                    ASTNode declaration = buildASTNode(ctx.declarations().getChild(i));
                    if (declaration != null) {
                        currentProgram.addDeclaration(declaration);
                    }
                }
            }
            
            // Add body
            if (ctx.compoundStatement() != null) {
                ASTNode body = buildASTNode(ctx.compoundStatement());
                if (body instanceof CompoundStatementNode) {
                    currentProgram.setBody((CompoundStatementNode) body);
                }
            }
            
            return currentProgram;
        }
        else if (tree instanceof delphiParser.VariableDeclarationContext) {
            delphiParser.VariableDeclarationContext ctx = (delphiParser.VariableDeclarationContext) tree;
            return new VarDeclarationNode(ctx.ID().getText(), ctx.typeName().getText());
        }
        else if (tree instanceof delphiParser.CompoundStatementContext) {
            System.out.println("Processing compound statement with " + 
                      ((delphiParser.CompoundStatementContext)tree).statement().size() + 
                      " statements");
            delphiParser.CompoundStatementContext ctx = (delphiParser.CompoundStatementContext) tree;
            CompoundStatementNode node = new CompoundStatementNode();
            
            for (int i = 0; i < ctx.statement().size(); i++) {
                System.out.println("Statement " + i + " class: " + ctx.statement(i).getClass().getName());
                ASTNode stmt = buildASTNode(ctx.statement(i));
                if (stmt != null) {
                    System.out.println("Added statement of type: " + stmt.getClass().getName());
                    node.addStatement(stmt);
                } else {
                    System.out.println("Failed to build AST node for statement: " + ctx.statement(i).getText());
                }
            }
            
            return node;
        }
        else if (tree instanceof delphiParser.AssignmentContext) {
            delphiParser.AssignmentContext ctx = (delphiParser.AssignmentContext) tree;
            String variable = ctx.designator().getText();
            ASTNode expression = buildASTNode(ctx.expr());
            return new AssignmentNode(variable, expression);
        }
        else if (tree instanceof delphiParser.PrintStatementContext) {
            delphiParser.PrintStatementContext ctx = (delphiParser.PrintStatementContext) tree;
            ASTNode expression = buildASTNode(ctx.expr());
            return new PrintStatementNode(expression);
        }
        else if (tree instanceof delphiParser.IfStatementContext) {
            delphiParser.IfStatementContext ctx = (delphiParser.IfStatementContext) tree;
            ASTNode condition = buildASTNode(ctx.expr());
            ASTNode thenBranch = buildASTNode(ctx.statement(0));
            ASTNode elseBranch = ctx.statement().size() > 1 ? buildASTNode(ctx.statement(1)) : null;
            return new IfStatementNode(condition, thenBranch, elseBranch);
        }
        else if (tree instanceof delphiParser.WhileStatementContext) {
            delphiParser.WhileStatementContext ctx = (delphiParser.WhileStatementContext) tree;
            ASTNode condition = buildASTNode(ctx.expr());
            ASTNode body = buildASTNode(ctx.statement());
            return new WhileStatementNode(condition, body);
        }
        else if (tree instanceof delphiParser.ForStatementContext) {
            delphiParser.ForStatementContext ctx = (delphiParser.ForStatementContext) tree;
            String variable = ctx.ID().getText();
            ASTNode startExpr = buildASTNode(ctx.expr(0));
            ASTNode endExpr = buildASTNode(ctx.expr(1));
            boolean ascending = ctx.getChild(4).getText().equals("to");
            ASTNode body = buildASTNode(ctx.statement());
            return new ForStatementNode(variable, startExpr, endExpr, ascending, body);
        }
        else if (tree instanceof delphiParser.IntExprContext) {
            delphiParser.IntExprContext ctx = (delphiParser.IntExprContext) tree;
            return new IntLiteralNode(Integer.parseInt(ctx.INT().getText()));
        }
        else if (tree instanceof delphiParser.StringExprContext) {
            delphiParser.StringExprContext ctx = (delphiParser.StringExprContext) tree;
            String text = ctx.STRING().getText();
            // Remove surrounding quotes
            return new StringLiteralNode(text.substring(1, text.length() - 1));
        }
        else if (tree instanceof delphiParser.BoolExprContext) {
            delphiParser.BoolExprContext ctx = (delphiParser.BoolExprContext) tree;
            return new BoolLiteralNode(Boolean.parseBoolean(ctx.BOOL().getText()));
        }
        else if (tree instanceof delphiParser.VarExprContext) {
            delphiParser.VarExprContext ctx = (delphiParser.VarExprContext) tree;
            return new VariableNode(ctx.designator().getText());
        }
        else if (tree instanceof delphiParser.MulDivExprContext) {
            delphiParser.MulDivExprContext ctx = (delphiParser.MulDivExprContext) tree;
            ASTNode left = buildASTNode(ctx.expr(0));
            ASTNode right = buildASTNode(ctx.expr(1));
            String op = ctx.getChild(1).getText();
            return new BinaryOpNode(op, left, right);
        }
        else if (tree instanceof delphiParser.AddSubExprContext) {
            delphiParser.AddSubExprContext ctx = (delphiParser.AddSubExprContext) tree;
            ASTNode left = buildASTNode(ctx.expr(0));
            ASTNode right = buildASTNode(ctx.expr(1));
            String op = ctx.getChild(1).getText();
            return new BinaryOpNode(op, left, right);
        }
        else if (tree instanceof delphiParser.CompareExprContext) {
            delphiParser.CompareExprContext ctx = (delphiParser.CompareExprContext) tree;
            ASTNode left = buildASTNode(ctx.expr(0));
            ASTNode right = buildASTNode(ctx.expr(1));
            String op = ctx.getChild(1).getText();
            return new BinaryOpNode(op, left, right);
        }
        else if (tree instanceof delphiParser.ParenExprContext) {
            delphiParser.ParenExprContext ctx = (delphiParser.ParenExprContext) tree;
            return buildASTNode(ctx.expr());
        }
        else if (tree instanceof delphiParser.BreakStatementContext || 
                tree instanceof delphiParser.ContinueStatementContext) {
            // These statements don't need specific AST nodes for optimization
            return null;
        }// Add this to your buildASTNode method
    else if (tree instanceof delphiParser.StatementContext) {
    delphiParser.StatementContext ctx = (delphiParser.StatementContext) tree;
    
    // Figure out what type of statement this is by checking its children
    if (ctx.getChildCount() > 0) {
        ParseTree firstChild = ctx.getChild(0);
        
        // Check for various statement types
        if (firstChild instanceof delphiParser.AssignmentContext) {
            return buildASTNode(firstChild);
        } 
        else if (firstChild instanceof delphiParser.PrintStatementContext) {
            return buildASTNode(firstChild);
        }
        else if (firstChild instanceof delphiParser.IfStatementContext) {
            return buildASTNode(firstChild);
        }
        else if (firstChild instanceof delphiParser.WhileStatementContext) {
            return buildASTNode(firstChild);
        }
        else if (firstChild instanceof delphiParser.ForStatementContext) {
            return buildASTNode(firstChild);
        }
        // Add other statement types as needed
        
        System.out.println("Unhandled statement child type: " + firstChild.getClass().getName());
    }
    
    System.out.println("Empty or unrecognized statement");
    return null;
    }
        
        // If we reach here, we don't have a specific handler for this tree node yet
        return null;
    }

    // Modified visit method to intercept parse tree visits when building AST
    @Override
    public Value visit(ParseTree tree) {
        if (buildingAST) {
            // When building AST, we don't evaluate anything
            return Value.VOID;
        }
        return super.visit(tree);
    }
    // ============ Helpers ============

    private Map<String, Value> getCurrentScope() {
        if (scopeStack.isEmpty()) {
            scopeStack.push(globalScope);
        }
        return scopeStack.peek();
    }

    private void createNewScope() {
        Map<String, Value> newScope = new HashMap<>(getCurrentScope());
        scopeStack.push(newScope);
    }

    // Push a new scope based solely on the global scope.
    private void pushGlobalScope() {
        Map<String, Value> newScope = new HashMap<>(globalScope);
        scopeStack.push(newScope);
    }

    private void adjustScope() {
        Map<String, Value> popped = scopeStack.pop();
        Map<String, Value> oldTop = getCurrentScope();
        for (Map.Entry<String, Value> e : popped.entrySet()) {
            oldTop.put(e.getKey(), e.getValue());
        }
    }

    private Value findVariable(String varName) {
        // Check from topmost scope down
        for (int i = scopeStack.size() - 1; i >= 0; i--) {
            Map<String, Value> s = scopeStack.get(i);
            if (s.containsKey(varName)) {
                return s.get(varName);
            }
        }
        return Value.NULL;
    }

    // Utility function to create a default Value based on Delphi type
    private Value defaultValueForType(String delphiType) {
        switch(delphiType) {
            case "Integer": return new Value(0);
            case "Boolean": return new Value(false);
            case "String": return new Value("");
            default: return Value.NULL; // Possibly a class
        }
    }

    // ============ Grammar Entry ============

    @Override
    public Value visitProgram(delphiParser.ProgramContext ctx) {
        // top-level entry
        scopeStack.push(globalScope);
        Value result = visit(ctx.programUnit());
        return result;
    }

    @Override
    public Value visitProgramUnit(delphiParser.ProgramUnitContext ctx) {
        if (ctx.usesClause() != null) {
            visit(ctx.usesClause());
        }
        visit(ctx.declarations());
        visit(ctx.compoundStatement());
        return Value.VOID;
    }

    @Override
    public Value visitDeclarations(delphiParser.DeclarationsContext ctx) {
        return visitChildren(ctx);
    }

    // ============= Class Declaration Handling =============

    @Override
    public Value visitClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
        String className = ctx.ID().getText();
        
        // Create a new ClassDefinition
        ClassDefinition cdef = new ClassDefinition(className);

        // Handle inheritance if present: e.g. 'class (ParentClass)'
        if (ctx.inheritance() != null) {
            String parentName = ctx.inheritance().ID().getText();
            ClassDefinition parentDef = classes.get(parentName);

            if (parentDef != null) {
                // Merge parent fields into this child's fields
                for (Map.Entry<String, String> entry : parentDef.fields.entrySet()) {
                    String parentFieldName = entry.getKey();
                    String parentFieldType = entry.getValue();
                    // Only add if child hasn't already defined the same field
                    if (!cdef.fields.containsKey(parentFieldName)) {
                        cdef.fields.put(parentFieldName, parentFieldType);
                    }
                }

                // Merge parent methods, unless child overrides them
                for (Map.Entry<String, MethodDefinition> entry : parentDef.methods.entrySet()) {
                    String parentMethodName = entry.getKey();
                    MethodDefinition parentMethodDef = entry.getValue();
                    // If child does NOT override parentMethodName, copy it
                    if (!cdef.methods.containsKey(parentMethodName)) {
                        cdef.methods.put(parentMethodName, parentMethodDef);
                    }
                }

                // Inherit constructor if child doesn't define one
                if (cdef.constructor == null && parentDef.constructor != null) {
                    cdef.constructor = parentDef.constructor;
                }

                // Inherit destructor if child doesn't define one
                if (cdef.destructor == null && parentDef.destructor != null) {
                    cdef.destructor = parentDef.destructor;
                }
            }
        }

        // Parse the body: 'classBody -> sectionList -> (publicSection | privateSection)*'
        if (ctx.classBody() != null && ctx.classBody().sectionList() != null) {
            delphiParser.SectionListContext sectionList = ctx.classBody().sectionList();
            // Process each section (public / private)
            for (int i = 0; i < sectionList.getChildCount(); i++) {
                ParseTree section = sectionList.getChild(i);
                if (section instanceof delphiParser.PublicSectionContext) {
                    visitClassSection((delphiParser.PublicSectionContext)section, cdef, "public");
                } 
                else if (section instanceof delphiParser.PrivateSectionContext) {
                    visitClassSection((delphiParser.PrivateSectionContext)section, cdef, "private");
                }
            }
        }

        // Finally, store the completed class definition
        classes.put(className, cdef);
        return Value.VOID;
    }

    private void visitClassSection(ParserRuleContext sectionCtx, 
                                   ClassDefinition cdef, 
                                   String accessLevel) {
        // For 'publicSection' or 'privateSection', 
        // the children are fieldDeclaration, methodDeclaration, constructorDeclaration, etc.
        for (int i = 0; i < sectionCtx.getChildCount(); i++) {
            ParseTree child = sectionCtx.getChild(i);

            if (child instanceof delphiParser.FieldDeclarationContext) {
                visitFieldDeclaration((delphiParser.FieldDeclarationContext) child, cdef, accessLevel);
            }
            else if (child instanceof delphiParser.MethodDeclarationContext) {
                visitMethodDeclaration((delphiParser.MethodDeclarationContext) child, cdef, accessLevel);
            }
            else if (child instanceof delphiParser.ConstructorDeclarationContext) {
                visitConstructorDeclaration((delphiParser.ConstructorDeclarationContext) child, cdef, accessLevel);
            }
            else if (child instanceof delphiParser.DestructorDeclarationContext) {
                // In a full interpreter, parse destructor logic
                visitDestructorDeclaration((delphiParser.DestructorDeclarationContext) child, cdef, accessLevel);
            }
        }
    }

    private void visitFieldDeclaration(delphiParser.FieldDeclarationContext ctx, 
                                       ClassDefinition cdef, 
                                       String accessLevel) {
        String fieldName = ctx.ID().getText();
        String fieldType = ctx.typeName().getText();
        // Optionally store in a fields map: 
        cdef.fields.put(fieldName, fieldType);
    }

    private void visitMethodDeclaration(delphiParser.MethodDeclarationContext ctx, 
                                        ClassDefinition cdef,
                                        String accessLevel) {
        if (ctx.procedureDeclaration() != null) {
            delphiParser.ProcedureDeclarationContext pCtx = ctx.procedureDeclaration();
            String procName = pCtx.ID().getText(); 

            // Create a method definition
            MethodDefinition mdef = new MethodDefinition(procName);

            // If it has parameters: (paramList)
            if (pCtx.paramList() != null) {
                for (delphiParser.ParamContext param : pCtx.paramList().param()) {
                    mdef.paramNames.add(param.ID().getText());
                    mdef.paramTypes.add(param.typeName().getText());
                }
            }

            // The procedure body is in pCtx.block()
            mdef.body = pCtx.block();
            // Store in cdef.methods
            cdef.methods.put(procName, mdef);
        }
        else if (ctx.functionDeclaration() != null) {
            delphiParser.FunctionDeclarationContext fCtx = ctx.functionDeclaration();
            String funcName = fCtx.ID().getText();

            // Similar approach, but store the function return type
            MethodDefinition mdef = new MethodDefinition(funcName);

            // If paramList is present
            if (fCtx.paramList() != null) {
                for (delphiParser.ParamContext param : fCtx.paramList().param()) {
                    mdef.paramNames.add(param.ID().getText());
                    mdef.paramTypes.add(param.typeName().getText());
                }
            }

            // Return type
            String returnType = fCtx.typeName().getText();

            // The function body is in fCtx.block()
            mdef.body = fCtx.block();
            cdef.methods.put(funcName, mdef);
        }
    }

    private void visitConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx, 
                                             ClassDefinition cdef,
                                             String accessLevel) {
        // Typically 'constructor Create(...)'
        MethodDefinition ctor = new MethodDefinition("Create");
        
        // If parameters exist
        if (ctx.paramList() != null) {
            for (delphiParser.ParamContext param : ctx.paramList().param()) {
                ctor.paramNames.add(param.ID().getText());
                ctor.paramTypes.add(param.typeName().getText());
            }
        }

        // The constructor block is ctx.block()
        ctor.body = ctx.block();
        cdef.constructor = ctor;
    }

    private void visitDestructorDeclaration(delphiParser.DestructorDeclarationContext ctx,
        ClassDefinition cdef,
        String accessLevel) {
        // Create a new method definition for the destructor.
        MethodDefinition dtor = new MethodDefinition("Destroy");
        // (No parameters are expected for destructors.)
        // According to your grammar, after the tokens 'destructor' 'Destroy' ';' 'override' ';'
        // the destructor's code block follows.
        dtor.body = ctx.block();
        // Store the destructor in the class definition.
        cdef.destructor = dtor;
    }

    /**
     * Executes the constructor logic by:
     * 1. Creating a new constructor scope.
     * 2. Storing 'this' object fields + constructor parameters.
     * 3. Visiting the constructor block.
     * 4. Copying any modified fields back to the object instance.
     */
    private void executeConstructor(MethodDefinition ctorDef, 
                                   ObjectInstance instance, 
                                   List<Value> argValues) 
    {
        // 1. Create constructor scope
        Map<String, Value> ctorScope = new HashMap<>();
        scopeStack.push(ctorScope);

        // 2. Put object fields in ctorScope so "name := n" can assign
        for (Map.Entry<String, Value> entry : instance.fields.entrySet()) {
            ctorScope.put(entry.getKey(), entry.getValue());
        }

        // 2b. Add constructor parameters (n, a, etc.)
        for (int i = 0; i < ctorDef.paramNames.size(); i++) {
            String pName = ctorDef.paramNames.get(i);
            Value pVal = argValues.size() > i ? argValues.get(i) : Value.NULL;
            ctorScope.put(pName, pVal);
        }

        // 3. Visit the constructor block parse tree
        delphiParser.BlockContext blockCtx = (delphiParser.BlockContext) ctorDef.body;
        visit(blockCtx);

        // 4. Copy back any changed fields to the object
        for (String fieldName : instance.fields.keySet()) {
            if (ctorScope.containsKey(fieldName)) {
                instance.fields.put(fieldName, ctorScope.get(fieldName));
            }
        }
        // Pop the scope
        scopeStack.pop();
    }

    private Value executeDestructor(MethodDefinition dtorDef, ObjectInstance instance) {
        // Create a new destructor scope.
        Map<String, Value> dtorScope = new HashMap<>();
        scopeStack.push(dtorScope);
        
        // Copy instance fields into the destructor scope.
        for (Map.Entry<String, Value> entry : instance.fields.entrySet()) {
            dtorScope.put(entry.getKey(), entry.getValue());
        }
        
        // Execute the destructor block (which should be a block parse tree).
        delphiParser.BlockContext blockCtx = (delphiParser.BlockContext) dtorDef.body;
        visit(blockCtx);
        
        // Optionally merge any changes back to the object instance.
        for (String fieldName : instance.fields.keySet()) {
            if (dtorScope.containsKey(fieldName)) {
                instance.fields.put(fieldName, dtorScope.get(fieldName));
            }
        }
        
        scopeStack.pop();
        return Value.VOID;
    }

    @Override
    public Value visitVariableDeclaration(delphiParser.VariableDeclarationContext ctx) {
        // e.g. var x : Integer
        String varName = ctx.ID().getText();
        String tName = ctx.typeName().getText();
        getCurrentScope().put(varName, defaultValueForType(tName));
        return Value.VOID;
    }

    // ============= Global Procedure and Function Declarations =============
    @Override
    public Value visitProcedureDeclarationGlobal(delphiParser.ProcedureDeclarationGlobalContext ctx) {
        String procName = ctx.ID().getText();
        MethodDefinition mdef = new MethodDefinition(procName);
        if (ctx.paramList() != null) {
            for (delphiParser.ParamContext param : ctx.paramList().param()) {
                mdef.paramNames.add(param.ID().getText());
                mdef.paramTypes.add(param.typeName().getText());
            }
        }
        mdef.body = ctx.block();
        globalProcedures.put(procName, mdef);
        return Value.VOID;
    }

    @Override
    public Value visitFunctionDeclarationGlobal(delphiParser.FunctionDeclarationGlobalContext ctx) {
        String funcName = ctx.ID().getText();
        MethodDefinition mdef = new MethodDefinition(funcName);
        if (ctx.paramList() != null) {
            for (delphiParser.ParamContext param : ctx.paramList().param()) {
                mdef.paramNames.add(param.ID().getText());
                mdef.paramTypes.add(param.typeName().getText());
            }
        }
        mdef.body = ctx.block();
        globalProcedures.put(funcName, mdef);
        return Value.VOID;
    }

    // ============= CompoundStatement (Main block) =============
    private void popScope() {
        // if (DEBUG_SCOPE) System.out.println("Popping scope");
        if (!scopeStack.isEmpty()) {
            scopeStack.pop();
        }
    }

    @Override
    public Value visitCompoundStatement(delphiParser.CompoundStatementContext ctx) {
        createNewScope();
        try {
            return visitChildren(ctx);
        } finally {
            adjustScope();
        }
    }
    

    // ============= Print Statement =============
    private static final boolean DEBUG_PARSER = true;

    // Add this method to track statement execution
    private void debugStatement(String statementType, ParserRuleContext ctx) {
        if (DEBUG_PARSER) {
            System.out.println("[DEBUG_PARSER] Executing " + statementType + 
                            " at line " + ctx.getStart().getLine() +
                            " column " + ctx.getStart().getCharPositionInLine());
        }
    }
    @Override
    public Value visitPrintStatement(delphiParser.PrintStatementContext ctx) {
        // debugStatement("PrintStatement", ctx);
        // WriteLn(expr);
        Value val = visit(ctx.expr());
        System.out.println(val.asString());
        return Value.VOID;
    }
    

    // ============= If Statement =============

    @Override
    public Value visitIfStatement(delphiParser.IfStatementContext ctx) {
        Value condition = visit(ctx.expr());
        if (condition.asBoolean()) {
            visit(ctx.statement(0));
        } else if (ctx.statement().size() > 1) {
            visit(ctx.statement(1));
        }
        return Value.VOID;
    }

    // ============= While Statement =============

    @Override
    public Value visitWhileStatement(delphiParser.WhileStatementContext ctx) {
        while (visit(ctx.expr()).asBoolean()) {
            try {
                visit(ctx.statement());
            } catch (ContinueException ce) {
                // Skip to next iteration
            } catch (BreakException be) {
                break;
            }
        }
        return Value.VOID;
    }

    // ============= For Statement =============

    @Override
    public Value visitForStatement(delphiParser.ForStatementContext ctx) {
        // forStatement : 'for' ID ':=' expr ('to' | 'downto') expr 'do' statement ;
        String varName = ctx.ID().getText();
        Value startVal = visit(ctx.expr(0));
        Value endVal = visit(ctx.expr(1));
        // Determine if ascending (to) or descending (downto)
        boolean ascending = ctx.getChild(4).getText().equals("to");

        // Initialize the loop variable in current scope
        getCurrentScope().put(varName, startVal);

        try {
            if (ascending) {
                while (findVariable(varName).asInt() <= endVal.asInt()) {
                    try {
                        visit(ctx.statement());
                    } catch (ContinueException ce) {
                        // continue: skip remaining part of this iteration
                    }
                    // Increment loop variable
                    int current = findVariable(varName).asInt();
                    getCurrentScope().put(varName, new Value(current + 1));
                }
            } else {
                while (findVariable(varName).asInt() >= endVal.asInt()) {
                    try {
                        visit(ctx.statement());
                    } catch (ContinueException ce) {
                        // continue: skip remaining part of this iteration
                    }
                    // Decrement loop variable
                    int current = findVariable(varName).asInt();
                    getCurrentScope().put(varName, new Value(current - 1));
                }
            }
        } catch (BreakException be) {
            // break: exit the loop
        }
        return Value.VOID;
    }

    // ============= Break Statement =============

    @Override
    public Value visitBreakStatement(delphiParser.BreakStatementContext ctx) {
        // debugStatement("BreakStatement", ctx);
        throw new BreakException();
    }

    // ============= Continue Statement =============

    @Override
    public Value visitContinueStatement(delphiParser.ContinueStatementContext ctx) {
        // debugStatement("ContinueStatement", ctx);
        throw new ContinueException();
    }

    // ============= Assignment =============

    @Override
    public Value visitAssignment(delphiParser.AssignmentContext ctx) {
        // e.g. "name := n"
        String left = ctx.designator().getText(); 
        Value right = visit(ctx.expr());

        // If 'left' is a key in the current scope (including fields if we added them),
        // place the new value there.
        if (getCurrentScope().containsKey(left)) {
            getCurrentScope().put(left, right);
        } else {
            // If not found in top scope, default to the global or topmost scope logic
            getCurrentScope().put(left, right);
        }
        return Value.VOID;
    }

    // ============= Object Creation =============

    @Override
    public Value visitObjectCreation(delphiParser.ObjectCreationContext ctx) {
        // e.g. p := Person.Create('John', 30)
        String varName = ctx.ID(0).getText();  // p
        String className = ctx.ID(1).getText(); // Person
        ClassDefinition cdef = classes.get(className);
        if (cdef == null) {
            throw new RuntimeException("Class not found: " + className);
        }

        // 1. Create the object instance
        ObjectInstance instance = new ObjectInstance(cdef);

        // 1a. Initialize all declared fields from cdef.fields
        for (Map.Entry<String, String> fieldEntry : cdef.fields.entrySet()) {
            String fieldName = fieldEntry.getKey();
            String fieldType = fieldEntry.getValue();
            instance.fields.put(fieldName, defaultValueForType(fieldType));
        }

        // 2. Collect constructor arguments if present
        List<Value> argValues = new ArrayList<>();
        if (ctx.exprList() != null) {
            for (delphiParser.ExprContext e : ctx.exprList().expr()) {
                argValues.add(visit(e));
            }
        }

        // 3. Call the constructor, if it exists
        if (cdef.constructor != null) {
            executeConstructor(cdef.constructor, instance, argValues);
        }

        // 4. Wrap the object and store in the current scope
        Value wrappedObj = new Value(instance);
        getCurrentScope().put(varName, wrappedObj);

        return Value.VOID;
    }

    // ============= Method Call =============
    @Override
    public Value visitMethodCall(delphiParser.MethodCallContext ctx) {
        // Retrieve the designator text
        String designStr = ctx.designator().getText(); // e.g. "p.Display" or "Increase" (global call)

        // Check if the designator contains a dot. If not, it's a global procedure/function call.
        String[] parts = designStr.split("\\.");
        if (parts.length == 1) {
            // Global procedure/function call
            String procName = designStr;
            MethodDefinition mdef = globalProcedures.get(procName);
            if (mdef == null) {
                throw new RuntimeException("Global procedure/function " + procName + " not found.");
            }
            // Evaluate arguments if any
            List<Value> argValues = new ArrayList<>();
            if (ctx.exprList() != null) {
                for (delphiParser.ExprContext e : ctx.exprList().expr()) {
                    argValues.add(visit(e));
                }
            }
            
            // Use a new scope based solely on the global scope
            pushGlobalScope();
            
            // Add formal parameters to the new scope
            for (int i = 0; i < mdef.paramNames.size(); i++) {
                String paramName = mdef.paramNames.get(i);
                Value argVal = i < argValues.size() ? argValues.get(i) : Value.NULL;
                getCurrentScope().put(paramName, argVal);
            }
            
            // Execute the procedure/function body
            Value retVal = Value.VOID;
            if (mdef.body != null) {
                retVal = visit(mdef.body);
                if (retVal == null) retVal = Value.VOID;
            }
            // For functions, check if a "result" has been set
            if (getCurrentScope().containsKey("result")) {
                retVal = getCurrentScope().get("result");
            }
            popScope();
            return retVal;
        }

        // Otherwise, treat as an object method call.
        // 1. Split object + method
        String objVar = parts[0];
        String methodPart = parts[1];

        // 2. Remove trailing "()"
        if (methodPart.endsWith("()")) {
            methodPart = methodPart.substring(0, methodPart.length()-2);
        }

        // 3. Find the object instance
        Value objVal = findVariable(objVar);
        if (objVal == Value.NULL) {
            throw new RuntimeException("[DEBUG_METHOD] No such object: " + objVar);
        }
        ObjectInstance inst = (ObjectInstance) objVal.asObject();

        // 4. Handle special case for Free
        if (methodPart.equals("Free")) {
            if (inst.classDef.destructor != null) {
                executeDestructor(inst.classDef.destructor, inst);
            }
            // Remove or nullify the object reference in the current scope
            for (int i = scopeStack.size() - 1; i >= 0; i--) {
                Map<String, Value> scope = scopeStack.get(i);
                if (scope.containsKey(objVar)) {
                    scope.put(objVar, Value.NULL);
                    break;
                }
            }
            return Value.VOID;
        }

        // 5. Look for MethodDefinition
        MethodDefinition mdef = inst.classDef.methods.get(methodPart);
        if (mdef == null) {
            return Value.NULL;
        }

        // 6. Gather arguments if any
        List<Value> argValues = new ArrayList<>();
        if (ctx.exprList() != null) {
            for (delphiParser.ExprContext e : ctx.exprList().expr()) {
                argValues.add(visit(e));
            }
        }

        // 7. Execute the method
        Value result = executeMethod(mdef, inst, argValues);
        return result;
    }

    /**
     * Executes a method by:
     * 1. Pushing a new scope with object fields + parameters.
     * 2. Visiting the method's block parse tree.
     * 3. Copying updated fields back into the instance.
     * 4. Returning the method result if needed (for a function).
     */
    private Value executeMethod(MethodDefinition mdef, 
                                ObjectInstance instance, 
                                List<Value> argValues) 
    {
        // 1. Create a new method scope
        Map<String, Value> methodScope = new HashMap<>();
        scopeStack.push(methodScope);

        // 2. Copy instance fields to method scope
        for (Map.Entry<String, Value> fieldEntry : instance.fields.entrySet()) {
            methodScope.put(fieldEntry.getKey(), fieldEntry.getValue());
        }

        // 3. Add method parameters
        for (int i = 0; i < mdef.paramNames.size(); i++) {
            String paramName = mdef.paramNames.get(i);
            Value argVal = i < argValues.size() ? argValues.get(i) : Value.NULL;
            methodScope.put(paramName, argVal);
        }

        // 4. Visit the method body
        Value retVal = Value.VOID;
        if (mdef.body != null) {
            retVal = visit(mdef.body);
            if (retVal == null) {
                retVal = Value.VOID;
            }
        }

        // 5. Check for function return via "result"
        if (methodScope.containsKey("result")) {
            retVal = methodScope.get("result");
        }

        // 6. Merge updated fields back into the instance
        for (String key : instance.fields.keySet()) {
            if (methodScope.containsKey(key)) {
                instance.fields.put(key, methodScope.get(key));
            }
        }

        scopeStack.pop();
        return retVal;
    }

    // ============= Return Statement =============

    @Override
    public Value visitReturnStatement(delphiParser.ReturnStatementContext ctx) {
        Value exprVal = visit(ctx.expr()); 
        // result := expr
        getCurrentScope().put("result", exprVal);
        return exprVal;
    }

    // ============= Expression Overloads =============

    @Override
    public Value visitIntExpr(delphiParser.IntExprContext ctx) {
        return new Value(Integer.parseInt(ctx.INT().getText()));
    }

    @Override
    public Value visitStringExpr(delphiParser.StringExprContext ctx) {
        String raw = ctx.STRING().getText();
        String content = raw.substring(1, raw.length()-1);
        return new Value(content);
    }

    @Override
    public Value visitBoolExpr(delphiParser.BoolExprContext ctx) {
        String txt = ctx.BOOL().getText();
        return new Value(Boolean.parseBoolean(txt));
    }

    @Override
    public Value visitVarExpr(delphiParser.VarExprContext ctx) {
        String designStr = ctx.designator().getText();
        Value val = findVariable(designStr);
        if (val == null) val = Value.NULL;
        return val;
    }

    @Override
    public Value visitMulDivExpr(delphiParser.MulDivExprContext ctx) {
        Value left = visit(ctx.expr(0));
        Value right = visit(ctx.expr(1));
        String op = ctx.getChild(1).getText();

        float lf = left.asFloat();
        float rf = right.asFloat();

        if (op.equals("*")) {
            return new Value(lf * rf);
        } else {
            if (Math.abs(rf) < 1e-9) {
                throw new RuntimeException("Division by zero");
            }
            return new Value(lf / rf);
        }
    }

    @Override
    public Value visitAddSubExpr(delphiParser.AddSubExprContext ctx) {
        Value left = visit(ctx.expr(0));
        Value right = visit(ctx.expr(1));
        String op = ctx.getChild(1).getText();

        float lf = left.asFloat();
        float rf = right.asFloat();
        if (op.equals("+")) {
            // Optional bonus: constant propagation (fold constant expressions)
            return new Value(lf + rf);
        } else {
            return new Value(lf - rf);
        }
    }

    @Override
    public Value visitCompareExpr(delphiParser.CompareExprContext ctx) {
        Value left = visit(ctx.expr(0));
        Value right = visit(ctx.expr(1));
        float lf = left.asFloat();
        float rf = right.asFloat();
        String op = ctx.getChild(1).getText();

        switch (op) {
            case "=": return new Value(lf == rf);
            case "<>": return new Value(lf != rf);
            case "<": return new Value(lf < rf);
            case "<=": return new Value(lf <= rf);
            case ">": return new Value(lf > rf);
            case ">=": return new Value(lf >= rf);
        }
        throw new RuntimeException("Unknown compare operator: " + op);
    }

    @Override
    public Value visitParenExpr(delphiParser.ParenExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Value visitReadStatement(delphiParser.ReadStatementContext ctx) {
        Scanner scanner = new Scanner(System.in); // Read user input
        String varName = ctx.designator().getText();  
        
        if (findVariable(varName) == Value.NULL) {
            throw new RuntimeException("Variable not declared: " + varName);
        }
    
        int userInput = scanner.nextInt();  
        getCurrentScope().put(varName, new Value(userInput));
    
        return Value.VOID;
    }
}
