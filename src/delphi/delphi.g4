grammar delphi;

program
    : programUnit
    ;

programUnit
    : 'program' ID ';'
      usesClause?
      declarations
      compoundStatement '.'
    ;

usesClause
    : 'uses' ID (',' ID)* ';'
    ;

declarations
    : (classDeclaration 
       | interfaceDeclaration 
       | variableDeclaration 
       | procedureDeclarationGlobal
       | functionDeclarationGlobal
      )*
    ;

classDeclaration
    : 'type' ID '=' 'class' inheritance? 
      classBody
      'end' ';'
    ;

inheritance
    : '(' ID ')' 
    ;

classBody
    : sectionList
    ;

sectionList
    : (publicSection | privateSection)*
    ;

publicSection
    : 'public' 
      (fieldDeclaration 
      | methodDeclaration 
      | constructorDeclaration 
      | destructorDeclaration)*
    ;

privateSection
    : 'private'
      (fieldDeclaration 
      | methodDeclaration 
      | constructorDeclaration 
      | destructorDeclaration)*
    ;

classMembers
    : (fieldDeclaration 
      | methodDeclaration 
      | constructorDeclaration 
      | destructorDeclaration)*
    ;

fieldDeclaration
    : ID ':' typeName ';'
    ;

methodDeclaration
    : procedureDeclaration
    | functionDeclaration
    ;

procedureDeclaration
    : 'procedure' ID paramList? ';'
      block
    ;

functionDeclaration
    : 'function' ID paramList? ':' typeName ';'
      block
    ;

procedureDeclarationGlobal
    : 'procedure' ID paramList? ';'
      block
    ;

functionDeclarationGlobal
    : 'function' ID paramList? ':' typeName ';'
      block
    ;

constructorDeclaration
    : 'constructor' 'Create' paramList? ';'
      block
    ;

destructorDeclaration
    : 'destructor' 'Destroy' ';' 'override' ';'
      block
    ;

paramList
    : '(' param? (',' param)* ')'
    ;

param
    : ID ':' typeName
    ;

block
    : 'begin'
      statement*
      'end' ';'
    ;

// Compound statement without a trailing semicolon
compoundStatement
    : 'begin'
      statement*
      'end'
    ;

// Updated statement rule to include compoundStatement as a valid statement.
statement
    : assignment ';'
    | methodCall ';'
    | variableDeclaration ';'
    | returnStatement ';'
    | objectCreation ';'
    | ifStatement
    | whileStatement
    | forStatement
    | breakStatement ';'
    | continueStatement ';'
    | printStatement ';'?
    | readStatement ';'
    | compoundStatement ';'?
    ;

readStatement
    : 'ReadLn' '(' designator ')'
    ;

ifStatement
    : 'if' expr 'then' statement
      ('else' statement)?
    ;

whileStatement
    : 'while' expr 'do' statement
    ;

forStatement
    : 'for' ID ':=' expr ('to' | 'downto') expr 'do' statement
    ;

breakStatement
    : 'break'
    ;

continueStatement
    : 'continue'
    ;

assignment
    : designator ':=' expr
    ;

designator
    : ID
    | designator '.' ID
    ;

interfaceDeclaration
    : 'type' ID '=' 'interface'
      interfaceBody
      'end' ';'
    ;

interfaceBody
    : interfaceMethodDeclaration*
    ;

interfaceMethodDeclaration
    : 'procedure' ID ';'
    | 'function' ID ':' typeName ';'
    ;

variableDeclaration
    : 'var' ID ':' typeName
    ;

objectCreation
    : ID ':=' ID '.' 'Create' '(' exprList? ')'
    ;

methodCall
    : designator '(' exprList? ')'
    ;

returnStatement
    : 'result' ':=' expr
    ;

exprList
    : expr (',' expr)*
    ;

expr
    : INT                                   #intExpr
    | STRING                                #stringExpr
    | BOOL                                  #boolExpr
    | methodCall                            #methodCallExpr
    | designator                            #varExpr
    | expr ('*'|'/') expr                   #mulDivExpr
    | expr ('+'|'-') expr                   #addSubExpr
    | expr ('='|'<>'|'<'|'<='|'>'|'>=') expr #compareExpr
    | '(' expr ')'                          #parenExpr
    ;

typeName
    : 'Integer'
    | 'Boolean'
    | 'String'
    | ID        // For class types
    ;

printStatement
    : 'WriteLn' '(' expr ')'
    ;

// Lexer Rules
ID      : [a-zA-Z_][a-zA-Z_0-9]* ;
INT     : [0-9]+ ;
STRING  : '\'' .*? '\'' ;
BOOL    : 'True' | 'False' ;
WS      : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;