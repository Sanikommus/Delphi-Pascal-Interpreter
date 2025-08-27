import java.util.*;

// Base class for all AST nodes
abstract class ASTNode {
    public abstract String toString(int indent);
    public abstract ASTNode optimize();
    
    // Helper method to create indentation string
    protected String getIndent(int level) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < level; i++) {
            sb.append("  ");
        }
        return sb.toString();
    }
}

// AST node for integer literals
class IntLiteralNode extends ASTNode {
    private int value;
    
    public IntLiteralNode(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + value;
    }
    
    @Override
    public ASTNode optimize() {
        // Integer literals are already optimized
        return this;
    }
}

// AST node for boolean literals
class BoolLiteralNode extends ASTNode {
    private boolean value;
    
    public BoolLiteralNode(boolean value) {
        this.value = value;
    }
    
    public boolean getValue() {
        return value;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + value;
    }
    
    @Override
    public ASTNode optimize() {
        // Boolean literals are already optimized
        return this;
    }
}

// AST node for string literals
class StringLiteralNode extends ASTNode {
    private String value;
    
    public StringLiteralNode(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + "'" + value + "'";
    }
    
    @Override
    public ASTNode optimize() {
        // String literals are already optimized
        return this;
    }
}

// AST node for variables
class VariableNode extends ASTNode {
    private String name;
    
    public VariableNode(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + name;
    }
    
    @Override
    public ASTNode optimize() {
        // Variable references cannot be optimized
        return this;
    }
}

// AST node for binary operations
class BinaryOpNode extends ASTNode {
    private String operator;
    private ASTNode left;
    private ASTNode right;
    
    public BinaryOpNode(String operator, ASTNode left, ASTNode right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }
    
    public String getOperator() {
        return operator;
    }
    
    public ASTNode getLeft() {
        return left;
    }
    
    public ASTNode getRight() {
        return right;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append(operator).append("\n");
        sb.append(left.toString(indent + 1)).append("\n");
        sb.append(right.toString(indent + 1));
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // First optimize the operands
        left = left.optimize();
        right = right.optimize();
        
        // Check if both operands are constants
        if (left instanceof IntLiteralNode && right instanceof IntLiteralNode) {
            int leftValue = ((IntLiteralNode) left).getValue();
            int rightValue = ((IntLiteralNode) right).getValue();
            
            // Perform constant folding based on operator
            switch (operator) {
                case "+":
                    return new IntLiteralNode(leftValue + rightValue);
                case "-":
                    return new IntLiteralNode(leftValue - rightValue);
                case "*":
                    return new IntLiteralNode(leftValue * rightValue);
                case "/":
                    if (rightValue != 0) {
                        return new IntLiteralNode(leftValue / rightValue);
                    }
                    break;
                case "=":
                    return new BoolLiteralNode(leftValue == rightValue);
                case "<>":
                    return new BoolLiteralNode(leftValue != rightValue);
                case "<":
                    return new BoolLiteralNode(leftValue < rightValue);
                case "<=":
                    return new BoolLiteralNode(leftValue <= rightValue);
                case ">":
                    return new BoolLiteralNode(leftValue > rightValue);
                case ">=":
                    return new BoolLiteralNode(leftValue >= rightValue);
            }
        }
        
        return this;
    }
}

// AST node for assignments
class AssignmentNode extends ASTNode {
    private String variable;
    private ASTNode expression;
    
    public AssignmentNode(String variable, ASTNode expression) {
        this.variable = variable;
        this.expression = expression;
    }
    
    public String getVariable() {
        return variable;
    }
    
    public ASTNode getExpression() {
        return expression;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + variable + " := \n" + expression.toString(indent + 1);
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize the right-hand side expression
        expression = expression.optimize();
        return this;
    }
}

// AST node for compound statements
class CompoundStatementNode extends ASTNode {
    private List<ASTNode> statements;
    
    public CompoundStatementNode() {
        this.statements = new ArrayList<>();
    }
    
    public void addStatement(ASTNode statement) {
        statements.add(statement);
    }
    
    public List<ASTNode> getStatements() {
        return statements;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append("begin\n");
        
        for (int i = 0; i < statements.size(); i++) {
            sb.append(statements.get(i).toString(indent + 1));
            if (i < statements.size() - 1) {
                sb.append("\n");
            }
        }
        
        sb.append("\n").append(getIndent(indent)).append("end");
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize each statement
        for (int i = 0; i < statements.size(); i++) {
            statements.set(i, statements.get(i).optimize());
        }
        return this;
    }
}

// AST node for program units
class ProgramNode extends ASTNode {
    private String name;
    private List<ASTNode> declarations;
    private CompoundStatementNode body;
    
    public ProgramNode(String name) {
        this.name = name;
        this.declarations = new ArrayList<>();
        this.body = new CompoundStatementNode();
    }
    
    public String getName() {
        return name;
    }
    
    public void addDeclaration(ASTNode declaration) {
        declarations.add(declaration);
    }
    
    public List<ASTNode> getDeclarations() {
        return declarations;
    }
    
    public void setBody(CompoundStatementNode body) {
        this.body = body;
    }
    
    public CompoundStatementNode getBody() {
        return body;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append("program ").append(name).append(";\n");
        
        if (!declarations.isEmpty()) {
            for (int i = 0; i < declarations.size(); i++) {
                sb.append(declarations.get(i).toString(indent));
                if (i < declarations.size() - 1) {
                    sb.append("\n");
                }
            }
            sb.append("\n");
        }
        
        sb.append(body.toString(indent));
        sb.append(".");
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize declarations
        for (int i = 0; i < declarations.size(); i++) {
            declarations.set(i, declarations.get(i).optimize());
        }
        
        // Optimize body
        body = (CompoundStatementNode) body.optimize();
        
        return this;
    }
}

// AST node for variable declarations
class VarDeclarationNode extends ASTNode {
    private String name;
    private String type;
    
    public VarDeclarationNode(String name, String type) {
        this.name = name;
        this.type = type;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + "var " + name + " : " + type;
    }
    
    @Override
    public ASTNode optimize() {
        // Variable declarations cannot be optimized
        return this;
    }
}

// AST node for print statements
class PrintStatementNode extends ASTNode {
    private ASTNode expression;
    
    public PrintStatementNode(ASTNode expression) {
        this.expression = expression;
    }
    
    @Override
    public String toString(int indent) {
        return getIndent(indent) + "WriteLn(\n" + expression.toString(indent + 1) + "\n" + getIndent(indent) + ")";
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize the expression
        expression = expression.optimize();
        return this;
    }
}

// AST node for if statements
class IfStatementNode extends ASTNode {
    private ASTNode condition;
    private ASTNode thenBranch;
    private ASTNode elseBranch; // Can be null
    
    public IfStatementNode(ASTNode condition, ASTNode thenBranch, ASTNode elseBranch) {
        this.condition = condition;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append("if\n");
        sb.append(condition.toString(indent + 1)).append("\n");
        sb.append(getIndent(indent)).append("then\n");
        sb.append(thenBranch.toString(indent + 1));
        
        if (elseBranch != null) {
            sb.append("\n").append(getIndent(indent)).append("else\n");
            sb.append(elseBranch.toString(indent + 1));
        }
        
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize condition and branches
        condition = condition.optimize();
        thenBranch = thenBranch.optimize();
        if (elseBranch != null) {
            elseBranch = elseBranch.optimize();
        }
        
        // If condition is a boolean literal, we can eliminate the branch
        if (condition instanceof BoolLiteralNode) {
            boolean condValue = ((BoolLiteralNode) condition).getValue();
            if (condValue) {
                return thenBranch;
            } else if (elseBranch != null) {
                return elseBranch;
            } else {
                // If condition is false and there's no else branch, return an empty compound statement
                return new CompoundStatementNode();
            }
        }
        
        return this;
    }
}

// AST node for while statements
class WhileStatementNode extends ASTNode {
    private ASTNode condition;
    private ASTNode body;
    
    public WhileStatementNode(ASTNode condition, ASTNode body) {
        this.condition = condition;
        this.body = body;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append("while\n");
        sb.append(condition.toString(indent + 1)).append("\n");
        sb.append(getIndent(indent)).append("do\n");
        sb.append(body.toString(indent + 1));
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize condition and body
        condition = condition.optimize();
        body = body.optimize();
        
        // If condition is a boolean literal with value false, the loop never executes
        if (condition instanceof BoolLiteralNode && !((BoolLiteralNode) condition).getValue()) {
            return new CompoundStatementNode();
        }
        
        return this;
    }
}

// AST node for for statements
class ForStatementNode extends ASTNode {
    private String variable;
    private ASTNode startExpr;
    private ASTNode endExpr;
    private boolean ascending; // true for "to", false for "downto"
    private ASTNode body;
    
    public ForStatementNode(String variable, ASTNode startExpr, ASTNode endExpr, boolean ascending, ASTNode body) {
        this.variable = variable;
        this.startExpr = startExpr;
        this.endExpr = endExpr;
        this.ascending = ascending;
        this.body = body;
    }
    
    @Override
    public String toString(int indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(getIndent(indent)).append("for ").append(variable).append(" := \n");
        sb.append(startExpr.toString(indent + 1)).append("\n");
        sb.append(getIndent(indent)).append(ascending ? "to" : "downto").append("\n");
        sb.append(endExpr.toString(indent + 1)).append("\n");
        sb.append(getIndent(indent)).append("do\n");
        sb.append(body.toString(indent + 1));
        return sb.toString();
    }
    
    @Override
    public ASTNode optimize() {
        // Optimize start, end expressions and body
        startExpr = startExpr.optimize();
        endExpr = endExpr.optimize();
        body = body.optimize();
        
        // If start and end expressions are constants, we might be able to determine if the loop executes at all
        if (startExpr instanceof IntLiteralNode && endExpr instanceof IntLiteralNode) {
            int start = ((IntLiteralNode) startExpr).getValue();
            int end = ((IntLiteralNode) endExpr).getValue();
            
            // Check if loop will execute 0 times
            if ((ascending && start > end) || (!ascending && start < end)) {
                return new CompoundStatementNode();
            }
        }
        
        return this;
    }
}