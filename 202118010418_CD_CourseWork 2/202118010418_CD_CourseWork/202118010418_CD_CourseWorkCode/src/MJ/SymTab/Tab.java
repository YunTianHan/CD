/* MicroJava Symbol Table  (HM 06-12-28)
   ======================
This class manages scopes and inserts and retrieves objects.
*/
package MJ.SymTab;

import java.lang.*;
import MJ.*;

public class Tab {
	public static Scope curScope;	// current scope
	public static int   curLevel;	// nesting level of current scope

	public static Struct intType;	// predefined types
	public static Struct charType;
	public static Struct nullType;
	public static Struct noType;
	public static Obj chrObj;		// predefined objects
	public static Obj ordObj;
	public static Obj lenObj;
	public static Obj noObj;

	private static void error(String msg) {
		Parser.error(msg);
	}

	//------------------ scope management ---------------------

	public static void openScope() {
		Scope s = new Scope();  // create a new scope
		s.outer = curScope;  // set outer scope to current scope
		curScope = s;  // set current scope to new scope
		curLevel++;  // increase current level
	}

	public static void closeScope() {
		curScope = curScope.outer;  // set current scope to outer scope
		curLevel--;  // decrease current level
	}

	//------------- Object insertion and retrieval --------------

	// Create a new object with the given kind, name and type
	// and insert it into the top scope.
	public static Obj insert(int kind, String name, Struct type) {
		//--- create object node
		Obj obj = new Obj(kind, name, type);  // create a new object
		if (kind == Obj.Var)  // if the object is a variable
		{
			obj.adr = curScope.nVars;  // set address to number of variables in current scope
			curScope.nVars++;  // increase number of variables in current scope
			obj.level = curLevel;  // set level to current level
		}
		//--- append object node
		Obj p = curScope.locals, last = null;  // get local objects in current scope
		while (p != null)  // iterate through local objects
		{
			if (p.name.equals(name)) error(name + " declared twice");  // check for duplicate names
			last = p; p = p.next;  // move to next object
		}
		if (last == null) curScope.locals = obj; else last.next = obj;  // append object to local objects
		return obj;  // return the created object
	}

	// Retrieve the object with the given name from the top scope
	public static Obj find(String name) {
		for (Scope s = curScope; s != null; s = s.outer)  // iterate through scopes
			for (Obj p = s.locals; p != null; p = p.next)  // iterate through local objects
				if (p.name.equals(name)) return p;  // return object if name matches
		error(name + " is undeclared");  // error if object not found
		return noObj;  // return no object
	}

	// Retrieve a class field with the given name from the fields of "type"
	public static Obj findField(String name, Struct type) {
		if(type.kind == Struct.Class)  // check if type is a class
		{
			for(Obj p = type.fields; p != null; p = p.next)  // iterate through fields
				if(p.name.equals(name)) return p;  // return field if name matches
			error(name + " is not a field from the type");  // error if field not found
		}
		return noObj;  // return no object
	}

	//---------------- methods for dumping the symbol table --------------

	public static void dumpStruct(Struct type) {
		String kind;
		switch (type.kind) {  // determine kind of type
			case Struct.Int:  kind = "Int  "; break;
			case Struct.Char: kind = "Char "; break;
			case Struct.Arr:  kind = "Arr  "; break;
			case Struct.Class:kind = "Class"; break;
			default: kind = "None";
		}
		System.out.print(kind+" ");  // print kind
		if (type.kind == Struct.Arr) {  // if type is an array
			System.out.print(type.nFields + " (");  // print number of fields
			dumpStruct(type.elemType);  // dump element type
			System.out.print(")");
		}
		if (type.kind == Struct.Class) {  // if type is a class
			System.out.println(type.nFields + "<<");  // print number of fields
			for (Obj o = type.fields; o != null; o = o.next) dumpObj(o);  // dump each field
			System.out.print(">>");
		}
	}

	public static void dumpObj(Obj o) {
		String kind;
		switch (o.kind) {  // determine kind of object
			case Obj.Con:  kind = "Con "; break;
			case Obj.Var:  kind = "Var "; break;
			case Obj.Type: kind = "Type"; break;
			case Obj.Meth: kind = "Meth"; break;
			default: kind = "None";
		}
		System.out.print(kind+" "+o.name+" "+o.val+" "+o.adr+" "+o.level+" "+o.nPars+" (");  // print object details
		dumpStruct(o.type);  // dump object type
		System.out.println(")");
	}

	public static void dumpScope(Obj head) {
		System.out.println("--------------");
		for (Obj o = head; o != null; o = o.next) dumpObj(o);  // dump each object in scope
		for (Obj o = head; o != null; o = o.next)
			if (o.kind == Obj.Meth || o.kind == Obj.Prog) dumpScope(o.locals);  // dump scope of methods and programs
	}

	//-------------- initialization of the symbol table ------------

	public static void init() {  // build the universe
		Obj o;
		curScope = new Scope();
		curScope.outer = null;
		curLevel = -1;

		// create predeclared types
		intType = new Struct(Struct.Int);
		charType = new Struct(Struct.Char);
		nullType = new Struct(Struct.Class);
		noType = new Struct(Struct.None);
		noObj = new Obj(Obj.Var, "???", noType);

		// create predeclared objects
		insert(Obj.Type, "int", intType);
		insert(Obj.Type, "char", charType);
		insert(Obj.Con, "null", nullType);
		chrObj = insert(Obj.Meth, "chr", charType);
		chrObj.locals = new Obj(Obj.Var, "i", intType);
		chrObj.nPars = 1;
		ordObj = insert(Obj.Meth, "ord", intType);
		ordObj.locals = new Obj(Obj.Var, "ch", charType);
		ordObj.nPars = 1;
		lenObj = insert(Obj.Meth, "len", intType);
		lenObj.locals = new Obj(Obj.Var, "a", new Struct(Struct.Arr, noType));
		lenObj.nPars = 1;


		if (noType == null) {
			System.out.println("Error: 'Tab.noType' is null after initialization");
		} else {
			System.out.println("Debug: 'Tab.noType' is initialized properly");
		}
	}
}







