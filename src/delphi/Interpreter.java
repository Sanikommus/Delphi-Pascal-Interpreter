// import java.util.HashMap;
// import java.util.Map;
// import org.antlr.v4.runtime.tree.ParseTreeWalker;

// public class Interpreter extends delphiBaseListener {
//     private Map<String, Object> variables = new HashMap<>();
//     private Map<String, Map<String, Object>> objects = new HashMap<>();
//     private Map<String, ClassDefinition> classes = new HashMap<>();
//     private String currentObjectContext = null;

//     private static class ClassDefinition {
//         Map<String, String> fields = new HashMap<>();
//         Map<String, MethodDefinition> methods = new HashMap<>();
//     }

//     private static class MethodDefinition {
//         String returnType;
//         Map<String, String> parameters = new HashMap<>();
//     }

//     @Override
//     public void enterClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         String className = ctx.ID().getText();
//         classes.put(className, new ClassDefinition());
//     }

//     @Override
//     public void enterFieldDeclaration(delphiParser.FieldDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         String fieldName = ctx.ID().getText();
//         String fieldType = ctx.typeName().getText();
//         if (className != null && classes.containsKey(className)) {
//             classes.get(className).fields.put(fieldName, fieldType);
//         }
//     }

//     @Override
//     public void enterMethodDeclaration(delphiParser.MethodDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;
        
//         String methodName = ctx.ID().getText();
//         MethodDefinition method = new MethodDefinition();
        
//         if (ctx.typeName() != null) {
//             method.returnType = ctx.typeName().getText();
//         }
        
//         if (ctx.paramList() != null) {
//             for (delphiParser.ParamContext param : ctx.paramList().param()) {
//                 method.parameters.put(param.ID().getText(), param.typeName().getText());
//             }
//         }
        
//         classes.get(className).methods.put(methodName, method);
//     }

//     // @Override
//     // public void enterAssignment(delphiParser.AssignmentContext ctx) {
//     //     String varName = ctx.ID().getText();
        
//     //     if (ctx.expr() instanceof delphiParser.CreateExprContext) {
//     //         // Handle object creation
//     //         String className = ((delphiParser.CreateExprContext) ctx.expr()).ID(0).getText();
//     //         objects.put(varName, new HashMap<>());
//     //         return;
//     //     }
        
//     //     if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//     //         // We're in a method context, store in object's fields
//     //         try {
//     //             int value = Integer.parseInt(ctx.expr().getText());
//     //             objects.get(currentObjectContext).put(varName, value);
//     //         } catch (NumberFormatException e) {
//     //             objects.get(currentObjectContext).put(varName, ctx.expr().getText());
//     //         }
//     //     } else {
//     //         // Regular variable assignment
//     //         try {
//     //             int value = Integer.parseInt(ctx.expr().getText());
//     //             variables.put(varName, value);
//     //         } catch (NumberFormatException e) {
//     //             variables.put(varName, ctx.expr().getText());
//     //         }
//     //     }
//     // }

//     @Override
//     public void enterMethodCall(delphiParser.MethodCallContext ctx) {
//         if (ctx.ID().size() < 2) return;
        
//         String objectName = ctx.ID(0).getText();
//         String methodName = ctx.ID(1).getText();
        
//         if (objects.containsKey(objectName)) {
//             Map<String, Object> objectFields = objects.get(objectName);
//             currentObjectContext = objectName;
            
//             if (methodName.equals("setX") && ctx.exprList() != null) {
//                 try {
//                     String value = ctx.exprList().expr(0).getText();
//                     objectFields.put("x", Integer.parseInt(value));
//                 } catch (NumberFormatException e) {
//                     System.err.println("Error: Invalid number format in setX");
//                 }
//             } else if (methodName.equals("getX")) {
//                 Object value = objectFields.get("x");
//                 if (value != null) {
//                     System.out.println(value);
//                 }
//             }
            
//             currentObjectContext = null;
//         }
//     }

//     private String getCurrentClassName(org.antlr.v4.runtime.ParserRuleContext ctx) {
//         while (ctx != null && !(ctx instanceof delphiParser.ClassDeclarationContext)) {
//             ctx = ctx.getParent();
//         }
//         if (ctx != null) {
//             return ((delphiParser.ClassDeclarationContext) ctx).ID().getText();
//         }
//         return null;
//     }



    
//     // Resolve expressions: variables, object fields, literals
//     private String evaluateExpression(delphiParser.ExprContext expr) {
//         String exprText = expr.getText();

//         // 1️⃣ If inside object, check object fields first (e.g. writeln(name) inside getName())
//         if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//             Map<String, Object> fields = objects.get(currentObjectContext);
//             if (fields.containsKey(exprText)) {
//                 return fields.get(exprText).toString();
//             }
//         }

//         // 2️⃣ Handle object fields (e.g., p.name)
//         if (expr instanceof delphiParser.MethodExprContext) {
//             delphiParser.MethodExprContext methodExpr = (delphiParser.MethodExprContext) expr;
//             String objectName = methodExpr.ID(0).getText();
//             String fieldName = methodExpr.ID(1).getText();
//             if (objects.containsKey(objectName) && objects.get(objectName).containsKey(fieldName)) {
//                 return objects.get(objectName).get(fieldName).toString();
//             }
//         }

//         // 3️⃣ Handle standalone variables
//         if (variables.containsKey(exprText)) {
//             return variables.get(exprText).toString();
//         }

//         // 4️⃣ Handle string literals
//         if (exprText.startsWith("\"") && exprText.endsWith("\"")) {
//             return exprText.substring(1, exprText.length() - 1);
//         }

//         // 5️⃣ Handle numeric literals
//         try {
//             Integer.parseInt(exprText);
//             return exprText;
//         } catch (NumberFormatException ignored) {}

//         return exprText; // Fallback
//     }



//     @Override
//     public void enterPrintStatement(delphiParser.PrintStatementContext ctx) {
//         String value = evaluateExpression(ctx.expr());
//         System.out.println(value);
//     }

//     // @Override
//     // public void enterAssignment(delphiParser.AssignmentContext ctx) {
//     //     String varName = ctx.ID().getText();
//     //     String value = evaluateExpression(ctx.expr());

//     //     // Store object fields if in object context
//     //     if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//     //         objects.get(currentObjectContext).put(varName, value);
//     //     } else {
//     //         variables.put(varName, value);
//     //     }
//     // }


//     @Override
//     public void enterAssignment(delphiParser.AssignmentContext ctx) {
//         String varName = ctx.ID().getText();
//         String value = evaluateExpression(ctx.expr());

//         // Handle object creation
//         if (ctx.expr() instanceof delphiParser.CreateExprContext) {
//             String className = ((delphiParser.CreateExprContext) ctx.expr()).ID(0).getText();
//             objects.put(varName, new HashMap<>());
//             return;
//         }

//         // Store in object fields if inside object context
//         if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//             objects.get(currentObjectContext).put(varName, value);
//         } else {
//             // Store as a regular variable
//             variables.put(varName, value);
//         }
//     }

    


//     public void interpret(delphiParser.ProgramContext tree) {
//         ParseTreeWalker walker = new ParseTreeWalker();
//         walker.walk(this, tree);
//     }
// }




// import java.util.HashMap;
// import java.util.Map;
// import org.antlr.v4.runtime.tree.ParseTreeWalker;

// public class Interpreter extends delphiBaseListener {
//     private Map<String, Object> variables = new HashMap<>();
//     private Map<String, Map<String, Object>> objects = new HashMap<>();
//     private Map<String, ClassDefinition> classes = new HashMap<>();
//     private String currentObjectContext = null;

//     private static class ClassDefinition {
//         Map<String, String> fields = new HashMap<>();
//         Map<String, MethodDefinition> methods = new HashMap<>();
//     }

//     private static class MethodDefinition {
//         String returnType;
//         Map<String, String> parameters = new HashMap<>();
//     }

//     @Override
//     public void enterClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         String className = ctx.ID().getText();
//         classes.put(className, new ClassDefinition());
//     }

//     @Override
//     public void enterFieldDeclaration(delphiParser.FieldDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         String fieldName = ctx.ID().getText();
//         String fieldType = ctx.typeName().getText();
//         if (className != null && classes.containsKey(className)) {
//             classes.get(className).fields.put(fieldName, fieldType);
//         }
//     }

//     @Override
//     public void enterConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;

//         MethodDefinition constructor = new MethodDefinition();
//         if (ctx.paramList() != null && ctx.paramList().param() != null) {
//             for (delphiParser.ParamContext param : ctx.paramList().param()) {
//                 constructor.parameters.put(param.ID().getText(), param.typeName().getText());
//             }
//         }
//         classes.get(className).methods.put("Create", constructor);
//     }

//     @Override
//     public void enterMethodDeclaration(delphiParser.MethodDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;
        
//         String methodName = ctx.ID().getText();
//         MethodDefinition method = new MethodDefinition();
        
//         if (ctx.typeName() != null) {
//             method.returnType = ctx.typeName().getText();
//         }
        
//         if (ctx.paramList() != null && ctx.paramList().param() != null) {
//             for (delphiParser.ParamContext param : ctx.paramList().param()) {
//                 method.parameters.put(param.ID().getText(), param.typeName().getText());
//             }
//         }
        
//         classes.get(className).methods.put(methodName, method);
//     }

    // @Override
    // public void enterAssignment(delphiParser.AssignmentContext ctx) {
    //     String varName = ctx.ID().getText();
        
    //     if (ctx.expr() instanceof delphiParser.CreateExprContext) {
    //         // Handle object creation
    //         String className = ((delphiParser.CreateExprContext) ctx.expr()).ID(0).getText();
    //         objects.put(varName, new HashMap<>());
    //         // Initialize default values for fields
    //         if (classes.containsKey(className)) {
    //             for (Map.Entry<String, String> field : classes.get(className).fields.entrySet()) {
    //                 objects.get(varName).put(field.getKey(), null);
    //             }
    //         }
    //         return;
    //     }
        
    //     if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
    //         // We're in a method context, store in object's fields
    //         String value = getExpressionValue(ctx.expr());
    //         objects.get(currentObjectContext).put(varName, value);
    //     } else {
    //         // Regular variable assignment
    //         String value = getExpressionValue(ctx.expr());
    //         variables.put(varName, value);
    //     }
    // }

//     private String getExpressionValue(delphiParser.ExprContext ctx) {
//         if (ctx instanceof delphiParser.StringExprContext) {
//             // Remove the quotes from string literals
//             return ctx.getText().replaceAll("^\"|\"$", "");
//         } else if (ctx instanceof delphiParser.IdExprContext) {
//             String id = ctx.getText();
//             if (variables.containsKey(id)) {
//                 return variables.get(id).toString();
//             }
//             return id;
//         }
//         return ctx.getText();
//     }

//     @Override
//     public void enterMethodCall(delphiParser.MethodCallContext ctx) {
//         if (ctx.ID().size() < 2) return;
        
//         String objectName = ctx.ID(0).getText();
//         String methodName = ctx.ID(1).getText();
        
//         if (objects.containsKey(objectName)) {
//             Map<String, Object> objectFields = objects.get(objectName);
//             currentObjectContext = objectName;
            
//             if (methodName.equals("setName") && ctx.exprList() != null) {
//                 String value = getExpressionValue(ctx.exprList().expr(0));
//                 objectFields.put("name", value);
//             } else if (methodName.equals("getName")) {
//                 Object value = objectFields.get("name");
//                 if (value != null) {
//                     System.out.println(value);
//                 }
//             }
            
//             currentObjectContext = null;
//         }
//     }

//     @Override
//     public void enterPrintStatement(delphiParser.PrintStatementContext ctx) {
//         String value = getExpressionValue(ctx.expr());
//         if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//             Object fieldValue = objects.get(currentObjectContext).get(value);
//             System.out.println(fieldValue != null ? fieldValue : value);
//         } else {
//             System.out.println(value);
//         }
//     }

//     private String getCurrentClassName(org.antlr.v4.runtime.ParserRuleContext ctx) {
//         while (ctx != null && !(ctx instanceof delphiParser.ClassDeclarationContext)) {
//             ctx = ctx.getParent();
//         }
//         if (ctx != null) {
//             return ((delphiParser.ClassDeclarationContext) ctx).ID().getText();
//         }
//         return null;
//     }

//     public void interpret(delphiParser.ProgramContext tree) {
//         ParseTreeWalker walker = new ParseTreeWalker();
//         walker.walk(this, tree);
//     }
// }

// import java.util.HashMap;
// import java.util.Map;
// import org.antlr.v4.runtime.tree.ParseTreeWalker;

// public class Interpreter extends delphiBaseListener {
//     private Map<String, Object> variables = new HashMap<>();
//     private Map<String, Map<String, Object>> objects = new HashMap<>();
//     private Map<String, ClassDefinition> classes = new HashMap<>();
//     private String currentObjectContext = null;

//     private static class ClassDefinition {
//         Map<String, String> fields = new HashMap<>();
//         Map<String, MethodDefinition> methods = new HashMap<>();
//     }

//     private static class MethodDefinition {
//         String returnType;
//         Map<String, String> parameters = new HashMap<>();
//     }

//     @Override
//     public void enterClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         String className = ctx.ID().getText();
//         System.out.println("DEBUG: Entering class declaration for " + className);
//         classes.put(className, new ClassDefinition());
//     }

//     @Override
//     public void enterConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;
//         System.out.println("DEBUG: Entering constructor for " + className);
//         currentObjectContext = className;
//     }

//     @Override
//     public void exitConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx) {
//         currentObjectContext = null;
//         System.out.println("DEBUG: Exiting constructor");
//     }

//     @Override
//     public void enterFieldDeclaration(delphiParser.FieldDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         String fieldName = ctx.ID().getText();
//         String fieldType = ctx.typeName().getText();
//         System.out.println("DEBUG: Declaring field " + fieldName + " of type " + fieldType + " in class " + className);
//         if (className != null && classes.containsKey(className)) {
//             classes.get(className).fields.put(fieldName, fieldType);
//         }
//     }

//     @Override
//     public void enterMethodDeclaration(delphiParser.MethodDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;

//         // Get method details from context
//         String methodName = "";
//         String returnType = null;

//         // Find method name and return type
//         for (int i = 0; i < ctx.getChildCount(); i++) {
//             if (ctx.getChild(i).getText().equals("procedure") || 
//                 ctx.getChild(i).getText().equals("function")) {
//                 if (i + 1 < ctx.getChildCount()) {
//                     methodName = ctx.getChild(i + 1).getText();
//                 }
//             }
//         }

//         System.out.println("DEBUG: Declaring method " + methodName + " in class " + className);
//         MethodDefinition method = new MethodDefinition();
//         method.returnType = returnType;
//         classes.get(className).methods.put(methodName, method);
//     }

//     @Override
//     public void enterObjectCreation(delphiParser.ObjectCreationContext ctx) {
//         String varName = ctx.ID(0).getText();
//         String className = ctx.ID(1).getText();
//         System.out.println("DEBUG: Creating object of type " + className + " assigned to " + varName);
        
//         objects.put(varName, new HashMap<>());
//         if (classes.containsKey(className)) {
//             for (Map.Entry<String, String> field : classes.get(className).fields.entrySet()) {
//                 objects.get(varName).put(field.getKey(), null);
//             }
//         }
//     }

//     @Override
//     public void enterAssignment(delphiParser.AssignmentContext ctx) {
//         String designator = ctx.designator().getText();
//         String value = evaluateExpression(ctx.expr());
//         System.out.println("DEBUG: Assignment: " + designator + " := " + value);
        
//         if (designator.contains(".")) {
//             String[] parts = designator.split("\\.");
//             String objectName = parts[0];
//             String fieldName = parts[1];
//             if (objects.containsKey(objectName)) {
//                 objects.get(objectName).put(fieldName, value);
//             }
//         } else if (currentObjectContext != null) {
//             for (Map.Entry<String, Map<String, Object>> entry : objects.entrySet()) {
//                 Map<String, Object> fields = entry.getValue();
//                 if (fields.containsKey(designator)) {
//                     fields.put(designator, value);
//                     System.out.println("DEBUG: Updated field " + designator + " in object " + entry.getKey());
//                     return;
//                 }
//             }
//             variables.put(designator, value);
//         } else {
//             variables.put(designator, value);
//         }
//     }

//     @Override
//     public void enterMethodCall(delphiParser.MethodCallContext ctx) {
//         String designator = ctx.designator().getText();
//         System.out.println("DEBUG: Processing method call: " + designator);
        
//         if (!designator.contains(".")) {
//             System.out.println("DEBUG: Not an object method call");
//             return;
//         }
        
//         String[] parts = designator.split("\\.");
//         String objectName = parts[0];
//         String methodName = parts[1];
        
//         if (!objects.containsKey(objectName)) {
//             System.out.println("DEBUG: Object not found: " + objectName);
//             return;
//         }
        
//         Map<String, Object> objectFields = objects.get(objectName);
//         currentObjectContext = objectName;
        
//         try {
//             if (methodName.equals("setX") && ctx.exprList() != null) {
//                 int value = Integer.parseInt(evaluateExpression(ctx.exprList().expr(0)));
//                 System.out.println("DEBUG: Setting x to: " + value);
//                 objectFields.put("x", value);
//             }
//             else if (methodName.equals("setName") && ctx.exprList() != null) {
//                 String value = evaluateExpression(ctx.exprList().expr(0));
//                 System.out.println("DEBUG: Setting name to: " + value);
//                 objectFields.put("name", value);
//             }
//             else if (methodName.equals("getName")) {
//                 String value = String.valueOf(objectFields.get("name"));
//                 System.out.println("DEBUG: Getting name value: " + value);
//                 System.out.println(value);
//             }
//             else if (methodName.equals("getX")) {
//                 Object value = objectFields.get("x");
//                 System.out.println("DEBUG: Getting x value: " + value);
//                 System.out.println(value);
//             }
//         } catch (Exception e) {
//             System.out.println("DEBUG: Error in method execution: " + e.getMessage());
//         } finally {
//             currentObjectContext = null;
//         }
//     }

//     @Override
//     public void enterPrintStatement(delphiParser.PrintStatementContext ctx) {
//         System.out.println("DEBUG: Processing print statement for: " + ctx.expr().getText());
//         String value = evaluateMethodOrExpression(ctx.expr());
//         if (value != null) {
//             System.out.println(value);
//         }
//     }

//     private String evaluateMethodOrExpression(delphiParser.ExprContext ctx) {
//         String exprText = ctx.getText();
//         System.out.println("DEBUG: Evaluating method or expression: " + exprText);

//         if (exprText.contains(".")) {
//             String[] parts = exprText.split("\\.");
//             String objectName = parts[0];
//             String methodName = parts[1];

//             if (objects.containsKey(objectName)) {
//                 Map<String, Object> objectFields = objects.get(objectName);
//                 currentObjectContext = objectName;

//                 try {
//                     if (methodName.equals("getX")) {
//                         Object value = objectFields.get("x");
//                         System.out.println("DEBUG: Retrieved x value: " + value);
//                         return value != null ? value.toString() : null;
//                     } else if (methodName.equals("getName")) {
//                         Object value = objectFields.get("name");
//                         System.out.println("DEBUG: Retrieved name value: " + value);
//                         return value != null ? value.toString() : null;
//                     }
//                 } finally {
//                     currentObjectContext = null;
//                 }
//             }
//         }

//         return evaluateExpression(ctx);
//     }

//     private String evaluateExpression(delphiParser.ExprContext ctx) {
//         if (ctx instanceof delphiParser.StringExprContext) {
//             return ctx.getText().replaceAll("^'|'$", "");
//         } else if (ctx instanceof delphiParser.IntExprContext) {
//             return ctx.getText();
//         } else if (ctx instanceof delphiParser.VarExprContext) {
//             String varName = ctx.getText();
            
//             if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//                 Map<String, Object> fields = objects.get(currentObjectContext);
//                 if (fields.containsKey(varName)) {
//                     return String.valueOf(fields.get(varName));
//                 }
//             }
            
//             return variables.getOrDefault(varName, varName).toString();
//         }
        
//         return ctx.getText();
//     }

//     private String getCurrentClassName(org.antlr.v4.runtime.ParserRuleContext ctx) {
//         while (ctx != null && !(ctx instanceof delphiParser.ClassDeclarationContext)) {
//             ctx = ctx.getParent();
//         }
//         if (ctx != null) {
//             return ((delphiParser.ClassDeclarationContext) ctx).ID().getText();
//         }
//         return null;
//     }

//     public void interpret(delphiParser.ProgramContext tree) {
//         System.out.println("DEBUG: Starting interpretation");
//         ParseTreeWalker walker = new ParseTreeWalker();
//         walker.walk(this, tree);
//         System.out.println("DEBUG: Finished interpretation");
//     }
// }



/////////////////////////////////

// import java.util.HashMap;
// import java.util.Map;
// import org.antlr.v4.runtime.tree.ParseTreeWalker;

// public class Interpreter extends delphiBaseListener {
//     private Map<String, Object> variables = new HashMap<>();
//     private Map<String, Map<String, Object>> objects = new HashMap<>();
//     private Map<String, ClassDefinition> classes = new HashMap<>();
//     private String currentObjectContext = null;
//     private String lastCreatedObject = null;  // Track the most recently created object
//     private String currentClassName = null; 

//     private static class ClassDefinition {
//         Map<String, String> fields = new HashMap<>();
//         Map<String, MethodDefinition> methods = new HashMap<>();
//     }

//     private static class MethodDefinition {
//         String returnType;
//         Map<String, String> parameters = new HashMap<>();
//     }

//     @Override
//     public void enterClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         String className = ctx.ID().getText();
//         System.out.println("DEBUG: Declaring class: " + className);
//         classes.put(className, new ClassDefinition());
//         currentClassName = className; 
//     }

//     @Override
//     public void exitClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         currentClassName = null;  
//     }

//     @Override
//     public void enterMethodDeclaration(delphiParser.MethodDeclarationContext ctx) {
//         String className = getCurrentClassName(ctx);
//         if (className == null) return;

//         MethodDefinition method = new MethodDefinition();
//         String methodName = "";
        
//         // Find method name and type by examining children
//         for (int i = 0; i < ctx.getChildCount(); i++) {
//             String text = ctx.getChild(i).getText();
//             // Check for procedure or function keyword
//             if (text.equals("procedure") || text.equals("function")) {
//                 if (i + 1 < ctx.getChildCount()) {
//                     methodName = ctx.getChild(i + 1).getText();
//                     System.out.println("DEBUG: Found method name: " + methodName);
//                 }
//             }
//             // Check for return type (comes after ':')
//             if (text.equals(":") && i + 1 < ctx.getChildCount()) {
//                 method.returnType = ctx.getChild(i + 1).getText();
//                 System.out.println("DEBUG: Found return type: " + method.returnType);
//             }
//         }

//         if (!methodName.isEmpty()) {
//             System.out.println("DEBUG: Declaring method: " + methodName + " in class: " + className);
//             classes.get(className).methods.put(methodName, method);
//         }
//     }


//     @Override
//     public void enterFieldDeclaration(delphiParser.FieldDeclarationContext ctx) {
//         // String className = getCurrentClassName(ctx);
//         String fieldName = ctx.ID().getText();
//         String fieldType = ctx.typeName().getText();
//         System.out.println("DEBUG: Declaring field: " + fieldName + " in class: " + currentClassName);
//         if (currentClassName != null) {
//             classes.get(currentClassName).fields.put(fieldName, fieldType);
//         }
//     }

//     @Override
//     public void enterBlock(delphiParser.BlockContext ctx) {
//         System.out.println("DEBUG: Entering block, current context: " + currentObjectContext);
//     }

//     @Override
//     public void exitBlock(delphiParser.BlockContext ctx) {
//         // Only clear context if we're not in a constructor
//         org.antlr.v4.runtime.ParserRuleContext parent = ctx.getParent();
//         if (!(parent instanceof delphiParser.ConstructorDeclarationContext)) {
//             System.out.println("DEBUG: Exiting non-constructor block, clearing context");
//             currentObjectContext = null;
//         } else {
//             System.out.println("DEBUG: Exiting constructor block, preserving context");
//         }
//     }

    

//     @Override
//     public void enterMethodCall(delphiParser.MethodCallContext ctx) {
//         String designator = ctx.designator().getText();
//         System.out.println("DEBUG: Method call: " + designator);
        
//         String[] parts = designator.split("\\.");
//         if (parts.length != 2) return;
        
//         String objectName = parts[0];
//         String methodName = parts[1];
        
//         Map<String, Object> objectFields = objects.get(objectName);
//         if (objectFields == null) return;
        
//         currentObjectContext = objectName;
//         try {
//             if (methodName.equals("setName") && ctx.exprList() != null) {
//                 String value = evaluateExpression(ctx.exprList().expr(0));
//                 System.out.println("DEBUG: setName(" + value + ")");
//                 objectFields.put("name", value);
//             }
//             else if (methodName.equals("getName")) {
//                 Object value = objectFields.get("name");
//                 System.out.println("DEBUG: getName() = " + value);
//                 if (value != null) {
//                     System.out.println(value);
//                 }
//             }
//         } finally {
//             currentObjectContext = null;
//         }
//     }

//     @Override
//     public void enterPrintStatement(delphiParser.PrintStatementContext ctx) {
//         System.out.println("DEBUG: Processing print statement");
//         String exprText = ctx.expr().getText();
        
//         if (exprText.contains(".")) {
//             // Handle method calls in print statements
//             String[] parts = exprText.split("\\.");
//             String objectName = parts[0];
//             String methodName = parts[1];
            
//             if (objects.containsKey(objectName)) {
//                 Map<String, Object> objectFields = objects.get(objectName);
//                 Object value = null;
                
//                 if (methodName.equals("getX")) {
//                     value = objectFields.get("x");
//                 } else if (methodName.equals("getName")) {
//                     value = objectFields.get("name");
//                 }
                
//                 if (value != null) {
//                     System.out.println(value);
//                     return;
//                 }
//             }
//         }
        
//         // Regular expression
//         String value = evaluateExpression(ctx.expr());
//         System.out.println(value);
//     }

//     // private String evaluateExpression(delphiParser.ExprContext ctx) {
//     //     if (ctx instanceof delphiParser.StringExprContext) {
//     //         return ctx.getText().replaceAll("^'|'$", "");
//     //     } else if (ctx instanceof delphiParser.IntExprContext) {
//     //         return ctx.getText();
//     //     } else if (ctx instanceof delphiParser.VarExprContext) {
//     //         String varName = ctx.getText();
            
//     //         if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//     //             Map<String, Object> fields = objects.get(currentObjectContext);
//     //             if (fields.containsKey(varName)) {
//     //                 return String.valueOf(fields.get(varName));
//     //             }
//     //         }
            
//     //         return variables.getOrDefault(varName, varName).toString();
//     //     }
        
//     //     return ctx.getText();
//     // }

//     private String evaluateExpression(delphiParser.ExprContext ctx) {
//         if (ctx instanceof delphiParser.StringExprContext) {
//             return ctx.getText().replaceAll("^'|'$", "");
//         }
//         return ctx.getText();
//     }

//     private String getCurrentClassName(org.antlr.v4.runtime.ParserRuleContext ctx) {
//         while (ctx != null && !(ctx instanceof delphiParser.ClassDeclarationContext)) {
//             ctx = ctx.getParent();
//         }
//         if (ctx != null) {
//             return ((delphiParser.ClassDeclarationContext) ctx).ID().getText();
//         }
//         return null;
//     }
//     // @Override
//     // public void enterAssignment(delphiParser.AssignmentContext ctx) {
//     //     String varName = ctx.designator().getText();
//     //     String value = evaluateExpression(ctx.expr());
//     //     System.out.println("DEBUG: Assignment: " + varName + " := " + value);
//     //     System.out.println("DEBUG: Current context: " + currentObjectContext);
//     //     System.out.println("DEBUG: Last created object: " + lastCreatedObject);
        
//     //     // Case 1: Direct object field access (obj.field)
//     //     if (varName.contains(".")) {
//     //         String[] parts = varName.split("\\.");
//     //         String objectName = parts[0];
//     //         String fieldName = parts[1];
//     //         if (objects.containsKey(objectName)) {
//     //             System.out.println("DEBUG: Setting field " + fieldName + " in object " + objectName);
//     //             objects.get(objectName).put(fieldName, value);
//     //         }
//     //     }
//     //     // Case 2: Constructor or method context
//     //     else if (currentObjectContext != null) {
//     //         String targetObject = lastCreatedObject != null ? lastCreatedObject : currentObjectContext;
//     //         if (objects.containsKey(targetObject)) {
//     //             Map<String, Object> fields = objects.get(targetObject);
//     //             if (classes.containsKey(currentObjectContext)) {
//     //                 // Check if this is a field of the class
//     //                 ClassDefinition classDef = classes.get(currentObjectContext);
//     //                 if (classDef.fields.containsKey(varName)) {
//     //                     System.out.println("DEBUG: Setting field " + varName + " in object " + targetObject);
//     //                     fields.put(varName, value);
//     //                     return;
//     //                 }
//     //             }
//     //         }
//     //         System.out.println("DEBUG: Field not found in class, treating as local variable");
//     //         variables.put(varName, value);
//     //     }
//     //     // Case 3: Regular variable assignment
//     //     else {
//     //         System.out.println("DEBUG: Setting regular variable");
//     //         variables.put(varName, value);
//     //     }
//     // }
//     @Override
//     public void enterAssignment(delphiParser.AssignmentContext ctx) {
//         String varName = ctx.designator().getText();
//         String value = evaluateExpression(ctx.expr());
//         System.out.println("DEBUG: Assignment: " + varName + " := " + value + " (context=" + currentObjectContext + ")");

//         if (currentObjectContext != null && objects.containsKey(currentObjectContext)) {
//             Map<String, Object> objectFields = objects.get(currentObjectContext);
//             if (objectFields.containsKey(varName)) {
//                 System.out.println("DEBUG: Setting field in object: " + currentObjectContext);
//                 objectFields.put(varName, value);
//                 return;
//             }
//         }
        
//         if (varName.contains(".")) {
//             String[] parts = varName.split("\\.");
//             String objectName = parts[0];
//             String fieldName = parts[1];
//             if (objects.containsKey(objectName)) {
//                 objects.get(objectName).put(fieldName, value);
//             }
//         } else {
//             variables.put(varName, value);
//         }
//     }

//     @Override
//     public void enterConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx) {
//         System.out.println("DEBUG: Entering constructor, context=" + currentObjectContext + ", last created=" + lastCreatedObject);
//         if (lastCreatedObject != null) {
//             currentObjectContext = lastCreatedObject;
//         }
//     }

//     @Override
//     public void exitConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx) {
//         System.out.println("DEBUG: Exiting constructor for: " + currentObjectContext);
//         currentObjectContext = null;
//     }

//     @Override
//     public void enterObjectCreation(delphiParser.ObjectCreationContext ctx) {
//         String varName = ctx.ID(0).getText();
//         String className = ctx.ID(1).getText();
//         System.out.println("DEBUG: Creating object: " + varName + " of type " + className);
        
//         Map<String, Object> newObject = new HashMap<>();
//         objects.put(varName, newObject);
        
//         // Initialize fields from class definition
//         if (classes.containsKey(className)) {
//             for (Map.Entry<String, String> field : classes.get(className).fields.entrySet()) {
//                 newObject.put(field.getKey(), null);
//             }
//         }
//         lastCreatedObject = varName;
//         currentObjectContext = varName;
//     }

//     public void interpret(delphiParser.ProgramContext tree) {
//         System.out.println("DEBUG: Starting interpretation");
//         ParseTreeWalker walker = new ParseTreeWalker();
//         walker.walk(this, tree);
//         System.out.println("DEBUG: Finished interpretation");
//     }
// }


////////////////////////////////////



// import org.antlr.v4.runtime.tree.ParseTree;
// import java.util.*;

// public class Interpreter extends delphiBaseVisitor<Object> {
//     private final Map<String, Object> globalScope = new HashMap<>();
//     private final Stack<Map<String, Object>> scopeStack = new Stack<>();
//     private final Map<String, ClassDefinition> classes = new HashMap<>();
//     private String currentClassName = null;
//     private String currentObjectContext = null;

//         // Initialize the interpreter
//         public Interpreter() {
//             // Initialize global scope
//             scopeStack.push(globalScope);
//         }
    
    
//     // Class definition to store class structure
//     private static class ClassDefinition {
//         String name;
//         ClassDefinition parent;
//         Map<String, FieldDefinition> fields = new HashMap<>();
//         Map<String, MethodDefinition> methods = new HashMap<>();
//         boolean hasConstructor = false;
//         boolean hasDestructor = false;
        
//         public ClassDefinition(String name) {
//             this.name = name;
//         }
//     }
    
//     // Field definition to store field information
//     private static class FieldDefinition {
//         String name;
//         String type;
//         boolean isPrivate;
        
//         public FieldDefinition(String name, String type, boolean isPrivate) {
//             this.name = name;
//             this.type = type;
//             this.isPrivate = isPrivate;
//         }
//     }
    
//     // Method definition to store method information
//     private static class MethodDefinition {
//         String name;
//         String returnType;
//         List<String> paramNames = new ArrayList<>();
//         List<String> paramTypes = new ArrayList<>();
//         ParseTree body;
//         boolean isPrivate;
        
//         public MethodDefinition(String name, String returnType, boolean isPrivate) {
//             this.name = name;
//             this.returnType = returnType;
//             this.isPrivate = isPrivate;
//         }
//     }
    
//     // Object instance to store object state
//     private static class ObjectInstance {
//         ClassDefinition classDefinition;
//         Map<String, Object> fields = new HashMap<>();
        
//         public ObjectInstance(ClassDefinition classDefinition) {
//             this.classDefinition = classDefinition;
//         }
//     }

//     public void interpret(ParseTree tree) {
//         scopeStack.push(globalScope);
//         visit(tree);
//     }

//     @Override
//     public Object visitProgram(delphiParser.ProgramContext ctx) {
//         System.out.println("Interpreting program...");
//         return visit(ctx.programUnit());
//     }

//     @Override
//     public Object visitProgramUnit(delphiParser.ProgramUnitContext ctx) {
//         // Process uses clause if present
//         if (ctx.usesClause() != null) {
//             visit(ctx.usesClause());
//         }
        
//         // Process declarations
//         visit(ctx.declarations());
        
//         // Execute main program block
//         return visit(ctx.compoundStatement());
//     }

//     @Override
//     public Object visitClassDeclaration(delphiParser.ClassDeclarationContext ctx) {
//         String className = ctx.ID().getText();
//         System.out.println("Processing class: " + className);
//         currentClassName = className;
        
//         ClassDefinition classDefinition = new ClassDefinition(className);
        
//         // Handle inheritance
//         if (ctx.inheritance() != null) {
//             String parentClassName = ctx.inheritance().ID().getText();
//             ClassDefinition parentClass = classes.get(parentClassName);
//             if (parentClass == null) {
//                 throw new RuntimeException("Parent class not found: " + parentClassName);
//             }
//             classDefinition.parent = parentClass;
//         }
        
//         // Process class body
//         if (ctx.classBody() != null) {
//             processSectionList(classDefinition, ctx.classBody().sectionList());
//         }
        
//         classes.put(className, classDefinition);
//         currentClassName = null;
//         return null;
//     }

//     private void processSectionList(ClassDefinition classDefinition, 
//                                   delphiParser.SectionListContext ctx) {
//         for (int i = 0; i < ctx.getChildCount(); i++) {
//             ParseTree child = ctx.getChild(i);
//             if (child instanceof delphiParser.PublicSectionContext) {
//                 processSection(classDefinition, (delphiParser.PublicSectionContext)child, false);
//             } else if (child instanceof delphiParser.PrivateSectionContext) {
//                 processSection(classDefinition, (delphiParser.PrivateSectionContext)child, true);
//             }
//         }
//     }

//     private void processSection(ClassDefinition classDefinition, 
//                               ParseTree section,
//                               boolean isPrivate) {
//         for (int i = 0; i < section.getChildCount(); i++) {
//             ParseTree child = section.getChild(i);
//             if (child instanceof delphiParser.FieldDeclarationContext) {
//                 processFieldDeclaration(classDefinition, 
//                                       (delphiParser.FieldDeclarationContext)child, 
//                                       isPrivate);
//             } else if (child instanceof delphiParser.MethodDeclarationContext) {
//                 processMethodDeclaration(classDefinition, 
//                                        (delphiParser.MethodDeclarationContext)child, 
//                                        isPrivate);
//             } else if (child instanceof delphiParser.ConstructorDeclarationContext) {
//                 processConstructorDeclaration(classDefinition, 
//                                             (delphiParser.ConstructorDeclarationContext)child, 
//                                             isPrivate);
//             } else if (child instanceof delphiParser.DestructorDeclarationContext) {
//                 processDestructorDeclaration(classDefinition, 
//                                            (delphiParser.DestructorDeclarationContext)child, 
//                                            isPrivate);
//             }
//         }
//     }

//     private void processFieldDeclaration(ClassDefinition classDefinition,
//     delphiParser.FieldDeclarationContext ctx,
//     boolean isPrivate) {
//     String fieldName = ctx.ID().getText();
//     String fieldType = ctx.typeName().getText();
//     classDefinition.fields.put(fieldName, 
//     new FieldDefinition(fieldName, fieldType, isPrivate));
//     }
    

//     private void processClassSection(ClassDefinition classDefinition, 
//                                    delphiParser.ClassMembersContext ctx,
//                                    boolean isPrivate) {
//         if (ctx.fieldDeclaration() != null) {
//             for (delphiParser.FieldDeclarationContext field : ctx.fieldDeclaration()) {
//                 String fieldName = field.ID().getText();
//                 String fieldType = field.typeName().getText();
//                 classDefinition.fields.put(fieldName, 
//                     new FieldDefinition(fieldName, fieldType, isPrivate));
//             }
//         }
        
//         if (ctx.methodDeclaration() != null) {
//             for (delphiParser.MethodDeclarationContext method : ctx.methodDeclaration()) {
//                 processMethodDeclaration(classDefinition, method, isPrivate);
//             }
//         }
        
//         if (ctx.constructorDeclaration() != null) {
//             for (delphiParser.ConstructorDeclarationContext constructor : 
//                  ctx.constructorDeclaration()) {
//                 processConstructorDeclaration(classDefinition, constructor, isPrivate);
//             }
//         }
        
//         if (ctx.destructorDeclaration() != null) {
//             for (delphiParser.DestructorDeclarationContext destructor : 
//                  ctx.destructorDeclaration()) {
//                 processDestructorDeclaration(classDefinition, destructor, isPrivate);
//             }
//         }
//     }
//     public void executeConstructor(MethodDefinition constructor, Map<String, Object> constructorScope) {
//         System.out.println("DEBUG: Entering constructor scope with scope contents: " + constructorScope);
//         scopeStack.push(constructorScope);
//         if (constructor != null && constructor.body != null) {
//             visit(constructor.body);
//             System.out.println("DEBUG: Constructor scope after execution: " + constructorScope);
//             ObjectInstance currentInstance = (ObjectInstance) globalScope.get(currentObjectContext);
//             if (currentInstance != null) {
//                 currentInstance.fields.putAll(constructorScope);
//                 System.out.println("DEBUG: Updated instance fields: " + currentInstance.fields);
//             }
//         }
//         scopeStack.pop();
//         System.out.println("DEBUG: Exiting constructor scope with final scope: " + constructorScope);
//     }
    

//     @Override
// public Object visitObjectCreation(delphiParser.ObjectCreationContext ctx) {
//     String varName = ctx.ID(0).getText();
//     String className = ctx.ID(1).getText();
//     System.out.println("\nDEBUG: Starting object creation for " + varName);

//     ClassDefinition classDefinition = classes.get(className);
//     if (classDefinition == null) {
//         throw new RuntimeException("Class not found: " + className);
//     }

//     ObjectInstance object = new ObjectInstance(classDefinition);
//     globalScope.put(varName, object);
//     System.out.println("DEBUG: Initial object fields: " + object.fields);

//     Map<String, Object> constructorScope = new HashMap<>(object.fields);
//     System.out.println("DEBUG: Initial constructor scope: " + constructorScope);

//     MethodDefinition constructor = classDefinition.methods.get("Create");
//     if (constructor != null) {
//         executeConstructor(constructor, constructorScope);
//         object.fields.putAll(constructorScope);
//         System.out.println("DEBUG: Object fields after constructor execution: " + object.fields);
//     }

//     System.out.println("DEBUG: Final object fields: " + object.fields);
//     return object;
// }


//     private Map<String, Object> getCurrentScope() {
//         if (scopeStack.isEmpty()) {
//             scopeStack.push(globalScope);
//         }
//         Map<String, Object> currentScope = scopeStack.peek();
//         System.out.println("DEBUG: Current scope retrieved: " + currentScope);
//         return scopeStack.peek();
//     }

//     @Override
// public Object visitVarExpr(delphiParser.VarExprContext ctx) {
//     String varName = ctx.designator().getText();
//     System.out.println("\nDEBUG: *** Looking up variable: " + varName + " ***");
//     System.out.println("DEBUG: Current scope contents: " + getCurrentScope());
//     System.out.println("DEBUG: Current object context: " + currentObjectContext);
    
//     // Check local scope (includes constructor params)
//     Object localValue = getCurrentScope().get(varName);
//     if (localValue != null) {
//         System.out.println("DEBUG: Found in local scope: " + varName + " = " + localValue);
//         return localValue;
//     }
    
//     // Check if it's a field in current context
//     if (currentObjectContext != null) {
//         Object obj = globalScope.get(currentObjectContext);
//         if (obj instanceof ObjectInstance) {
//             ObjectInstance instance = (ObjectInstance) obj;
//             if (instance.fields.containsKey(varName)) {
//                 Object value = instance.fields.get(varName);
//                 System.out.println("DEBUG: Found in instance fields: " + varName + " = " + value);
//                 return value;
//             }
//         }
//     }
    
//     System.out.println("DEBUG: Variable not found: " + varName);
//     return null;
// }


// @Override
// public Object visitAssignment(delphiParser.AssignmentContext ctx) {
//     String target = ctx.designator().getText();
//     Object value = visit(ctx.expr());
//     System.out.println("\nDEBUG: *** Processing assignment: " + target + " := " + value + " ***");
//     System.out.println("DEBUG: Current scope: " + getCurrentScope());
//     System.out.println("DEBUG: Current object context: " + currentObjectContext);
    
//     if (currentObjectContext != null) {
//         Object obj = globalScope.get(currentObjectContext);
//         if (obj instanceof ObjectInstance) {
//             ObjectInstance instance = (ObjectInstance) obj;
//             if (instance.fields.containsKey(target)) {
//                 instance.fields.put(target, value);
//                 System.out.println("DEBUG: Assigned to instance field: " + target + " = " + value);
//                 return null;
//             }
//         }
//     }
    
//     getCurrentScope().put(target, value);
//     System.out.println("DEBUG: Assigned to local variable: " + target + " = " + value);
//     return null;
// }


    

//     // @Override
//     // public Object visitAssignment(delphiParser.AssignmentContext ctx) {
//     //     String target = ctx.designator().getText();
//     //     Object value = visit(ctx.expr());
//     //     System.out.println("DEBUG: Assignment - Target: " + target + ", Value: " + value);
        
//     //     if (target.contains(".")) {
//     //         String[] parts = target.split("\\.");
//     //         String objectName = parts[0];
//     //         String fieldName = parts[1];
            
//     //         Object obj;
//     //         if (objectName.equals("self") && currentObjectContext != null) {
//     //             obj = getCurrentScope().get(currentObjectContext);
//     //         } else {
//     //             obj = getCurrentScope().get(objectName);
//     //         }
            
//     //         if (!(obj instanceof ObjectInstance)) {
//     //             throw new RuntimeException("Invalid field access on non-object: " + objectName);
//     //         }
            
//     //         ((ObjectInstance) obj).fields.put(fieldName, value);
//     //         System.out.println("DEBUG: Set field " + fieldName + " of object " + objectName + " to " + value);
//     //     } else if (currentObjectContext != null) {
//     //         // We're in a method/constructor context
//     //         Object obj = getCurrentScope().get(currentObjectContext);
//     //         if (obj instanceof ObjectInstance) {
//     //             ObjectInstance instance = (ObjectInstance) obj;
//     //             if (instance.fields.containsKey(target)) {
//     //                 // This is a field assignment
//     //                 instance.fields.put(target, value);
//     //                 getCurrentScope().put(target, value); // Update current scope too
//     //                 System.out.println("DEBUG: Set instance field " + target + " to " + value);
//     //                 return null;
//     //             }
//     //         }
//     //         // Local variable assignment
//     //         getCurrentScope().put(target, value);
//     //         System.out.println("DEBUG: Set local variable " + target + " to " + value);
//     //     } else {
//     //         // Global scope assignment
//     //         getCurrentScope().put(target, value);
//     //         System.out.println("DEBUG: Set global variable " + target + " to " + value);
//     //     }
        
//     //     return null;
//     // }

//     @Override
//     public Object visitMethodCall(delphiParser.MethodCallContext ctx) {
//         String designator = ctx.designator().getText();
//         String[] parts = designator.split("\\.");
//         System.out.println("DEBUG: Method call: " + designator);
        
//         String objectName = parts[0];
//         String methodName = parts[1].split("\\(")[0];
        
//         Object obj = getCurrentScope().get(objectName);
//         if (!(obj instanceof ObjectInstance)) {
//             throw new RuntimeException("Invalid method call on non-object");
//         }
        
//         ObjectInstance instance = (ObjectInstance) obj;
//         MethodDefinition method = instance.classDefinition.methods.get(methodName);
        
//         if (method == null) {
//             throw new RuntimeException("Method not found: " + methodName);
//         }
        
//         System.out.println("DEBUG: Executing method " + methodName + " on object " + objectName);
//         System.out.println("DEBUG: Current instance fields: " + instance.fields);
        
//         Map<String, Object> methodScope = new HashMap<>();
//         // Copy instance fields to method scope
//         methodScope.putAll(instance.fields);
        
//         String previousContext = currentObjectContext;
//         currentObjectContext = objectName;
//         scopeStack.push(methodScope);
        
//         Object result = visit(method.body);
        
//         // Copy back any modified fields
//         for (String fieldName : instance.fields.keySet()) {
//             if (methodScope.containsKey(fieldName)) {
//                 instance.fields.put(fieldName, methodScope.get(fieldName));
//             }
//         }
        
//         System.out.println("DEBUG: Method " + methodName + " returned: " + result);
//         System.out.println("DEBUG: Updated instance fields: " + instance.fields);
        
//         scopeStack.pop();
//         currentObjectContext = previousContext;
        
//         return result;
//     }

//     @Override
//     public Object visitPrintStatement(delphiParser.PrintStatementContext ctx) {
//         Object value = visit(ctx.expr());
//         if (value != null) {
//             System.out.println(value);
//         } else {
//             System.out.println("--null");
//         }
//         return null;
//     }


//     // Helper methods
//     private void processMethodDeclaration(ClassDefinition classDefinition, 
//                                         delphiParser.MethodDeclarationContext ctx,
//                                         boolean isPrivate) {
//         String methodName;
//         String returnType;
//         ParseTree body;
//         delphiParser.ParamListContext params;
        
//         if (ctx.procedureDeclaration() != null) {
//             methodName = ctx.procedureDeclaration().ID().getText();
//             returnType = "void";
//             body = ctx.procedureDeclaration().block();
//             params = ctx.procedureDeclaration().paramList();
//         } else {
//             methodName = ctx.functionDeclaration().ID().getText();
//             returnType = ctx.functionDeclaration().typeName().getText();
//             body = ctx.functionDeclaration().block();
//             params = ctx.functionDeclaration().paramList();
//         }
        
//         MethodDefinition method = new MethodDefinition(methodName, returnType, isPrivate);
//         method.body = body;
        
//         if (params != null) {
//             for (delphiParser.ParamContext param : params.param()) {
//                 method.paramNames.add(param.ID().getText());
//                 method.paramTypes.add(param.typeName().getText());
//             }
//         }
        
//         classDefinition.methods.put(methodName, method);
//     }

//     private void processConstructorDeclaration(ClassDefinition classDefinition,
//                                              delphiParser.ConstructorDeclarationContext ctx,
//                                              boolean isPrivate) {
//         MethodDefinition constructor = new MethodDefinition("Create", "void", isPrivate);
//         constructor.body = ctx.block();
        
//         if (ctx.paramList() != null) {
//             for (delphiParser.ParamContext param : ctx.paramList().param()) {
//                 constructor.paramNames.add(param.ID().getText());
//                 constructor.paramTypes.add(param.typeName().getText());
//             }
//         }
        
//         classDefinition.methods.put("Create", constructor);
//         classDefinition.hasConstructor = true;
//     }

//     private void processDestructorDeclaration(ClassDefinition classDefinition,
//                                             delphiParser.DestructorDeclarationContext ctx,
//                                             boolean isPrivate) {
//         MethodDefinition destructor = new MethodDefinition("Destroy", "void", isPrivate);
//         destructor.body = ctx.block();
//         classDefinition.methods.put("Destroy", destructor);
//         classDefinition.hasDestructor = true;
//     }

//     @Override
//     public Object visitBlock(delphiParser.BlockContext ctx) {
//         // Create new scope for block
//         Map<String, Object> blockScope = new HashMap<>();
//         scopeStack.push(blockScope);
        
//         Object result = visitChildren(ctx);
        
//         scopeStack.pop();
//         return result;
//     }
    

//     private MethodDefinition findMethodInHierarchy(ClassDefinition classDefinition, 
//                                                  String methodName) {
//         ClassDefinition current = classDefinition;
//         while (current != null) {
//             MethodDefinition method = current.methods.get(methodName);
//             if (method != null) {
//                 return method;
//             }
//             current = current.parent;
//         }
//         return null;
//     }

//     private FieldDefinition findFieldInHierarchy(ClassDefinition classDefinition, 
//                                                String fieldName) {
//         ClassDefinition current = classDefinition;
//         while (current != null) {
//             FieldDefinition field = current.fields.get(fieldName);
//             if (field != null) {
//                 return field;
//             }
//             current = current.parent;
//         }
//         return null;
//     }

//     // Replace the visitExpr method with these specific visit methods:

//     @Override
//     public Object visitIntExpr(delphiParser.IntExprContext ctx) {
//         return Integer.parseInt(ctx.INT().getText());
//     }

//     @Override
//     public Object visitStringExpr(delphiParser.StringExprContext ctx) {
//         String text = ctx.STRING().getText();
//         return text.substring(1, text.length() - 1);  // Remove quotes
//     }

//     @Override
//     public Object visitBoolExpr(delphiParser.BoolExprContext ctx) {
//         return Boolean.parseBoolean(ctx.BOOL().getText());
//     }

//     // @Override
//     // public Object visitVarExpr(delphiParser.VarExprContext ctx) {
//     //     String varName = ctx.designator().getText();
//     //     System.out.println("DEBUG: Evaluating variable: " + varName);
//     //      // 1. Check local scope (for constructor parameters and local variables)
//     //     if (getCurrentScope().containsKey(varName)) {
//     //         Object value = getCurrentScope().get(varName);
//     //         System.out.println("DEBUG: Found variable " + varName + " in current scope = " + value);
//     //         return value;
//     //     }

//     //     // 2. Check current object fields (for instance variables)
//     //     if (currentObjectContext != null) {
//     //         Object obj = getCurrentScope().get(currentObjectContext);
//     //         if (obj instanceof ObjectInstance) {
//     //             Object value = ((ObjectInstance) obj).fields.get(varName);
//     //             System.out.println("DEBUG: Found instance field " + varName + " = " + value);
//     //             return value;
//     //         }
//     //     }
//         // if (varName.contains(".")) {
//         //     String[] parts = varName.split("\\.");
//         //     String objectName = parts[0];
//         //     String fieldName = parts[1].split("\\(")[0];  // Remove parameters part if method call
            
//         //     Object obj = getCurrentScope().get(objectName);
//         //     if (!(obj instanceof ObjectInstance)) {
//         //         throw new RuntimeException("Invalid field access on non-object: " + objectName);
//         //     }
            
//         //     ObjectInstance instance = (ObjectInstance) obj;
//         //     Object value = instance.fields.get(fieldName);
//         //     System.out.println("DEBUG: Field access " + objectName + "." + fieldName + " = " + value);
//         //     return value;
//         // }
        
//         // // First check local scope
//         // Object value = getCurrentScope().get(varName);
//         // if (value != null) {
//         //     System.out.println("DEBUG: Found local variable: " + varName + " = " + value);
//         //     return value;
//         // }
        
//         // // Then check if it's a field in current object context
//         // if (currentObjectContext != null) {
//         //     Object obj = getCurrentScope().get(currentObjectContext);
//         //     if (obj instanceof ObjectInstance) {
//         //         ObjectInstance instance = (ObjectInstance) obj;
//         //         value = instance.fields.get(varName);
//         //         System.out.println("DEBUG: Found instance field: " + varName + " = " + value);
//         //         return value;
//         //     }
//         // }
        
//     //     System.out.println("DEBUG: Variable not found: " + varName);
//     //     return null;
//     // }

//     @Override
//     public Object visitMulDivExpr(delphiParser.MulDivExprContext ctx) {
//         Object left = visit(ctx.expr(0));
//         Object right = visit(ctx.expr(1));
        
//         if (left instanceof Integer && right instanceof Integer) {
//             if (ctx.getChild(1).getText().equals("*")) {
//                 return (Integer)left * (Integer)right;
//             } else {
//                 if ((Integer)right == 0) {
//                     throw new RuntimeException("Division by zero");
//                 }
//                 return (Integer)left / (Integer)right;
//             }
//         }
//         throw new RuntimeException("Invalid operands for multiplication/division");
//     }

//     @Override
// public Value visitAddSubExpr(delphiParser.AddSubExprContext ctx) {
//     Value left = (Value) visit(ctx.expr(0));
//     Value right = (Value) visit(ctx.expr(1));
    
//     String op = ctx.getChild(1).getText(); // + or -

//     if (op.equals("+")) {
//         // If either side is non-numeric, do string concat:
//         if (!left.isFloat() || !right.isFloat()) {
//             // Convert both sides to strings
//             return new Value(left.asString() + right.asString());
//         } else {
//             // numeric addition
//             return new Value(left.asFloat() + right.asFloat());
//         }
//     } else {
//         // numeric subtraction
//         return new Value(left.asFloat() - right.asFloat());
//     }
// }


//     @Override
//     public Object visitCompareExpr(delphiParser.CompareExprContext ctx) {
//         Object left = visit(ctx.expr(0));
//         Object right = visit(ctx.expr(1));
//         String op = ctx.getChild(1).getText();
        
//         if (left instanceof Integer && right instanceof Integer) {
//             int leftInt = (Integer)left;
//             int rightInt = (Integer)right;
//             switch (op) {
//                 case "=": return leftInt == rightInt;
//                 case "<>": return leftInt != rightInt;
//                 case "<": return leftInt < rightInt;
//                 case "<=": return leftInt <= rightInt;
//                 case ">": return leftInt > rightInt;
//                 case ">=": return leftInt >= rightInt;
//                 default: throw new RuntimeException("Unknown comparison operator: " + op);
//             }
//         }
//         throw new RuntimeException("Invalid operands for comparison");
//     }

//     @Override
//     public Object visitParenExpr(delphiParser.ParenExprContext ctx) {
//         return visit(ctx.expr());
//     }
// }