package com.logo.lsp.features

data class BuiltinInfo(
    val arity: Int,
    val signature: String,
    val description: String,
    val example: String = ""
)

object Builtins {
    // arity -1 means variadic
    val COMMANDS: Map<String, BuiltinInfo> = mapOf(
        // Turtle movement
        "FORWARD" to BuiltinInfo(1, "FORWARD dist", "Move turtle forward by dist steps.", "FORWARD 100"),
        "FD"      to BuiltinInfo(1, "FD dist", "Alias for FORWARD.", "FD 50"),
        "BACK"    to BuiltinInfo(1, "BACK dist", "Move turtle backward by dist steps.", "BACK 50"),
        "BK"      to BuiltinInfo(1, "BK dist", "Alias for BACK.", "BK 50"),
        "LEFT"    to BuiltinInfo(1, "LEFT angle", "Rotate turtle left by angle degrees.", "LEFT 90"),
        "LT"      to BuiltinInfo(1, "LT angle", "Alias for LEFT.", "LT 45"),
        "RIGHT"   to BuiltinInfo(1, "RIGHT angle", "Rotate turtle right by angle degrees.", "RIGHT 90"),
        "RT"      to BuiltinInfo(1, "RT angle", "Alias for RIGHT.", "RT 45"),
        "SETX"    to BuiltinInfo(1, "SETX x", "Set turtle X coordinate.", "SETX 0"),
        "SETY"    to BuiltinInfo(1, "SETY y", "Set turtle Y coordinate.", "SETY 0"),
        "SETXY"   to BuiltinInfo(2, "SETXY x y", "Set turtle position to (x, y).", "SETXY 100 50"),
        "HOME"    to BuiltinInfo(0, "HOME", "Move turtle to center and reset heading.", "HOME"),
        // Pen
        "PENUP"   to BuiltinInfo(0, "PENUP", "Lift the pen (stop drawing).", "PENUP"),
        "PU"      to BuiltinInfo(0, "PU", "Alias for PENUP.", "PU"),
        "PENDOWN" to BuiltinInfo(0, "PENDOWN", "Lower the pen (start drawing).", "PENDOWN"),
        "PD"      to BuiltinInfo(0, "PD", "Alias for PENDOWN.", "PD"),
        "SETPENCOLOR" to BuiltinInfo(1, "SETPENCOLOR color", "Set pen color by number.", "SETPENCOLOR 4"),
        "PC"      to BuiltinInfo(1, "PC color", "Alias for SETPENCOLOR.", "PC 2"),
        // Screen
        "CLEARSCREEN" to BuiltinInfo(0, "CLEARSCREEN", "Clear the screen and reset turtle.", "CLEARSCREEN"),
        "CS"      to BuiltinInfo(0, "CS", "Alias for CLEARSCREEN.", "CS"),
        "HIDETURTLE" to BuiltinInfo(0, "HIDETURTLE", "Hide the turtle icon.", "HIDETURTLE"),
        "HT"      to BuiltinInfo(0, "HT", "Alias for HIDETURTLE.", "HT"),
        "SHOWTURTLE" to BuiltinInfo(0, "SHOWTURTLE", "Show the turtle icon.", "SHOWTURTLE"),
        "ST"      to BuiltinInfo(0, "ST", "Alias for SHOWTURTLE.", "ST"),
        // Output
        "PRINT"   to BuiltinInfo(1, "PRINT value", "Print value followed by a newline.", "PRINT \"Hello"),
        "PR"      to BuiltinInfo(1, "PR value", "Alias for PRINT.", "PR :x"),
        "SHOW"    to BuiltinInfo(1, "SHOW value", "Show value with brackets for lists.", "SHOW [1 2 3]"),
        "TYPE"    to BuiltinInfo(1, "TYPE value", "Print value without trailing newline.", "TYPE \"Hi"),
        // Variables
        "MAKE"    to BuiltinInfo(2, "MAKE \"varname value", "Assign value to a variable.", "MAKE \"x 10"),
        "LOCAL"   to BuiltinInfo(1, "LOCAL \"varname", "Declare a local variable.", "LOCAL \"temp"),
        // Control flow
        "IF"      to BuiltinInfo(2, "IF condition [body]", "Execute body if condition is true.", "IF :x > 0 [PRINT \"positive]"),
        "IFELSE"  to BuiltinInfo(3, "IFELSE condition [then] [else]", "Execute then or else based on condition.", "IFELSE :x > 0 [PRINT \"pos] [PRINT \"neg]"),
        "REPEAT"  to BuiltinInfo(2, "REPEAT n [body]", "Repeat body n times.", "REPEAT 4 [FORWARD 100 RIGHT 90]"),
        "WHILE"   to BuiltinInfo(2, "WHILE [condition] [body]", "Repeat body while condition is true.", "WHILE [:x < 10] [MAKE \"x :x + 1]"),
        "FOR"     to BuiltinInfo(2, "FOR [var start end] [body]", "Loop with counter variable.", "FOR [i 1 10] [PRINT :i]"),
        "RUN"     to BuiltinInfo(1, "RUN list", "Execute a list as LOGO instructions.", "RUN [FORWARD 100]"),
        "STOP"    to BuiltinInfo(0, "STOP", "Stop the current procedure.", "STOP"),
        "OUTPUT"  to BuiltinInfo(1, "OUTPUT value", "Return a value from the current procedure.", "OUTPUT :result"),
        "OP"      to BuiltinInfo(1, "OP value", "Alias for OUTPUT.", "OP :result"),
        "WAIT"    to BuiltinInfo(1, "WAIT ticks", "Pause for given number of ticks.", "WAIT 60"),
        // Test / conditional
        "TEST"    to BuiltinInfo(1, "TEST condition", "Test a condition for use with IFTRUE/IFFALSE.", "TEST :x > 0"),
        "IFTRUE"  to BuiltinInfo(1, "IFTRUE [body]", "Execute body if last TEST was true.", "IFTRUE [PRINT \"yes]"),
        "IFT"     to BuiltinInfo(1, "IFT [body]", "Alias for IFTRUE.", "IFT [PRINT \"yes]"),
        "IFFALSE" to BuiltinInfo(1, "IFFALSE [body]", "Execute body if last TEST was false.", "IFFALSE [PRINT \"no]"),
        "IFF"     to BuiltinInfo(1, "IFF [body]", "Alias for IFFALSE.", "IFF [PRINT \"no]"),
        // Math functions (return values)
        "SUM"        to BuiltinInfo(2, "SUM a b", "Returns a + b.", "SUM 3 4"),
        "DIFFERENCE" to BuiltinInfo(2, "DIFFERENCE a b", "Returns a - b.", "DIFFERENCE 10 3"),
        "PRODUCT"    to BuiltinInfo(2, "PRODUCT a b", "Returns a * b.", "PRODUCT 6 7"),
        "QUOTIENT"   to BuiltinInfo(2, "QUOTIENT a b", "Returns a / b.", "QUOTIENT 10 2"),
        "REMAINDER"  to BuiltinInfo(2, "REMAINDER a b", "Returns remainder of a / b.", "REMAINDER 10 3"),
        "MODULO"     to BuiltinInfo(2, "MODULO a b", "Returns non-negative remainder of a / b.", "MODULO -7 3"),
        "POWER"      to BuiltinInfo(2, "POWER base exp", "Returns base raised to exp.", "POWER 2 8"),
        "SQRT"       to BuiltinInfo(1, "SQRT n", "Returns square root of n.", "SQRT 16"),
        "ABS"        to BuiltinInfo(1, "ABS n", "Returns absolute value of n.", "ABS -5"),
        "INT"        to BuiltinInfo(1, "INT n", "Returns integer part of n.", "INT 3.7"),
        "ROUND"      to BuiltinInfo(1, "ROUND n", "Rounds n to the nearest integer.", "ROUND 3.5"),
        "RANDOM"     to BuiltinInfo(1, "RANDOM n", "Returns a random integer from 0 to n-1.", "RANDOM 10"),
        "MAX"        to BuiltinInfo(2, "MAX a b", "Returns the larger of a and b.", "MAX 3 7"),
        "MIN"        to BuiltinInfo(2, "MIN a b", "Returns the smaller of a and b.", "MIN 3 7"),
        // Boolean / comparison
        "AND"        to BuiltinInfo(2, "AND a b", "Returns true if both a and b are true.", "AND :x > 0 :y > 0"),
        "OR"         to BuiltinInfo(2, "OR a b", "Returns true if either a or b is true.", "OR :x > 0 :y > 0"),
        "NOT"        to BuiltinInfo(1, "NOT a", "Returns logical negation of a.", "NOT :flag"),
        "EQUAL?"     to BuiltinInfo(2, "EQUAL? a b", "Returns true if a equals b.", "EQUAL? :x 5"),
        "NOTEQUAL?"  to BuiltinInfo(2, "NOTEQUAL? a b", "Returns true if a does not equal b.", "NOTEQUAL? :x 0"),
        "LESS?"      to BuiltinInfo(2, "LESS? a b", "Returns true if a < b.", "LESS? :x 10"),
        "GREATER?"   to BuiltinInfo(2, "GREATER? a b", "Returns true if a > b.", "GREATER? :x 0"),
        "LESSEQUAL?" to BuiltinInfo(2, "LESSEQUAL? a b", "Returns true if a <= b.", "LESSEQUAL? :x 10"),
        "GREATEREQUAL?" to BuiltinInfo(2, "GREATEREQUAL? a b", "Returns true if a >= b.", "GREATEREQUAL? :x 0"),
        // String / word
        "WORD"    to BuiltinInfo(-1, "WORD w1 w2 ...", "Concatenates words into one word.", "WORD \"Hello \"World"),
        "CHAR"    to BuiltinInfo(1, "CHAR n", "Returns the character with ASCII code n.", "CHAR 65"),
        "ASCII"   to BuiltinInfo(1, "ASCII c", "Returns the ASCII code of character c.", "ASCII \"A"),
        "UPPERCASE" to BuiltinInfo(1, "UPPERCASE word", "Returns word converted to uppercase.", "UPPERCASE \"hello"),
        "LOWERCASE" to BuiltinInfo(1, "LOWERCASE word", "Returns word converted to lowercase.", "LOWERCASE \"HELLO"),
        // List
        "LIST"      to BuiltinInfo(-1, "LIST e1 e2 ...", "Creates a list from arguments.", "LIST 1 2 3"),
        "SENTENCE"  to BuiltinInfo(-1, "SENTENCE e1 e2 ...", "Creates a flat list from arguments.", "SENTENCE [1 2] [3 4]"),
        "SE"        to BuiltinInfo(-1, "SE e1 e2 ...", "Alias for SENTENCE.", "SE :a :b"),
        "FIRST"     to BuiltinInfo(1, "FIRST list", "Returns first element of list or word.", "FIRST [1 2 3]"),
        "LAST"      to BuiltinInfo(1, "LAST list", "Returns last element of list or word.", "LAST [1 2 3]"),
        "BUTFIRST"  to BuiltinInfo(1, "BUTFIRST list", "Returns list without first element.", "BUTFIRST [1 2 3]"),
        "BF"        to BuiltinInfo(1, "BF list", "Alias for BUTFIRST.", "BF [1 2 3]"),
        "BUTLAST"   to BuiltinInfo(1, "BUTLAST list", "Returns list without last element.", "BUTLAST [1 2 3]"),
        "BL"        to BuiltinInfo(1, "BL list", "Alias for BUTLAST.", "BL [1 2 3]"),
        "COUNT"     to BuiltinInfo(1, "COUNT list", "Returns number of elements in list or word.", "COUNT [1 2 3]"),
        "ITEM"      to BuiltinInfo(2, "ITEM n list", "Returns n-th element (1-based) of list.", "ITEM 2 [A B C]"),
        "MEMBER?"   to BuiltinInfo(2, "MEMBER? e list", "Returns true if e is in list.", "MEMBER? 3 [1 2 3]"),
        "FPUT"      to BuiltinInfo(2, "FPUT e list", "Prepends e to list.", "FPUT 0 [1 2 3]"),
        "LPUT"      to BuiltinInfo(2, "LPUT e list", "Appends e to list.", "LPUT 4 [1 2 3]"),
        "REVERSE"   to BuiltinInfo(1, "REVERSE list", "Reverses a list.", "REVERSE [1 2 3]"),
        "SORT"      to BuiltinInfo(1, "SORT list", "Sorts a list.", "SORT [3 1 2]"),
        // I/O
        "READWORD"  to BuiltinInfo(0, "READWORD", "Reads a word from input.", "MAKE \"w READWORD"),
        "RW"        to BuiltinInfo(0, "RW", "Alias for READWORD.", "MAKE \"w RW"),
        "READLIST"  to BuiltinInfo(0, "READLIST", "Reads a line from input as a list.", "MAKE \"l READLIST"),
        "RL"        to BuiltinInfo(0, "RL", "Alias for READLIST.", "MAKE \"l RL"),
        // Predicates
        "NUMBERP"   to BuiltinInfo(1, "NUMBERP x", "Returns true if x is a number.", "NUMBERP :x"),
        "WORDP"     to BuiltinInfo(1, "WORDP x", "Returns true if x is a word.", "WORDP :x"),
        "LISTP"     to BuiltinInfo(1, "LISTP x", "Returns true if x is a list.", "LISTP :x"),
        "EMPTYP"    to BuiltinInfo(1, "EMPTYP x", "Returns true if x is empty.", "EMPTYP :list"),
        // Turtle state
        "XCOR"      to BuiltinInfo(0, "XCOR", "Returns turtle's current X coordinate.", "PRINT XCOR"),
        "YCOR"      to BuiltinInfo(0, "YCOR", "Returns turtle's current Y coordinate.", "PRINT YCOR"),
        "HEADING"   to BuiltinInfo(0, "HEADING", "Returns turtle's current heading in degrees.", "PRINT HEADING"),
        "PENDOWNP"  to BuiltinInfo(0, "PENDOWNP", "Returns true if the pen is down.", "IF PENDOWNP [PRINT \"drawing]"),
        "SHOWNP"    to BuiltinInfo(0, "SHOWNP", "Returns true if turtle is visible.", "IF SHOWNP [HT]"),
        // Misc
        "LABEL"     to BuiltinInfo(1, "LABEL text", "Write text at current turtle position.", "LABEL \"Hi"),
        "SETLABELHEIGHT" to BuiltinInfo(1, "SETLABELHEIGHT n", "Set the label font size.", "SETLABELHEIGHT 12"),
        "FILL"      to BuiltinInfo(0, "FILL", "Flood-fill from turtle position.", "FILL"),
        "APPLY"     to BuiltinInfo(2, "APPLY proc args", "Apply procedure to argument list.", "APPLY \"PRINT [hello]"),
        "CATCH"     to BuiltinInfo(2, "CATCH tag [body]", "Catch a thrown exception.", "CATCH \"ERROR [RUN :code]"),
        "THROW"     to BuiltinInfo(1, "THROW tag", "Throw an exception.", "THROW \"NOTFOUND"),
        "TRUE"      to BuiltinInfo(0, "TRUE", "The boolean value true.", "IF TRUE [PRINT \"yes]"),
        "FALSE"     to BuiltinInfo(0, "FALSE", "The boolean value false.", "IF FALSE [PRINT \"no]"),
    )

    val KEYWORDS = setOf("TO", "END", "MAKE", "LOCAL", "IF", "IFELSE", "REPEAT", "WHILE", "FOR",
        "STOP", "OUTPUT", "OP", "RUN", "TEST", "IFTRUE", "IFT", "IFFALSE", "IFF", "CATCH", "THROW")

    fun isBuiltin(name: String) = COMMANDS.containsKey(name)
    fun isKeyword(name: String) = KEYWORDS.contains(name)
}
