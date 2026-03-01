package rs.ac.bg.etf.pp1;


import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;

import java.util.Stack;



public class CodeGenerator extends VisitorAdaptor {
	
	private int mainPC;
	private Obj potentialArray;


	
	public int getmainPc() {
		return this.mainPC;
	}
	
	
	

private void initializePredeclaredMethods() {
        Obj ordMethod = Tab.find("ord");
        Obj chrMethod = Tab.find("chr");
        ordMethod.setAdr(Code.pc);
        chrMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.exit);
        Code.put(Code.return_);
 
        Obj lenMethod = Tab.find("len");
        lenMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.arraylength);
        Code.put(Code.exit);
        Code.put(Code.return_);
 
    }
	
	CodeGenerator() {
		this.initializePredeclaredMethods();
	}
	
	@Override
	public void visit(Program p) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	

	
	@Override
	public void visit(MethRetName_type mran_type) {
		mran_type.obj.setAdr(Code.pc);
		if(mran_type.getI2().equalsIgnoreCase("main"))
			this.mainPC = Code.pc;
		
		Code.put(Code.enter);
		Code.put(mran_type.obj.getLevel()); 
		Code.put(mran_type.obj.getLocalSymbols().size()); 
		
	}
	
	@Override
	public void visit(MethRetName_void mran_void) {
		mran_void.obj.setAdr(Code.pc);
		if(mran_void.getI1().equalsIgnoreCase("main"))
			this.mainPC = Code.pc;
		
		Code.put(Code.enter);
		Code.put(mran_void.obj.getLevel()); 
		
		Code.put(mran_void.obj.getLocalSymbols().size()); 
	}
	
	@Override
	public void visit(MethodDecl methodDecl) {
		Code.put(Code.exit);
		Code.put(Code.return_);
	}
	
	@Override
	public void visit(DesignatorStatement_ap ds_ap) {
		int offset = ds_ap.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		
		Code.put2(offset);
		
		if(ds_ap.getDesignator().obj.getType() != Tab.noType)
			Code.put(Code.pop);
	}
	
	@Override
	public void visit(FactorSub_meth fs_meth) {
		int offset = fs_meth.getDesignator().obj.getAdr() - Code.pc;
		Code.put(Code.call);
		
		Code.put2(offset);
	}
	
//	@Override
//	public void visit(FactorSub_meth factorSub_meth) {
//		int offset = factorSub_meth.getDesignator().obj.getAdr() - Code.pc;
//		Code.put(Code.call);
//		Code.put2(offset);
//	}
	
	@Override
	public void visit(DesignatorStatement_equals ds_assign) {
		
		Code.store(ds_assign.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_inc ds_inc) {
		if(ds_inc.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(ds_inc.getDesignator().obj);
		Code.loadConst(1);
		
		Code.put(Code.add);
		
		Code.store(ds_inc.getDesignator().obj);
	}
	
	@Override
	public void visit(DesignatorStatement_dec ds_dec) {
		if(ds_dec.getDesignator().obj.getKind() == Obj.Elem)
			Code.put(Code.dup2);
		Code.load(ds_dec.getDesignator().obj);
		Code.loadConst(1);
		Code.put(Code.sub);
		
		Code.store(ds_dec.getDesignator().obj);
	}
	

		@Override
		public void visit(SingleStatement_pr1 ss_print1) {
			Code.loadConst(0);

			if(ss_print1.getExpr().struct.equals(Tab.charType))
				Code.put(Code.bprint);
			else
				Code.put(Code.print);
			
		}
		
		@Override
		public void visit(SingleStatement_pr2 ss_print2) {
			Code.loadConst(ss_print2.getN2());

			if(ss_print2.getExpr().struct.equals(Tab.charType))
				Code.put(Code.bprint);
			else
				Code.put(Code.print);
			
		}
		
		@Override
		public void visit(SingleStatement_ret1 ss_return1) {
			Code.put(Code.exit);
			Code.put(Code.return_);
		}
		
		@Override
		public void visit(SingleStatement_ret2 ss_return2) {
			Code.put(Code.exit);
			Code.put(Code.return_);
		}

		
		@Override
		public void visit(SingleStatement_rd ss_read) {
			if(ss_read.getDesignator().obj.getType().equals(Tab.charType))
				Code.put(Code.bread);
			else
				Code.put(Code.read);
			
			Code.store(ss_read.getDesignator().obj);
		}
		
		
		
//		@Override
//		public void visit(Expr e) {
//			if (e.getParent() instanceof Expr_cond) {
//				if (else_ == 0) {
//					else_ = 1;
//					Code.putJump(0);
//					skipElse = Code.pc - 2;
//					int skipThen = falseJumps.pop();
//					Code.fixup(skipThen);
//				}else {
//					else_ = 0;
//				}
//			}
//		}
		
		@Override
		public void visit(AddopTermList_add atl_add) {
			if(atl_add.getAddop() instanceof Addop_plus)
				Code.put(Code.add);
			else if(atl_add.getAddop() instanceof Addop_minus)
				
				Code.put(Code.sub);
		}
		
		@Override
		public void visit(MulopFactorList_mul mfl_mul) {
			if(mfl_mul.getMulop() instanceof Mulop_mul)
				Code.put(Code.mul);
			else if(mfl_mul.getMulop() instanceof Mulop_div)
				Code.put(Code.div);
			else if(mfl_mul.getMulop() instanceof Mulop_rem)
				Code.put(Code.rem);
		}
		
		@Override
		public void visit(Factor factor) {
			if(factor.getUnary() instanceof Unary_m)
				Code.put(Code.neg);
		}
		
		
		@Override
		public void visit(FactorSub_n fs_n) {
			Code.loadConst(fs_n.getN1());
		}
		
		@Override
		public void visit(FactorSub_c fs_c) {
			Code.loadConst(fs_c.getC1());
		}
		
		@Override
		public void visit(FactorSub_b fs_b) {
			Code.loadConst(fs_b.getB1());
		}
		
//		@Override
//		public void visit(FactorSub_var factorSub_var) {
//			Code.load(factorSub_var.getDesignator().obj);
//		}

		@Override
		public void visit(FactorSub_var f) {
		    Designator d = f.getDesignator();
		    Code.load(f.getDesignator().obj);
		    
		    
		    if (d instanceof Designator_dot && ((Designator_dot) d).getIdOrLen().obj.getFpPos() == 5) {
		        Code.put(Code.arraylength);
		        
		        return;
		    }

		   
		}

		
		@Override
		public void visit(FactorSub_new_arr fs_new_array) {

			Code.put(Code.newarray);
			if(fs_new_array.getType().struct.equals(Tab.charType))
				Code.put(0);
			else
				Code.put(1);
		}
		
		
		@Override
		public void visit(DesArrayName desArrayName) {
			Code.load(desArrayName.obj);
		}
		
		@Override
		public void visit(Designator_var des_var) {
			potentialArray = Tab.find(des_var.getI1());
		}

		
//		@Override
//		public void visit(Designator_rec d) {
//		    Obj obj = d.obj;
//		    
//	        //Code.put(Code.arraylength);
//
//		    // only for synthetic .length
//		    if (obj != null) {
//
//		    	Code.load(d.getDesignator().obj);
//		        // array reference is ALREADY on stack
//		    	//Code.load(d.getDesignator().obj);
//		    	
//		    }
//		}

		
		private Stack<Integer> skipThen = new Stack<>();
		private Stack<Integer> skipElse = new Stack<>();
		
		private int codeRelOp(Relop relop) {
			if(relop instanceof Relop_eq)
				return Code.eq;
			else if(relop instanceof Relop_lt)
				return Code.lt;
			else if(relop instanceof Relop_le)
				return Code.le;
			else if(relop instanceof Relop_ne)
				return Code.ne;
			
			else if(relop instanceof Relop_ge)
				return Code.ge;
			else if(relop instanceof Relop_gt)
				return Code.gt;
			
			else
				return 0;
		}
		
		@Override
		public void visit(CondFact_exp c) {
		    Code.loadConst(0);
		    Code.putFalseJump(Code.ne, 0);
		    skipThen.push(Code.pc -2);
		}
		
		@Override
		public void visit(CondFact_relop c) {
		    Code.putFalseJump(codeRelOp(c.getRelop()), 0);
		    skipThen.push(Code.pc -2);
		}
		
		@Override
		public void visit(Then t) {
			Code.putJump(0); 
			skipElse.push(Code.pc - 2);
			Code.fixup(skipThen.pop());
		}
		
		@Override
		public void visit(Else e) {
			Code.fixup(skipElse.pop());
			
		}





}
