package rs.ac.bg.etf.pp1;


import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemAnalyzer extends VisitorAdaptor {
	//FINAL
	private boolean errorDetected = false;
	Logger log = Logger.getLogger(getClass());
	private Obj currentProgam;
	private Struct currType;
	private int conVal;
	private Struct conType;
	private Struct boolType = Tab.find("bool").getType();
	private boolean mainHappend = false;
	private Obj currMeth;
	Obj currEnum = null;
	int nextEnumVal = 0;
	private boolean retHappened;
	private boolean length;
	private String name_IdOrLen;
	int nVars;
	private Obj mainMethod;



	public void report_error(String message, SyntaxNode info) {
		errorDetected  = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	public boolean passed() {
		return !errorDetected;
	}
	
	private boolean isIntLike(Struct s) {
	    return s.equals(Tab.intType) || s.getKind() == Struct.Enum;
	}
	
	private boolean isEnumInt(Struct dest, Struct src) {
		return dest.getKind() == Struct.Enum && src.getKind() == Struct.Int
				|| dest.getKind() == Struct.Int && src.getKind() == Struct.Enum
				|| dest.getKind() == Struct.Enum && src.getKind() == Struct.Enum;
	}
	
//	private boolean isEnumIntOkay(Struct dest, Struct src) {
//		if (src.getKind() == Struct.Int && dest.getKind() == Struct.Enum) {
//			return false;
//		}
//		return true;
//	}

	
	
	@Override
	public void visit(ProgName pn) {
		currentProgam = Tab.insert(Obj.Prog, pn.getI1(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Program program) {
		nVars = Tab.currentScope().getnVars();
		Tab.chainLocalSymbols(currentProgam);
		Tab.closeScope();
		currentProgam = null;
		
		if(!mainHappend)
			report_error("Program nema main", program);
	}

	
	@Override
	public void visit(Type type) {
		Obj typeObj = Tab.find(type.getI1());
		if(typeObj == Tab.noObj) {
			report_error("Tip podatka ne postoji: " + type.getI1(), type);
			type.struct = currType = Tab.noType;
		}
		else if(typeObj.getKind() != Obj.Type) {
			report_error("Neadekvatan tip podatka: " + type.getI1(), type);
			type.struct = currType = Tab.noType;
		}
		else
			type.struct = currType = typeObj.getType();
	}
	
	@Override
	public void visit(Constant_n con_n) {
		conVal = con_n.getN1();
		conType = Tab.intType;
	}
	
	@Override
	public void visit(Constant_c con_c) {
		conVal = con_c.getC1();
		conType = Tab.charType;
	}
	
	@Override
	public void visit(Constant_b con_b) {
		conVal = con_b.getB1();
		conType = boolType;
	}
	
	@Override
	public void visit(ConDecl cDecl) {
		Obj conObj = Tab.find(cDecl.getI1());
		if(conObj != Tab.noObj) {
			report_error("Dvostruka definicija konstante: " + cDecl.getI1(), cDecl);
		}
		else {
			if(conType.assignableTo(currType)) {
				conObj = Tab.insert(Obj.Con, cDecl.getI1(), currType);
				conObj.setAdr(conVal);
			}
			else {
				report_error("Neadekvatna dodjeela konstanti: " + cDecl.getI1(), cDecl);
			}
		}
	}
	
	@Override
	public void visit(VarDecl_var varDecl_var) {
		Obj varObj = null;
		if(currMeth == null)
			varObj = Tab.find(varDecl_var.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDecl_var.getI1());
		
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDecl_var.getI1(), currType);
		}
		else{
			report_error("Dvostruka definicija, promjenljiva: " + varDecl_var.getI1(), varDecl_var);
		}
	}
	
	@Override
	public void visit(VarDecl_arr varDecl_arr) {
		Obj varObj = null;
		if(currMeth == null)
			varObj = Tab.find(varDecl_arr.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDecl_arr.getI1());
		
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDecl_arr.getI1(), new Struct(Struct.Array, currType));
		}
		else{
			report_error("Dvostruka definicija, promjenljiva: " + varDecl_arr.getI1(), varDecl_arr);
		}
	}
	
		public void visit(EnumName en) {
			Obj obj = Tab.currentScope().findSymbol(en.getI1());
			if (obj != null) {
				report_error("Greska na liniji " + en.getLine() + ": vec postoji ime " + en.getI1() + " deklarisano.", null);
			} else {
				currEnum = Tab.insert(Obj.Type, en.getI1(), new Struct(Struct.Enum));
				nextEnumVal = 0;
				Tab.openScope();
			}
		}
		
		private boolean enumContains(Integer val) {
			for (Obj valObj : Tab.currentScope().values()) {
				if (valObj.getAdr() == val) {
					return true;
				}
			}
			return false;
		}
		
		public void visit(EnumPart_explicit enumExp) {
			Obj obj = Tab.currentScope().findSymbol(enumExp.getI1());
			if (obj != null) {
				report_error("Greska na liniji " + enumExp.getLine() + ": vec postoji enum konstanta " + currEnum.getName() + "." + enumExp.getI1(), null);
			} else {
				if (enumContains(enumExp.getN2())) {
					report_error("Greska na liniji " + enumExp.getLine() + ": ne moze se dodeliti eksplicitna vrijednost " + enumExp.getI1() + " konstanti " + currEnum.getName() + "." + enumExp.getI1() + " jer vec postoji", null);
				}
				Obj currentEnumConst = Tab.insert(Obj.Con, enumExp.getI1(), Tab.intType);
				currentEnumConst.setAdr(enumExp.getN2());
				nextEnumVal = enumExp.getN2() + 1;
			}
		}
		
		public void visit(EnumPart_implicit enumImpl) {
			Obj obj = Tab.currentScope().findSymbol(enumImpl.getI1());
			if (obj != null) {
				report_error("Greska na liniji " + enumImpl.getLine() + ": vec postoji enum konstanta " + currEnum.getName() + "." + enumImpl.getI1(), null);
			
			} else {
				if (enumContains(nextEnumVal)) {
					
					report_error("Greska na liniji " + enumImpl.getLine() + ": ne moze se dodeliti implicitna vrijednost " + nextEnumVal + " konstanti " + currEnum.getName() + "." + enumImpl.getI1() + " jer vec postoji", null);
				}
				Obj currentEnumConst = Tab.insert(Obj.Con, enumImpl.getI1(), Tab.intType);
				currentEnumConst.setAdr(nextEnumVal);
				++nextEnumVal;
			}
		}
		
		public void visit(EnumDecl enumDecl) {
			currEnum.getType().setMembers(Tab.currentScope().getLocals());
			Tab.closeScope();
			currEnum = null;
		}
		
	

	
	@Override
	public void visit(MethRetName_void mran_void) {
		mran_void.obj = currMeth = Tab.insert(Obj.Meth, mran_void.getI1(), Tab.noType);
		Tab.openScope();
			
		if(mran_void.getI1().equalsIgnoreCase("main"))
			mainMethod = currMeth;
			mainHappend = true;
	}
		
	@Override
	public void visit(MethRetName_type mran_type) {
		mran_type.obj = currMeth = Tab.insert(Obj.Meth, mran_type.getI2(), currType);
		Tab.openScope();
	}

	
	@Override
	public void visit(MethodDecl methodDecl) {
		Tab.chainLocalSymbols(currMeth);
		Tab.closeScope();
		
		if(currMeth.getType() != Tab.noType && !retHappened)
			report_error("Ne postoji return unutar metode: " + currMeth.getName(), methodDecl);
		
		currMeth = null;
		retHappened = false;
	}
	
	@Override
	public void visit(FormPar_var fp_var) {
		Obj fpObj = null;
		if(currMeth == null)
			report_error("Semanticka greska.", fp_var);
		else
			fpObj = Tab.currentScope().findSymbol(fp_var.getI2());
		
		if(fpObj == null || fpObj == Tab.noObj) {
			fpObj = Tab.insert(Obj.Var, fp_var.getI2(), currType);
			fpObj.setFpPos(1);
			currMeth.setLevel(currMeth.getLevel() + 1);
		}
		else{
			report_error("Dvostruka definicija formalnog parametra: " + fp_var.getI2(), fp_var);
		}
	}
	
	@Override
	public void visit(FormPar_array fp_array) {
		Obj varObj = null;
		if(currMeth == null)
			report_error("Semanticka greska.", fp_array);
		else
			varObj = Tab.currentScope().findSymbol(fp_array.getI2());
		
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, fp_array.getI2(), new Struct(Struct.Array, currType));
			varObj.setFpPos(1);
			currMeth.setLevel(currMeth.getLevel() + 1);
		}
		else{
			report_error("Dvostruka definicija formalnog parametra: " + fp_array.getI2(), fp_array);
		}
	}
	
	@Override
	public void visit(Designator_var des_var) {
		Obj varObj = Tab.find(des_var.getI1());
		if (varObj.getKind() == Obj.Var || varObj.getKind() == Obj.Con) {

	        report_info(
	            "Pronadjen simbol: " + varObj.getName() + ", tipa: " + varObj.getKind(),
	            des_var
	        );
	    }
		if(varObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promjenljivi: " + des_var.getI1(), des_var);
			des_var.obj = Tab.noObj;
		}
		else if(varObj.getKind() != Obj.Var && varObj.getKind() != Obj.Con && varObj.getKind() != Obj.Meth && varObj.getKind() != Obj.Type) {
			report_error("Neadekvatna promjenljiva: " + des_var.getI1(), des_var);
			des_var.obj = Tab.noObj;
		}
		else {
			des_var.obj = varObj;
		}
	}
	
	@Override
	public void visit(DesArrayName desArrayName) {
		Obj arrObj = Tab.find(desArrayName.getI1());
		if(arrObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promjenljivi niza: " + desArrayName.getI1(), desArrayName);
			desArrayName.obj = Tab.noObj;
		}
		else if(arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array) {
			report_error("Neadekvatna promjenljiva niza: " + desArrayName.getI1(), desArrayName);
			desArrayName.obj = Tab.noObj;
		}
		else {
			desArrayName.obj = arrObj;
		}
	}
	
	@Override
	public void visit(Designator_elem des_elem) {
		Obj arrObj = des_elem.getDesArrayName().obj;
		Struct idx = des_elem.getExpr().struct;
		if (!isIntLike(idx)) {
		    report_error("Indeksiranje sa vrijednosti koja nije int tipa.", des_elem);
		    des_elem.obj = Tab.noObj;
		}

		if(arrObj == Tab.noObj)
			des_elem.obj = Tab.noObj;
		
		else {
			des_elem.obj = new Obj(Obj.Elem, arrObj.getName() + "[INDEX]", arrObj.getType().getElemType());
		}
	}
	
	@Override
	public void visit(IdOrLen_id idOrLen) {
		idOrLen.obj = new Obj(Obj.Var, "idOrLen", new Struct(Struct.Int));
		idOrLen.obj.setFpPos(1);
		name_IdOrLen = idOrLen.getI1();
	}
	
	@Override
	public void visit(IdOrLen_len idOrLen) {

		idOrLen.obj = new Obj(Obj.Var, "idOrLen", new Struct(Struct.Int));
		idOrLen.obj.setFpPos(5);
		name_IdOrLen = "length";
	}
	
	
	@Override
	public void visit(Designator_dot des_dot) {
	    Obj left = des_dot.getDesignator().obj;

	    if (left == null || left == Tab.noObj) {
	        des_dot.obj = Tab.noObj;
	        return;
	    }

	    Struct leftType = left.getType();
	    String name = name_IdOrLen;

	    if (leftType.getKind() == Struct.Enum) {
	        Obj member = leftType.getMembersTable().searchKey(name);

	        if (member == null) {
	            report_error("Enum " + left.getName() +
	                         " nema konstantu " + name, des_dot);
	            des_dot.obj = Tab.noObj;
	        } else {
	            des_dot.obj = member; 
	        }
	        return;
	    }

	    if (leftType.getKind() == Struct.Array) {
	        if (!"length".equals(name)) {
	            report_error("Niz nema polje " + name, des_dot);
	            des_dot.obj = Tab.noObj;
	        } else {
	            // fabricate constant length object
//	            d.obj = new Obj(
//	                Obj.Con,
//	                left.getName() + ".length",
//	                Tab.intType
//	            );
	        	des_dot.obj = left; 
	        	

	        }
	        return;
	    }

	    report_error("Pristup clanu nije dozvoljen za tip", des_dot);
	    des_dot.obj = Tab.noObj;
	}
	
	
	
		@Override
		public void visit(FactorSub_n fs_n) {
			fs_n.struct = Tab.intType;
		}
		
		@Override
		public void visit(FactorSub_c fs_c) {
			fs_c.struct = Tab.charType;
		}
		
		@Override
		public void visit(FactorSub_b fs_b) {
			fs_b.struct = boolType;
		}
		
//		@Override 
//		public void visit(FactorSub_var factorSub_var) {
//		    Obj obj = factorSub_var.getDesignator().obj;
//
//		    if (obj == null || obj == Tab.noObj) {
//		        factorSub_var.struct = Tab.noType;
//		        return;
//		    }
//
//		    factorSub_var.struct = obj.getType();
//		}
		
		@Override
		public void visit(FactorSub_var f) {
		    Designator d = f.getDesignator();
		    Obj o = d.obj;

		    if (o == null || o == Tab.noObj) {
		        f.struct = Tab.noType;
		        return;
		    }

		    if (d instanceof Designator_dot &&
		        ((Designator_dot)d).getIdOrLen().obj.getFpPos() == 5) {
		        f.struct = Tab.intType;
		    } else {
		        f.struct = o.getType();
		    }
		}


		
		@Override
		public void visit(FactorSub_meth fs_meth) {
			if(fs_meth.getDesignator().obj.getKind() != Obj.Meth) {
				report_error("Poziv neadekvatne metode: " + fs_meth.getDesignator().obj.getName(), fs_meth);
				fs_meth.struct = Tab.noType;
			}
			else
				fs_meth.struct = fs_meth.getDesignator().obj.getType();
		}
		
		@Override
		public void visit(FactorSub_new_arr fs_array) {
			if(!fs_array.getExpr().struct.equals(Tab.intType)) {
				report_error("Velicina niza nije int tipa.", fs_array);
				fs_array.struct = Tab.noType;
			}
			else
				fs_array.struct = new Struct(Struct.Array, currType);
				
		}
		
		@Override
		public void visit(FactorSub_expr fs_expr) {
			fs_expr.struct = fs_expr.getExpr().struct;
		}
		
		@Override
		public void visit(Factor factor) {
			if(factor.getUnary() instanceof Unary_m) {
				if (isIntLike(factor.getFactorSub().struct))
					factor.struct = Tab.intType;
				else {
					report_error("Negacija vrijednosti koje nisu int tipa.", factor);
					factor.struct = Tab.noType;
				}
			}
			else
				factor.struct = factor.getFactorSub().struct;
		}
		
		@Override
		public void visit(MulopFactorList_fact mfl_factor) {
			mfl_factor.struct = mfl_factor.getFactor().struct;
		}
		
		@Override
		public void visit(MulopFactorList_mul mfl_mul) {
			Struct left = mfl_mul.getMulopFactorList().struct;
			Struct right = mfl_mul.getFactor().struct;
			if (isIntLike(left) && isIntLike(right))
				mfl_mul.struct = Tab.intType;
			else {
				report_error("Mulop operacija vrijednosti koje nisu int tipa.", mfl_mul);
				mfl_mul.struct = Tab.noType;
			}
		}
		
		@Override
		public void visit(Term term) {
			term.struct = term.getMulopFactorList().struct;
		}
		
		@Override
		public void visit(AddopTermList_term atl_term) {
			atl_term.struct = atl_term.getTerm().struct;
		}
		
		@Override
		public void visit(AddopTermList_add atl_add) {
			Struct te = atl_add.getAddopTermList().struct;
			
			Struct t = atl_add.getTerm().struct;
//			Struct left = atl_add.getAddopTermList().struct;
//			Struct right = atl_add.getTerm().struct;
			if ((te.equals(t) && te == Tab.intType) || isEnumInt(te, t))//if (isIntLike(left) && isIntLike(right))
				atl_add.struct = te;
			else {
				report_error("Addop operacija vrijednosti koje nisu int tipa.", atl_add);
				atl_add.struct = Tab.noType;
			}
		}
		
		@Override
		public void visit(Expr_addop expr_addop) {
			expr_addop.struct = expr_addop.getAddopTermList().struct;
		}
		
		@Override
		public void visit(CondFact_exp cf_exp) {
		    // plain expression as condition
		    if (!cf_exp.getAddopTermList().struct.equals(boolType)) {
		        report_error("Uslov u ternarnom operatoru nije bool tipa.", cf_exp);
		        cf_exp.struct = Tab.noType;
		    } else {
		        cf_exp.struct = boolType;
		    }
		}
		
//		@Override
//		public void visit(CondFact_relop condFact_relop) {
//		    Struct left = condFact_relop.getAddopTermList().struct;
//		    Struct right = condFact_relop.getAddopTermList1().struct;
//
//		    if (!left.compatibleWith(right)) {
//		        report_error("Neuskladjeni tipovi u relacijskoj operaciji.", condFact_relop);
//		        condFact_relop.struct = Tab.noType;
//		    } else {
//		        condFact_relop.struct = boolType;
//		    }
//		}
		
		@Override
		public void visit(CondFact_relop cf_relop) {
		    Struct left = cf_relop.getAddopTermList().struct;
		    Struct right = cf_relop.getAddopTermList1().struct;

		    // allow int, enum, char comparisons
		    boolean ok =
		        left.compatibleWith(right) ||
		        isEnumInt(left, right);

		    if (!ok) {
		        report_error("Neuskladjeni tipovi u relacijskoj operaciji.", cf_relop);
		        cf_relop.struct = Tab.noType;
		    } else {
		        cf_relop.struct = boolType;
		    }
		}


		@Override
		public void visit(Expr_cond expr_cond) {

		    if (!expr_cond.getCondFact().struct.equals(boolType)) {
		        report_error("Uslov ternarnog operatora nije bool.", expr_cond);
		        expr_cond.struct = Tab.noType;
		        return;
		    }

		    Struct thenType = expr_cond.getThen().getExpr().struct;
		    Struct elseType = expr_cond.getElse().getExpr().struct;

		    if (!thenType.equals(elseType)) {
		        report_error("Drugi i treci izraz u ?: moraju biti istog tipa.", expr_cond);
		        
		        expr_cond.struct = Tab.noType;
		        return;
		    }

		    expr_cond.struct = thenType;
		}


		@Override
		public void visit(DesignatorStatement_equals s) {
			int kind = s.getDesignator().obj.getKind();
			Struct desStruct = s.getDesignator().obj.getType();
			Struct exprStruct = s.getExpr().struct;
			if (!(kind == Obj.Var || kind == Obj.Elem)) {
				report_error("Greska na liniji " + s.getLine() + ": destinacija dodjele vrijednosti mora biti promjenljiva ili element niza", null);
			} else if (!s.getExpr().struct.assignableTo(s.getDesignator().obj.getType())) {
		
				if (isEnumInt(desStruct, exprStruct)) {
					
				} else {
					Struct type = s.getExpr().struct;
					if (type.getKind() == Struct.Array && name_IdOrLen.equals("length")) {
						name_IdOrLen = null;
						return;
					}else
						report_error("Greska na liniji " + s.getLine() + ": nekompatibilni tipovi u dodjeli: " + desStruct.getKind() +" i " + exprStruct.getKind(), null);
				}
			}
		}


		
		@Override
		public void visit(DesignatorStatement_inc ds_inc) {
			int kind = ds_inc.getDesignator().obj.getKind();
			if(kind != Obj.Var && kind != Obj.Elem) 
				
				report_error("Inkrement neadekvatne promjenljive: " + ds_inc.getDesignator().obj.getName(), ds_inc);
			else if (!isIntLike(ds_inc.getDesignator().obj.getType()))
				report_error("Inkrement promjenljive koja nije int tipa: " + ds_inc.getDesignator().obj.getName(), ds_inc);
		}
		
		@Override
		public void visit(DesignatorStatement_dec ds_dec) {
			int kind = ds_dec.getDesignator().obj.getKind();
			if(kind != Obj.Var && kind != Obj.Elem) 
				report_error("Dekrement neadekvatne promjenljive: " + ds_dec.getDesignator().obj.getName(), ds_dec);
			else if(!ds_dec.getDesignator().obj.getType().equals(Tab.intType))
				report_error("Dekrement promjenljive koja nije int tipa: " + ds_dec.getDesignator().obj.getName(), ds_dec);
		}
		
		@Override
		public void visit(DesignatorStatement_ap ds_ap) {
			if(ds_ap.getDesignator().obj.getKind() != Obj.Meth)
				report_error("Nije pozvana odgovarajuca metoda: " + ds_ap.getDesignator().obj.getName(), ds_ap);
		}
		
		@Override
		public void visit(SingleStatement_rd ss_rd) {
			int kind = ss_rd.getDesignator().obj.getKind();
			Struct type = ss_rd.getDesignator().obj.getType();
			if(kind != Obj.Var && kind != Obj.Elem)
				report_error("Read operacija neadekvatne promjenljive: " + ss_rd.getDesignator().obj.getName(), ss_rd);
			else if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType))
				report_error("Read operacija sa parametrima koji nisu int|char|array|bool tipa: " + ss_rd.getDesignator().obj.getName(), ss_rd);
		}

		
		@Override
		public void visit(SingleStatement_pr1 ss_print1) {
		    Struct type = ss_print1.getExpr().struct;

		    if (!isIntLike(type)
		        && !type.equals(Tab.charType)
		        && !type.equals(boolType)
		        && type.getKind() != Struct.Array) {

		        report_error("Print operacija sa parametrima koji nisu int|char|array|bool tipa", ss_print1);
		    }
		}

		@Override
		public void visit(SingleStatement_pr2 ss_print2) {
		    Struct type = ss_print2.getExpr().struct;

		    if (!isIntLike(type)
		        && !type.equals(Tab.charType)
		        && !type.equals(boolType)
		        && type.getKind() != Struct.Array) {

		        report_error("Print operacija sa parametrima koji nisu int|char|array|bool tipa", ss_print2);
		    }
		}

		@Override
		public void visit(SingleStatement_ret1 ss_return1) {
			retHappened = true;
		}
		
		@Override
		public void visit(SingleStatement_ret2 ss_return2) {
			retHappened = true;
		}

		
		
	
}
