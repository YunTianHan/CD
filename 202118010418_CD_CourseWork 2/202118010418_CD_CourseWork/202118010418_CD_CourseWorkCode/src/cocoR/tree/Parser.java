package cocoR.tree;

public class Parser {
	public static final int _EOF = 0;
	public static final int _ident = 1;
	public static final int maxT = 4;

	static final boolean _T = true;
	static final boolean _x = false;
	static final int minErrDist = 2;

	public Token t;    // last recognized token
	public Token la;   // lookahead token
	int errDist = minErrDist;
	
	public Scanner scanner;
	public Errors errors;

	class Node {
	String name;
	Node left, right;
}
//print method
void print(Node n, int level) {
//Output the corresponding space according to the level  t is four spaces of tab    æ ¹æ®ç­çº§ è¾åº ç¸åºç ç©ºæ ¼ \t å°±æ¯tab åä¸ªç©ºæ ¼
    for (int i = 0; i < level; i++){
        System.out.print("\t");
    }
//  print node name                                                                      è¾åºå½åç»ç¹åå­
	System.out.print("(" + n.name);
//	if left node and right node is not null, () is also node, it is empty node      å¦æå·¦å³ç»ç¹ä¸ä¸ºnullï¼æ³¨æï¼è¿é() ä¹ç®ç»ç¹ï¼ç®æ¯ç©ºç»ç¹ä½ä¸æ¯null
	if (n.left != null && n.right != null){
//Enter and call left and right node                           	åè½¦å¹¶éå½è°ç¨ å·¦ç»ç¹åå³ç»ç¹
	    System.out.println();
		print(n.left, level+1);
		print(n.right, level+1);
//enter		                                                      è¿éæ¯å³æ¬å·åé¢ç åè½¦
        for (int i = 0; i < level; i++){
            System.out.print("\t");
        }
	}
//out put enter and \n                                           	è¾åºåè½¦ï¼æ¢è¡ï¼over
	System.out.print(")");
	System.out.println();
}

//difne CHaracters                                          å®ä¹å­ç¬¦é


	public Parser(Scanner scanner) {
		this.scanner = scanner;
		errors = new Errors();
	}

	void SynErr (int n) {
		if (errDist >= minErrDist) errors.SynErr(la.line, la.col, n);
		errDist = 0;
	}

	public void SemErr (String msg) {
		if (errDist >= minErrDist) errors.SemErr(t.line, t.col, msg);
		errDist = 0;
	}
	
	void Get () {
		for (;;) {
			t = la;
			la = scanner.Scan();
			if (la.kind <= maxT) {
				++errDist;
				break;
			}

			la = t;
		}
	}
	
	void Expect (int n) {
		if (la.kind==n) Get(); else { SynErr(n); }
	}
	
	boolean StartOf (int s) {
		return set[s][la.kind];
	}
	
	void ExpectWeak (int n, int follow) {
		if (la.kind == n) Get();
		else {
			SynErr(n);
			while (!StartOf(follow)) Get();
		}
	}
	
	boolean WeakSeparator (int n, int syFol, int repFol) {
		int kind = la.kind;
		if (kind == n) { Get(); return true; }
		else if (StartOf(repFol)) return false;
		else {
			SynErr(n);
			while (!(set[syFol][kind] || set[repFol][kind] || set[0][kind])) {
				Get();
				kind = la.kind;
			}
			return StartOf(syFol);
		}
	}
	
	void Tree() {
		Node rootNode; 
		rootNode = Node();
		print(rootNode, 0); 
	}

	Node  Node() {
		Node  node;
		Expect(2);
		node = new Node(); node.name = ""; 
		if (la.kind == 1) {
			Get();
			node.name = t.val; 
			if (la.kind == 2) {
				node.left = Node();
				node.right = Node();
			}
		}
		Expect(3);
		return node;
	}



	public void Parse() {
		la = new Token();
		la.val = "";		
		Get();
		Tree();
		Expect(0);

	}

	private static final boolean[][] set = {
		{_T,_x,_x,_x, _x,_x}

	};
} // end Parser


class Errors {
	public int count = 0;                                    // number of errors detected
	public java.io.PrintStream errorStream = System.out;     // error messages go to this stream
	public String errMsgFormat = "-- line {0} col {1}: {2}"; // 0=line, 1=column, 2=text
	
	protected void printMsg(int line, int column, String msg) {
		StringBuffer b = new StringBuffer(errMsgFormat);
		int pos = b.indexOf("{0}");
		if (pos >= 0) { b.delete(pos, pos+3); b.insert(pos, line); }
		pos = b.indexOf("{1}");
		if (pos >= 0) { b.delete(pos, pos+3); b.insert(pos, column); }
		pos = b.indexOf("{2}");
		if (pos >= 0) b.replace(pos, pos+3, msg);
		errorStream.println(b.toString());
	}
	
	public void SynErr (int line, int col, int n) {
		String s;
		switch (n) {
			case 0: s = "EOF expected"; break;
			case 1: s = "ident expected"; break;
			case 2: s = "\"(\" expected"; break;
			case 3: s = "\")\" expected"; break;
			case 4: s = "??? expected"; break;
			default: s = "error " + n; break;
		}
		printMsg(line, col, s);
		count++;
	}

	public void SemErr (int line, int col, String s) {	
		printMsg(line, col, s);
		count++;
	}
	
	public void SemErr (String s) {
		errorStream.println(s);
		count++;
	}
	
	public void Warning (int line, int col, String s) {	
		printMsg(line, col, s);
	}
	
	public void Warning (String s) {
		errorStream.println(s);
	}
} // Errors


class FatalError extends RuntimeException {
	public static final long serialVersionUID = 1L;
	public FatalError(String s) { super(s); }
}
