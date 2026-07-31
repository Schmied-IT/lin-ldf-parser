grammar LINDescriptionFile;

lin_description_file
    : header section* EOF
    ;

header
    : 'LIN_description_file' ';' headerItem*
    ;

headerItem
    : 'LIN_protocol_version' '=' STRING ';'
    | 'LIN_language_version' '=' STRING ';'
    | 'LIN_speed' '=' (FLOAT | INT) 'kbps' ';'
    ;

section
    : nodesSection
    | nodeAttributesSection
    | signalsSection
    | framesSection
    | encodingSection
    | representationSection
    | scheduleSection
    ;

// --- Nodes ---
nodesSection
    : 'Nodes' '{'
        'Master:' masterName = ID ',' timeBase = FLOAT 'ms' ',' jitter = FLOAT 'ms' ';'
        'Slaves:' slaveName += ID (',' slaveName += ID)* ';'
      '}'
    ;

nodeAttributesSection
    : 'Node_attributes' '{' nodeAttribute* '}'
    ;

nodeAttribute
    : ID '{'
        nodeAttributeItem*
      '}'
    ;

nodeAttributeItem
    : 'LIN_protocol' '=' STRING ';'
    | 'configured_NAD' '=' INT ';'
    | 'initial_NAD' '=' INT ';'
    | 'product_id' '='  INT ','  INT (','  INT)? ';'
    | 'response_error' '=' ID ';'
    | 'fault_state_signals' '=' ID (',' ID)* ';'
    | 'P2_min' '=' FLOAT 'ms' ';'
    | 'ST_min' '=' FLOAT 'ms' ';'
    | 'N_As_timeout' '=' FLOAT 'ms' ';'
    | 'N_Cr_timeout' '=' FLOAT 'ms' ';'
    | 'configurable_frames' '{' (ID ('=' INT)? ';')* '}' ';'?
    | 'configurable_frames' '=' ID (',' ID)* ';'
    ;

configurableFrameItem
    : ID ('=' INT)? ';'
    ;

// --- Signals ---
signalsSection
    : 'Signals' '{' signalDef* '}'
    ;

signalDef
    : name = ID ':' size = INT ',' init = initValue ',' publisher = ID ',' subscriber += ID (',' subscriber += ID)* ';'
    ;

initValue
    : singleInit = INT
    | '{' arrayInit += INT (','? arrayInit += INT)* '}'
    ;

// --- Frames ---
framesSection
    : 'Frames' '{' frameDef* '}'
    ;

frameDef
    : name = ID ':' id = INT ',' publisher = ID ',' length = INT '{'
        frameSignal*
      '}'
    ;

frameSignal
    : signalName = ID ',' startBit = INT ';'
    ;

// --- Signal Encoding ---
encodingSection
    : 'Signal_encoding_types' '{' encodingDef* '}'
    ;

encodingDef
    : name = ID '{'
        encodingType*
      '}'
    ;

encodingType
    : 'physical_value' ',' min = (FLOAT | INT) ',' max = (FLOAT | INT) ',' factor = (FLOAT | INT) ',' offset = (FLOAT | INT) (',' unit = STRING)? ';'
    | 'logical_value' ',' val = (FLOAT | INT) (',' text = STRING)? ';'
    ;

// --- Signal Representation ---
representationSection
    : 'Signal_representation' '{' representationDef* '}'
    ;

representationDef
    : encodingName = ID ':' signalName += ID (',' signalName += ID)* ';'
    ;

// --- Schedule Tables ---
scheduleSection
    : 'Schedule_tables' '{' scheduleDef* '}'
    ;

scheduleDef
    : name = ID '{'
        scheduleEntry*
      '}'
    ;

scheduleEntry
    : frameName = ID 'delay' delay = FLOAT 'ms' ';'
    ;

ID     : [a-zA-Z_] [a-zA-Z0-9_]* ;
//DEC    : [0-9]+ ;
//HEX    : '0x' [0-9a-fA-F]+ ;
INT    : DEC | HEX ;

fragment DEC : [0-9]+ ;
fragment HEX : '0x' [0-9a-fA-F]+ ;

FLOAT  : '-'? [0-9]+ ('.' [0-9]+)? ;
STRING : '"' .*? '"' ;

COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;
WS      : [ \t\r\n]+ -> skip ;