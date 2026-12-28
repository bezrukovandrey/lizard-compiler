package mincaml.backend.regalloc;

import mincaml.asml.*;
import mincaml.backend.RegAlloc;
import mincaml.backend.allocated.*;
import java.util.*;


// spill-all register allocation strategy
public class SpillRegAlloc implements RegAlloc {

    private Map<String, Integer> varToOffset;
    private int currentOffset;
    private static final int WORD_SIZE = 4;

    public SpillRegAlloc() {
        this.varToOffset = new HashMap<>();
        this.currentOffset = -WORD_SIZE;
    }

    @Override
    public AllocatedProgram allocate(Program prog) {
        List<AllocatedFunDef> allocatedFunctions = new ArrayList<>();
        for (FunDef fun : prog.functions) {
            allocatedFunctions.add(allocateFunction(fun));
        }

        this.varToOffset = new HashMap<>();
        this.currentOffset = -WORD_SIZE;
        collectVars(prog.main);
        AllocatedStmt allocatedMain = allocateStmt(prog.main);

        return new AllocatedProgram(
            allocatedFunctions,
            allocatedMain,
            new HashMap<>(varToOffset),
            Math.abs(currentOffset)
        );
    }

    private AllocatedFunDef allocateFunction(FunDef fun) {
        this.varToOffset = new HashMap<>();
        this.currentOffset = -WORD_SIZE;

        // parameters first
        for (String param : fun.params) {
            allocateVar(param);
        }

        // variables in the function body
        collectVars(fun.body);
        AllocatedStmt allocatedBody = allocateStmt(fun.body);

        return new AllocatedFunDef(
            fun.name,
            fun.params,
            allocatedBody,
            new HashMap<>(varToOffset),
            Math.abs(currentOffset)
        );
    }

    private void collectVars(Stmt stmt) {
        if (stmt instanceof Let) {
            Let let = (Let) stmt;
            allocateVar(let.id);
            collectVarsFromExp(let.exp);
            collectVars(let.body);
        } else if (stmt instanceof Result) {
            Result res = (Result) stmt;
            collectVarsFromExp(res.exp);
        }
    }

    private void collectVarsFromExp(Exp exp) {
        if (exp instanceof Var) {
            allocateVar(((Var) exp).id);
        } else if (exp instanceof Add) {
            Add add = (Add) exp;
            allocateVar(add.left);
            if (!add.right.isConst()) {
                allocateVar(add.right.getVar());
            }
        } else if (exp instanceof Sub) {
            Sub sub = (Sub) exp;
            allocateVar(sub.left);
            if (!sub.right.isConst()) {
                allocateVar(sub.right.getVar());
            }
        } else if (exp instanceof Neg) {
            allocateVar(((Neg) exp).id);
        } else if (exp instanceof Call) {
            Call call = (Call) exp;
            for (String arg : call.args) {
                allocateVar(arg);
            }
        } else if (exp instanceof IfExp) {
            IfExp ifExp = (IfExp) exp;
            allocateVar(ifExp.left);
            if (!ifExp.right.isConst()) {
                allocateVar(ifExp.right.getVar());
            }
            collectVars(ifExp.thenBranch);
            collectVars(ifExp.elseBranch);
        } else if (exp instanceof New) {
            New newExp = (New) exp;
            if (!newExp.size.isConst()) {
                allocateVar(newExp.size.getVar());
            }
        } else if (exp instanceof MemRead) {
            MemRead memRead = (MemRead) exp;
            allocateVar(memRead.addr);
            if (!memRead.offset.isConst()) {
                allocateVar(memRead.offset.getVar());
            }
        } else if (exp instanceof MemWrite) {
            MemWrite memWrite = (MemWrite) exp;
            allocateVar(memWrite.addr);
            if (!memWrite.offset.isConst()) {
                allocateVar(memWrite.offset.getVar());
            }
            allocateVar(memWrite.value);
        } else if (exp instanceof MakeCls) {
            MakeCls makeCls = (MakeCls) exp;
            for (String freeVar : makeCls.freeVars) {
                allocateVar(freeVar);
            }
        } else if (exp instanceof ApplyCls) {
            ApplyCls applyCls = (ApplyCls) exp;
            allocateVar(applyCls.closure);
            for (String arg : applyCls.args) {
                allocateVar(arg);
            }
        }
    }

    private void allocateVar(String var) {
        if (!varToOffset.containsKey(var)) {
            varToOffset.put(var, currentOffset);
            currentOffset -= WORD_SIZE;
        }
    }

    private int getOffset(String var) {
        if (!varToOffset.containsKey(var)) {
            throw new RuntimeException("Variable not allocated: " + var);
        }
        return varToOffset.get(var);
    }

    private AllocatedStmt allocateStmt(Stmt stmt) {
        if (stmt instanceof Let) {
            Let let = (Let) stmt;
            AllocatedExp allocExp = allocateExp(let.exp);
            AllocatedStmt allocBody = allocateStmt(let.body);
            return new AllocatedLet(let.id, getOffset(let.id), allocExp, allocBody);
        } else if (stmt instanceof Result) {
            Result res = (Result) stmt;
            AllocatedExp allocExp = allocateExp(res.exp);
            return new AllocatedResult(allocExp);
        }
        throw new RuntimeException("Unknown statement type");
    }

    private AllocatedExp allocateExp(Exp exp) {
        if (exp instanceof IntConst) {
            return new AllocatedInt(((IntConst) exp).value);
        } else if (exp instanceof Var) {
            String var = ((Var) exp).id;
            return new AllocatedVar(var, getOffset(var));
        } else if (exp instanceof Add) {
            Add add = (Add) exp;
            return new AllocatedAdd(add.left, getOffset(add.left), add.right);
        } else if (exp instanceof Sub) {
            Sub sub = (Sub) exp;
            return new AllocatedSub(sub.left, getOffset(sub.left), sub.right);
        } else if (exp instanceof Neg) {
            Neg neg = (Neg) exp;
            return new AllocatedNeg(neg.id, getOffset(neg.id));
        } else if (exp instanceof Call) {
            Call call = (Call) exp;
            Map<String, Integer> argOffsets = new HashMap<>();
            for (String arg : call.args) {
                argOffsets.put(arg, getOffset(arg));
            }
            return new AllocatedCall(call.label, call.args, argOffsets);
        } else if (exp instanceof IfExp) {
            IfExp ifExp = (IfExp) exp;
            AllocatedStmt thenBranch = allocateStmt(ifExp.thenBranch);
            AllocatedStmt elseBranch = allocateStmt(ifExp.elseBranch);
            return new AllocatedIfExp(getOffset(ifExp.left), ifExp.op, ifExp.right, thenBranch, elseBranch);
        } else if (exp instanceof New) {
            New newExp = (New) exp;
            return new AllocatedNew(newExp.size);
        } else if (exp instanceof MemRead) {
            MemRead memRead = (MemRead) exp;
            return new AllocatedMemRead(getOffset(memRead.addr), memRead.offset);
        } else if (exp instanceof MemWrite) {
            MemWrite memWrite = (MemWrite) exp;
            return new AllocatedMemWrite(getOffset(memWrite.addr), memWrite.offset, getOffset(memWrite.value));
        } else if (exp instanceof MakeCls) {
            MakeCls makeCls = (MakeCls) exp;
            List<Integer> freeVarOffsets = new ArrayList<>();
            for (String freeVar : makeCls.freeVars) {
                freeVarOffsets.add(getOffset(freeVar));
            }
            return new AllocatedMakeCls(makeCls.label, freeVarOffsets);
        } else if (exp instanceof ApplyCls) {
            ApplyCls applyCls = (ApplyCls) exp;
            List<VarOrConst> args = new ArrayList<>();
            for (String arg : applyCls.args) {
                args.add(new VarOperand(arg));
            }
            return new AllocatedApplyCls(getOffset(applyCls.closure), args);
        }
        throw new RuntimeException("Unknown expression type");
    }
}
