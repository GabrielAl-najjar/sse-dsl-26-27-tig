grammar Arduinoml;

/******************
 ** Parser rules **
 ******************/

root            : declaration '{' bricks states '}' EOF;

declaration     : 'app' name=IDENTIFIER 'initial' 'state' initial=IDENTIFIER;

bricks          : 'bricks' (sensor | actuator | lcd)+;
    sensor      : 'Sensor' location;
    actuator    : 'Actuator' location;
    lcd : 'LCD' name=IDENTIFIER ':' rs=PORT_NUMBER ',' enable=PORT_NUMBER ',' d4=PORT_NUMBER ',' d5=PORT_NUMBER ',' d6=PORT_NUMBER ',' d7=PORT_NUMBER;
    location    : id=IDENTIFIER ':' port=PORT_NUMBER;

states          : 'states' state+;
    state       : name=IDENTIFIER '{' action+ transition '}';

action          : actuatorAction | lcdAction;
    actuatorAction : receiver=IDENTIFIER '<=' value=SIGNAL;
    lcdAction      : receiver=IDENTIFIER ':' lcdMessage;

lcdMessage : constantMessage | actuatorMessage;
constantMessage : value=STRING;
actuatorMessage : 'actuator' actuatorRef=IDENTIFIER;

transition : condition '=>' next=IDENTIFIER;

condition       : orCondition;
orCondition     : andCondition ('or' andCondition)*;
andCondition    : notCondition ('and' notCondition)*;
notCondition    : 'not' notCondition | '(' condition ')' | signalCondition;
signalCondition : sensorName=IDENTIFIER 'is' value=SIGNAL;


/*****************
 ** Lexer rules **
 *****************/

PORT_NUMBER     : [0-9]+;
SIGNAL          : 'HIGH' | 'LOW';
IDENTIFIER      : [a-zA-Z_] [a-zA-Z_0-9]*;
STRING          : '"' ~["]* '"' | '\'' ~[']* '\'';

/*************
 ** Helpers **
 *************/

fragment LOWERCASE  : [a-z];                                 // abstract rule, does not really exists
fragment UPPERCASE  : [A-Z];
NEWLINE             : ('\r'? '\n' | '\r')+      -> skip;
WS                  : ((' ' | '\t')+)           -> skip;     // who cares about whitespaces?
COMMENT             : '#' ~( '\r' | '\n' )*     -> skip;     // Single line comments, starting with a #
