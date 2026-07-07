/* MicroJava Code Generator  (HM 06-12-28)
   ========================
This class holds the code buffer with its access primitives get* and put*.
It also holds methods to load operands and to generate complex instructions
such as assignments and jumps.
*/
package MJ.CodeGen;

import java.io.*;
import MJ.*;
import MJ.SymTab.*;

public class Code {
	public static final int  // instruction codes
		load        =  1,
		load0       =  2,
		load1       =  3,
		load2       =  4,
		load3       =  5,
		store       =  6,
		store0      =  7,
		store1      =  8,
		store2      =  9,
		store3      = 10,
		getstatic   = 11,
		putstatic   = 12,
		getfield    = 13,
		putfield    = 14,
		const0      = 15,
		const1      = 16,
		const2      = 17,
		const3      = 18,
		const4      = 19,
		const5      = 20,
		const_m1    = 21,
		const_      = 22,
		add         = 23,
		sub         = 24,
		mul         = 25,
		div         = 26,
		rem         = 27,
		neg         = 28,
		shl         = 29,
		shr         = 30,
		new_        = 31,
		newarray    = 32,
		aload       = 33,
		astore      = 34,
		baload      = 35,
		bastore     = 36,
		arraylength = 37,
		pop         = 38,
		jmp         = 39,
		jeq         = 40,
		jne         = 41,
		jlt         = 42,
		jle         = 43,
		jgt         = 44,
		jge         = 45,
		call        = 46,
		return_     = 47,
		enter       = 48,
		exit        = 49,
		read        = 50,
		print       = 51,
		bread       = 52,
		bprint      = 53,
		trap		    = 54;
	public static final int  // compare operators
		eq = 0,
		ne = 1,
		lt = 2,
		le = 3,
		gt = 4,
		ge = 5;
	private static int[] inverse = {ne, eq, ge, gt, le, lt};
	private static final int bufSize = 8192;

	private static byte[] buf;	// code buffer
	public static int pc;		// next free byte in code buffer
	public static int mainPc;	// pc of main function (set by parser)
	public static int dataSize;	// length of static data in words (set by parser)

	//--------------- code buffer access ----------------------

	public static void put(int x) {
		if (pc >= bufSize) {
			if (pc == bufSize) Parser.error("program too large");
			pc++;
		} else
			buf[pc++] = (byte)x;
	}

	public static void put2(int x) {
		put(x>>8); put(x);
	}

	public static void put2(int pos, int x) {
		int oldpc = pc; pc = pos; put2(x); pc = oldpc;
	}

	public static void put4(int x) {
		put2(x>>16); put2(x);
	}

	public static int get(int pos) {
		return buf[pos];
	}

	//----------------- instruction generation --------------

	// Load the operand x to the expression stack
	public static void load(Operand x) {
		switch(x.kind){
			case Operand.Con:
				if(0 <= x.val && x.val <= 5)put(const0+x.val);  // load constant
				else if(x.val == -1)put(const_m1);  // load -1 constant
				else{put(const_);put4(x.val);}  // load other constants
				break;
			case Operand.Static:
				put(getstatic);put2(x.adr);break;  // load static variable
			case Operand.Local:
				if(0 <= x.adr && x.adr <= 3)put(load0 + x.adr);  // load local variable
				else {put(load);put(x.adr);}  // load other local variables
				break;
			case Operand.Fld:
				put(getfield);put2(x.adr);break;  // load field
			case Operand.Elem:
				if(x.type == Tab.charType)put(baload);else put(aload);  // load array element
				break;
			case Operand.Stack: break;  // do nothing for stack operand
			default: Parser.error("cannot load this value");  // error for invalid operand
		}
		x.kind = Operand.Stack;  // set operand kind to stack
	}

	// Generate an assignment x = y
	public static void assign(Operand x, Operand y) {
		load(y);  // load operand y
		switch(x.kind){
			case Operand.Con:
				Parser.error("cannot assign a const");  // error for constant assignment
				break;
			case Operand.Static:
				put(putstatic);put2(x.adr);break;  // store static variable
			case Operand.Local:
				if(0 <= x.adr && x.adr <= 3)put(store0 + x.adr);  // store local variable
				else {put(store);put(x.adr);}  // store other local variables
				break;
			case Operand.Fld:
				put(putfield);put2(x.adr);break;  // store field
			case Operand.Elem:
				if(x.type == Tab.charType)put(bastore);else put(astore);  // store array element
				break;
			case Operand.Stack: break;  // do nothing for stack operand
			default: Parser.error("cannot assign this value");  // error for invalid operand
		}
	}

	//------------- jumps ---------------

	// Unconditional jump
	public static void putJump(int adr) {
		put(jmp);  // put jump instruction
		put2(adr);  // put jump address
	}

	// Conditional jump if op is false
	public static void putFalseJump(int op, int adr) {
		put(jeq+inverse[op]);put2(adr);  // put conditional jump instruction
	}

	// patch jump target at adr so that it jumps to the current pc
	public static void fixup(int adr) {
		put2(adr,pc);  // patch jump address
	}

	//------------------------------------

	// initialize code buffer
	public static void init() {
		buf = new byte[bufSize];  // initialize buffer
		pc = 0; mainPc = -1;  // reset pc and mainPc
	}

	// Write the code buffer to the output stream
	public static void write(OutputStream s) {
		int codeSize;
		try {
			codeSize = pc;  // get code size
			Decoder.decode(buf, 0, codeSize);  // decode buffer
			put('M'); put('J');  // put header
			put4(codeSize);  // put code size
			put4(dataSize);  // put data size
			put4(mainPc);  // put mainPc
			s.write(buf, codeSize, pc - codeSize);  // write header
			s.write(buf, 0, codeSize);  // write code
			s.close();  // close stream
		} catch(IOException e) {
			Parser.error("cannot write code file");  // error for writing failure
		}
	}
}



