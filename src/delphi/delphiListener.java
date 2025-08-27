// Generated from delphi.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link delphiParser}.
 */
public interface delphiListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link delphiParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(delphiParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(delphiParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#programUnit}.
	 * @param ctx the parse tree
	 */
	void enterProgramUnit(delphiParser.ProgramUnitContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#programUnit}.
	 * @param ctx the parse tree
	 */
	void exitProgramUnit(delphiParser.ProgramUnitContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#usesClause}.
	 * @param ctx the parse tree
	 */
	void enterUsesClause(delphiParser.UsesClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#usesClause}.
	 * @param ctx the parse tree
	 */
	void exitUsesClause(delphiParser.UsesClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#declarations}.
	 * @param ctx the parse tree
	 */
	void enterDeclarations(delphiParser.DeclarationsContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#declarations}.
	 * @param ctx the parse tree
	 */
	void exitDeclarations(delphiParser.DeclarationsContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#classDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterClassDeclaration(delphiParser.ClassDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#classDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitClassDeclaration(delphiParser.ClassDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#inheritance}.
	 * @param ctx the parse tree
	 */
	void enterInheritance(delphiParser.InheritanceContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#inheritance}.
	 * @param ctx the parse tree
	 */
	void exitInheritance(delphiParser.InheritanceContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#classBody}.
	 * @param ctx the parse tree
	 */
	void enterClassBody(delphiParser.ClassBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#classBody}.
	 * @param ctx the parse tree
	 */
	void exitClassBody(delphiParser.ClassBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#sectionList}.
	 * @param ctx the parse tree
	 */
	void enterSectionList(delphiParser.SectionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#sectionList}.
	 * @param ctx the parse tree
	 */
	void exitSectionList(delphiParser.SectionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#publicSection}.
	 * @param ctx the parse tree
	 */
	void enterPublicSection(delphiParser.PublicSectionContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#publicSection}.
	 * @param ctx the parse tree
	 */
	void exitPublicSection(delphiParser.PublicSectionContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#privateSection}.
	 * @param ctx the parse tree
	 */
	void enterPrivateSection(delphiParser.PrivateSectionContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#privateSection}.
	 * @param ctx the parse tree
	 */
	void exitPrivateSection(delphiParser.PrivateSectionContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#classMembers}.
	 * @param ctx the parse tree
	 */
	void enterClassMembers(delphiParser.ClassMembersContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#classMembers}.
	 * @param ctx the parse tree
	 */
	void exitClassMembers(delphiParser.ClassMembersContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#fieldDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterFieldDeclaration(delphiParser.FieldDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#fieldDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitFieldDeclaration(delphiParser.FieldDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#methodDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterMethodDeclaration(delphiParser.MethodDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#methodDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitMethodDeclaration(delphiParser.MethodDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#procedureDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterProcedureDeclaration(delphiParser.ProcedureDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#procedureDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitProcedureDeclaration(delphiParser.ProcedureDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#functionDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDeclaration(delphiParser.FunctionDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#functionDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDeclaration(delphiParser.FunctionDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#procedureDeclarationGlobal}.
	 * @param ctx the parse tree
	 */
	void enterProcedureDeclarationGlobal(delphiParser.ProcedureDeclarationGlobalContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#procedureDeclarationGlobal}.
	 * @param ctx the parse tree
	 */
	void exitProcedureDeclarationGlobal(delphiParser.ProcedureDeclarationGlobalContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#functionDeclarationGlobal}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDeclarationGlobal(delphiParser.FunctionDeclarationGlobalContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#functionDeclarationGlobal}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDeclarationGlobal(delphiParser.FunctionDeclarationGlobalContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#constructorDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#constructorDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitConstructorDeclaration(delphiParser.ConstructorDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#destructorDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterDestructorDeclaration(delphiParser.DestructorDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#destructorDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitDestructorDeclaration(delphiParser.DestructorDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#paramList}.
	 * @param ctx the parse tree
	 */
	void enterParamList(delphiParser.ParamListContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#paramList}.
	 * @param ctx the parse tree
	 */
	void exitParamList(delphiParser.ParamListContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#param}.
	 * @param ctx the parse tree
	 */
	void enterParam(delphiParser.ParamContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#param}.
	 * @param ctx the parse tree
	 */
	void exitParam(delphiParser.ParamContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#block}.
	 * @param ctx the parse tree
	 */
	void enterBlock(delphiParser.BlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#block}.
	 * @param ctx the parse tree
	 */
	void exitBlock(delphiParser.BlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#compoundStatement}.
	 * @param ctx the parse tree
	 */
	void enterCompoundStatement(delphiParser.CompoundStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#compoundStatement}.
	 * @param ctx the parse tree
	 */
	void exitCompoundStatement(delphiParser.CompoundStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#statement}.
	 * @param ctx the parse tree
	 */
	void enterStatement(delphiParser.StatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#statement}.
	 * @param ctx the parse tree
	 */
	void exitStatement(delphiParser.StatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#readStatement}.
	 * @param ctx the parse tree
	 */
	void enterReadStatement(delphiParser.ReadStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#readStatement}.
	 * @param ctx the parse tree
	 */
	void exitReadStatement(delphiParser.ReadStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#ifStatement}.
	 * @param ctx the parse tree
	 */
	void enterIfStatement(delphiParser.IfStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#ifStatement}.
	 * @param ctx the parse tree
	 */
	void exitIfStatement(delphiParser.IfStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#whileStatement}.
	 * @param ctx the parse tree
	 */
	void enterWhileStatement(delphiParser.WhileStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#whileStatement}.
	 * @param ctx the parse tree
	 */
	void exitWhileStatement(delphiParser.WhileStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#forStatement}.
	 * @param ctx the parse tree
	 */
	void enterForStatement(delphiParser.ForStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#forStatement}.
	 * @param ctx the parse tree
	 */
	void exitForStatement(delphiParser.ForStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#breakStatement}.
	 * @param ctx the parse tree
	 */
	void enterBreakStatement(delphiParser.BreakStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#breakStatement}.
	 * @param ctx the parse tree
	 */
	void exitBreakStatement(delphiParser.BreakStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#continueStatement}.
	 * @param ctx the parse tree
	 */
	void enterContinueStatement(delphiParser.ContinueStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#continueStatement}.
	 * @param ctx the parse tree
	 */
	void exitContinueStatement(delphiParser.ContinueStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#assignment}.
	 * @param ctx the parse tree
	 */
	void enterAssignment(delphiParser.AssignmentContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#assignment}.
	 * @param ctx the parse tree
	 */
	void exitAssignment(delphiParser.AssignmentContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#designator}.
	 * @param ctx the parse tree
	 */
	void enterDesignator(delphiParser.DesignatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#designator}.
	 * @param ctx the parse tree
	 */
	void exitDesignator(delphiParser.DesignatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#interfaceDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterInterfaceDeclaration(delphiParser.InterfaceDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#interfaceDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitInterfaceDeclaration(delphiParser.InterfaceDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#interfaceBody}.
	 * @param ctx the parse tree
	 */
	void enterInterfaceBody(delphiParser.InterfaceBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#interfaceBody}.
	 * @param ctx the parse tree
	 */
	void exitInterfaceBody(delphiParser.InterfaceBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#interfaceMethodDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterInterfaceMethodDeclaration(delphiParser.InterfaceMethodDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#interfaceMethodDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitInterfaceMethodDeclaration(delphiParser.InterfaceMethodDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterVariableDeclaration(delphiParser.VariableDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#variableDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitVariableDeclaration(delphiParser.VariableDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#objectCreation}.
	 * @param ctx the parse tree
	 */
	void enterObjectCreation(delphiParser.ObjectCreationContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#objectCreation}.
	 * @param ctx the parse tree
	 */
	void exitObjectCreation(delphiParser.ObjectCreationContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#methodCall}.
	 * @param ctx the parse tree
	 */
	void enterMethodCall(delphiParser.MethodCallContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#methodCall}.
	 * @param ctx the parse tree
	 */
	void exitMethodCall(delphiParser.MethodCallContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#returnStatement}.
	 * @param ctx the parse tree
	 */
	void enterReturnStatement(delphiParser.ReturnStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#returnStatement}.
	 * @param ctx the parse tree
	 */
	void exitReturnStatement(delphiParser.ReturnStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#exprList}.
	 * @param ctx the parse tree
	 */
	void enterExprList(delphiParser.ExprListContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#exprList}.
	 * @param ctx the parse tree
	 */
	void exitExprList(delphiParser.ExprListContext ctx);
	/**
	 * Enter a parse tree produced by the {@code stringExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterStringExpr(delphiParser.StringExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code stringExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitStringExpr(delphiParser.StringExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code methodCallExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterMethodCallExpr(delphiParser.MethodCallExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code methodCallExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitMethodCallExpr(delphiParser.MethodCallExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code varExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterVarExpr(delphiParser.VarExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code varExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitVarExpr(delphiParser.VarExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code intExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterIntExpr(delphiParser.IntExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code intExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitIntExpr(delphiParser.IntExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code addSubExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterAddSubExpr(delphiParser.AddSubExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code addSubExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitAddSubExpr(delphiParser.AddSubExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code boolExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterBoolExpr(delphiParser.BoolExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code boolExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitBoolExpr(delphiParser.BoolExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code mulDivExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterMulDivExpr(delphiParser.MulDivExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code mulDivExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitMulDivExpr(delphiParser.MulDivExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code parenExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterParenExpr(delphiParser.ParenExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code parenExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitParenExpr(delphiParser.ParenExprContext ctx);
	/**
	 * Enter a parse tree produced by the {@code compareExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterCompareExpr(delphiParser.CompareExprContext ctx);
	/**
	 * Exit a parse tree produced by the {@code compareExpr}
	 * labeled alternative in {@link delphiParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitCompareExpr(delphiParser.CompareExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#typeName}.
	 * @param ctx the parse tree
	 */
	void enterTypeName(delphiParser.TypeNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#typeName}.
	 * @param ctx the parse tree
	 */
	void exitTypeName(delphiParser.TypeNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link delphiParser#printStatement}.
	 * @param ctx the parse tree
	 */
	void enterPrintStatement(delphiParser.PrintStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link delphiParser#printStatement}.
	 * @param ctx the parse tree
	 */
	void exitPrintStatement(delphiParser.PrintStatementContext ctx);
}