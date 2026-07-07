/* MicroJava Scanner (HM 06-12-28)
   =================
*/
package MJ;
import java.io.*;
import java.util.Hashtable;

public class Scanner {
	private static final char eofCh = '\u0080';
	private static final char eol = '\n';
	private static final Hashtable<String, Integer> keyword = new Hashtable<String, Integer>();
	private static final int  // token codes
		none      = 0,
		ident     = 1,
		number    = 2,
		charCon   = 3,
		plus      = 4,
		minus     = 5,
		times     = 6,
		slash     = 7,
		rem       = 8,
		eql       = 9,
		neq       = 10,
		lss       = 11,
		leq       = 12,
		gtr       = 13,
		geq       = 14,
		assign    = 15,
		semicolon = 16,
		comma     = 17,
		period    = 18,
		lpar      = 19,
		rpar      = 20,
		lbrack    = 21,
		rbrack    = 22,
		lbrace    = 23,
		rbrace    = 24,
		class_    = 25,
		else_     = 26,
		final_    = 27,
		if_       = 28,
		new_      = 29,
		print_    = 30,
		program_  = 31,
		read_     = 32,
		return_   = 33,
		void_     = 34,
		while_    = 35,
		eof       = 36;
	private static final String key[] = { // sorted list of keywords
		"class", "else", "final", "if", "new", "print",
		"program", "read", "return", "void", "while"
	};
	private static final int keyVal[] = {
		class_, else_, final_, if_, new_, print_,
		program_, read_, return_, void_, while_
	};
	static {
		for (int i = 0; i < key.length; i++)
			keyword.put(key[i], keyVal[i]);
	}

	private static StringBuilder builder; // used to build strings
	private static char ch;			// lookahead character
	public  static int col;			// current column
	public  static int line;		// current line
	private static int pos;			// current position from start of source file
	private static Reader in;  	// source file reader
	private static char[] lex;	// current lexeme (token string)

	//----- ch = next input character
	private static void nextCh() {
		try {
			ch = (char)in.read(); col++; pos++;
			if (ch == eol) {line++; col = 0;}
			else if (ch == '\uffff') ch = eofCh;
		} catch (IOException e) {
			ch = eofCh;
		}
	}

	//--------- Initialize scanner
	public static void init(Reader r) {
		in = new BufferedReader(r);
		lex = new char[64];
		line = 1;
		col = 0;
		nextCh();
	}

	//---------- Return next input token
	public static Token next() {
	// add your code here
		while (ch <= ' ') {
			nextCh();
		}  // skip blanks, tabs, eols

		Token t = new Token();
		t.line = line;
		t.col = col;

		switch (ch) {
			case 'a': case 'b': case 'c': case 'd': case 'e': case 'f': case 'g': case 'h': case 'i': case 'j': case 'k': case 'l': case 'm': case 'n': case 'o': case 'p': case 'q': case 'r': case 's': case 't': case 'u': case 'v': case 'w': case 'x': case 'y': case 'z':
			case 'A': case 'B': case 'C': case 'D': case 'E': case 'F': case 'G': case 'H': case 'I': case 'J': case 'K': case 'L': case 'M': case 'N': case 'O': case 'P': case 'Q': case 'R': case 'S': case 'T': case 'U': case 'V': case 'W': case 'X': case 'Y': case 'Z':
				readName(t); break;
			case '0': case '1': case '2': case '3': case '4': case '5': case '6': case '7': case '8': case '9':
				readNumber(t); break;
			case '\'': readCharCon(t); break;
			case '+': nextCh(); t.kind = plus; break;
			case '-': nextCh(); t.kind = minus; break;
			case '*': nextCh(); t.kind = times; break;
			case '%': nextCh(); t.kind = rem; break;
			case ';': nextCh(); t.kind = semicolon; break;
			case '.': nextCh(); t.kind = period; break;
			case ',': nextCh(); t.kind = comma; break;
			case '(': nextCh(); t.kind = lpar; break;
			case ')': nextCh(); t.kind = rpar; break;
			case '[': nextCh(); t.kind = lbrack; break;
			case ']': nextCh(); t.kind = rbrack; break;
			case '{': nextCh(); t.kind = lbrace; break;
			case '}': nextCh(); t.kind = rbrace; break;
			case eofCh: t.kind = eof; break;  // no nextCh() any more
			case '=': nextCh();
				if (ch == '=') { nextCh(); t.kind = eql; } else t.kind = assign;
				break;
			case '!': nextCh();
				if (ch == '=') { nextCh(); t.kind = neq; } else t.kind = none;
				break;
			case '<': nextCh();
				if (ch == '=') { nextCh(); t.kind = leq; } else t.kind = lss;
				break;
			case '>': nextCh();
				if (ch == '=') { nextCh(); t.kind = geq; } else t.kind = gtr;
				break;
			case '/': nextCh();
				if (ch == '/') {
					do nextCh(); while (ch != '\n' && ch != eofCh);
					return next();
				} else t.kind = slash;
				break;
			default: nextCh(); t.kind = none; break;
		}
		return t;
	}

	 //----- read next input character and convert it to a name
	 private static void readName(Token t) {
		 StringBuilder builder = new StringBuilder();
		 // Read the first letter of the name
		 builder.append(ch);
		 nextCh();

		 // Read further letters and digits
		 while (Character.isLetterOrDigit(ch) || ch == '_') {
			 builder.append(ch);
			 nextCh();
		 }

		 // Store the name in t.string
		 t.string = builder.toString();

		 // Looks up the name in a keyword table (using hashing) if found:t.kind = token number of the keyword;otherwise:t.kind = ident;
		 Integer keywordKind = keyword.get(t.string);
		 if (keywordKind != null) {
			 t.kind = keywordKind;
		 } else {
			 t.kind = ident;
		 }

		 // At the end, ch holds the first character after the name
	 }

	//----- read next input character and convert it to a number
	private static void readNumber(Token t) {
		StringBuilder builder = new StringBuilder();
		// Read the first digit of the number
		builder.append(ch);
		nextCh();

		// Read further digits
		while (Character.isDigit(ch)) {
			builder.append(ch);
			nextCh();
		}

		// Convert the string to a number and store it in t.val
		try {
			t.val = Integer.parseInt(builder.toString());
		} catch (NumberFormatException e) {
			System.out.println("Error line " + t.line + ", col " + t.col + ": " + "Number overflow");
		}

		// Set the token kind to number
		t.kind = number;

		// At the end, ch holds the first character after the number
	}

	//----- read next input character and convert it to a char
	private static void readCharCon(Token t){
		// Set the token kind to charCon
		t.kind = charCon;
		// Create a string builder to build the string
		StringBuilder stringBuilder = new StringBuilder();
		// Read the first character of the char
		stringBuilder.append(ch);
		nextCh();
		// Create a char to store the char
		char c = 0;
		//if the char is an escaped character
		if(ch == '\\')
		{
			stringBuilder.append(ch);
			nextCh();
            c = switch (ch) {
                case 't' -> '\t';
                case 'r' -> '\r';
                case 'n' -> '\n';
                default -> ch;
            };
			stringBuilder.append(ch);
		} else if(Character.isLetter(ch)) {
			c = ch;
			stringBuilder.append(ch);
		}
		// Set the token string to the string builder
		nextCh();
		stringBuilder.append(ch);
		t.string = stringBuilder.toString();
		// Check if the char is valid and set the token value or print an error message
		if((t.string.charAt(0) != '\'' || !t.string.endsWith("'")) || (t.string.length() == 4 && t.string.charAt(1) != '\\'))
		{
			System.out.println("Error line " + t.line + ", col " + t.col + ": " + "Invalid character constant");
		} else
			t.val = (int) c;
		nextCh();
	}
}







