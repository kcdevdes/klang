parser grammar KlangParser;

@header {
package klang.parse.gen;
}

options { tokenVocab=KlangLexer; }

program
    : NEWLINE* (stmt NEWLINE*)* EOF
    ;

stmt
    : simpleStmt NEWLINE
    | compoundStmt
    ;

simpleStmt
    : assignStmt
    | constStmt
    | returnStmt
    | breakStmt
    | continueStmt
    | importStmt
    | exprStmt
    ;

compoundStmt
    : ifStmt
    | whileStmt
    | forStmt
    | funcDef
    | classDef
    ;

assignStmt
    : target ASSIGN expr
    ;

constStmt
    : BANG name ASSIGN expr
    ;

target
    : name
    | attrExpr
    ;

returnStmt
    : expr RETURN
    ;

breakStmt
    : BREAK
    ;

continueStmt
    : CONTINUE
    ;

ifStmt
    : IF expr COLON suite (ELIF expr COLON suite)* (ELSE COLON suite)?
    ;

whileStmt
    : expr WHILE COLON suite
    ;

forStmt
    : expr IN name FOR COLON suite
    ;

funcDef
    : name DEF LPAREN paramList? RPAREN COLON funcBody
    ;

funcBody
    : suite
    | inlineReturn
    ;

inlineReturn
    : expr RETURN
    ;

classDef
    : name CLASS COLON suite
    ;

importStmt
    : name FROM? name importAlias? IMPORT
    ;

importAlias
    : name
    ;

exprStmt
    : expr
    ;

expr
    : logicOr
    ;

logicOr
    : logicAnd (OR logicAnd)*
    ;

logicAnd
    : comparison (AND comparison)*
    ;

comparison
    : add (compOp add)*
    ;

compOp
    : EQ | NEQ | LT | LTE | GT | GTE
    ;

add
    : mul ((PLUS | MINUS) mul)*
    ;

mul
    : unary ((STAR | SLASH | PERCENT) unary)*
    ;

unary
    : (MINUS | NOT) unary
    | postfix
    ;

postfix
    : seedCall callee*
    | member
    ;

seedCall
    : LPAREN argList? RPAREN callee
    ;

callee
    : name
    | attrExpr
    ;

member
    : primary (DOT name)*
    ;

attrExpr
    : name (DOT name)+
    ;

primary
    : literal
    | legacyCtorCall
    | name
    | LPAREN expr RPAREN
    ;

legacyCtorCall
    : name LPAREN argList? RPAREN
    ;

literal
    : NUMBER
    | STRING
    | TRUE
    | FALSE
    | NIL
    ;

argList
    : expr (COMMA expr)*
    ;

paramList
    : name (COMMA name)*
    ;

name
    : IDENT
    | SELF
    ;

suite
    : NEWLINE INDENT NEWLINE* (stmt NEWLINE*)+ DEDENT
    ;
