lexer grammar KlangLexer;

@header {
package klang.parse.gen;
}

tokens { INDENT, DEDENT }

IF          : '만약' ;
ELIF        : '그밖에' ;
ELSE        : '아니면' ;
WHILE       : '동안' ;
FOR         : '반복' ;
IN          : '안' ;
DEF         : '정의' ;
CLASS       : '설계' ;
RETURN      : '반환' ;
BREAK       : '중단' ;
CONTINUE    : '계속' ;
IMPORT      : '불러오기' ;
FROM        : '에서' ;
TRUE        : '참' ;
FALSE       : '거짓' ;
NIL         : '없음' ;
AND         : '그리고' ;
OR          : '또는' ;
NOT         : '아니다' ;
SELF        : '자신' ;

LPAREN      : '(' ;
RPAREN      : ')' ;
COLON       : ':' ;
COMMA       : ',' ;
DOT         : '.' ;
ASSIGN      : '=' ;
BANG        : '!' ;
PLUS        : '+' ;
MINUS       : '-' ;
STAR        : '*' ;
SLASH       : '/' ;
PERCENT     : '%' ;
EQ          : '==' ;
NEQ         : '!=' ;
LTE         : '<=' ;
LT          : '<' ;
GTE         : '>=' ;
GT          : '>' ;

NUMBER      : [0-9]+ ('.' [0-9]+)? ;
STRING      : '"' ( '\\' [nt"\\] | ~["\\\r\n] )* '"' ;
IDENT       : [\p{L}_] [\p{L}\p{N}_]* ;

NEWLINE     : ('\r'? '\n') [ \t]* ;
COMMENT     : '#' ~[\r\n]* -> skip ;
WS          : [ \f]+ -> skip ;
