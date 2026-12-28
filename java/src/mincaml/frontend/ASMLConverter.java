package mincaml.frontend;

import mincaml.asml.*;
import java.util.*;

public class ASMLConverter implements ObjVisitor<ASMLResult> {

    private int tmpCounter = 0;
    private List<mincaml.asml.FunDef> functions = new ArrayList<>();

    private String freshVar() {
        return "t" + (tmpCounter++);
    }

    private Set<String> findFreeVars(Exp exp, Set<String> bound) {
        Set<String> free = new HashSet<>();

        if (exp instanceof Var) {
            String var = ((Var) exp).id.toString();
            if (!bound.contains(var)) {
                free.add(var);
            }
        } else if (exp instanceof Let) {
            Let let = (Let) exp;
            free.addAll(findFreeVars(let.e1, bound));
            Set<String> newBound = new HashSet<>(bound);
            newBound.add(let.id.toString());
            free.addAll(findFreeVars(let.e2, newBound));
        } else if (exp instanceof LetRec) {
            LetRec lr = (LetRec) exp;
            Set<String> newBound = new HashSet<>(bound);
            newBound.add(lr.fd.id.toString());
            for (Id arg : lr.fd.args) {
                newBound.add(arg.toString());
            }
            free.addAll(findFreeVars(lr.fd.e, newBound));
            newBound.remove(lr.fd.id.toString());
            for (Id arg : lr.fd.args) {
                newBound.remove(arg.toString());
            }
            newBound.add(lr.fd.id.toString());
            free.addAll(findFreeVars(lr.e, newBound));
        } else if (exp instanceof If) {
            If ifExp = (If) exp;
            free.addAll(findFreeVars(ifExp.e1, bound));
            free.addAll(findFreeVars(ifExp.e2, bound));
            free.addAll(findFreeVars(ifExp.e3, bound));
        } else if (exp instanceof App) {
            App app = (App) exp;
            free.addAll(findFreeVars(app.e, bound));
            for (Exp arg : app.es) {
                free.addAll(findFreeVars(arg, bound));
            }
        } else if (exp instanceof Add) {
            Add add = (Add) exp;
            free.addAll(findFreeVars(add.e1, bound));
            free.addAll(findFreeVars(add.e2, bound));
        } else if (exp instanceof Sub) {
            Sub sub = (Sub) exp;
            free.addAll(findFreeVars(sub.e1, bound));
            free.addAll(findFreeVars(sub.e2, bound));
        } else if (exp instanceof Neg) {
            free.addAll(findFreeVars(((Neg) exp).e, bound));
        } else if (exp instanceof Tuple) {
            for (Exp e : ((Tuple) exp).es) {
                free.addAll(findFreeVars(e, bound));
            }
        } else if (exp instanceof LetTuple) {
            LetTuple lt = (LetTuple) exp;
            free.addAll(findFreeVars(lt.e1, bound));
            Set<String> newBound = new HashSet<>(bound);
            for (Id id : lt.ids) {
                newBound.add(id.toString());
            }
            free.addAll(findFreeVars(lt.e2, newBound));
        } else if (exp instanceof Array) {
            Array arr = (Array) exp;
            free.addAll(findFreeVars(arr.e1, bound));
            free.addAll(findFreeVars(arr.e2, bound));
        } else if (exp instanceof Get) {
            Get get = (Get) exp;
            free.addAll(findFreeVars(get.e1, bound));
            free.addAll(findFreeVars(get.e2, bound));
        } else if (exp instanceof Put) {
            Put put = (Put) exp;
            free.addAll(findFreeVars(put.e1, bound));
            free.addAll(findFreeVars(put.e2, bound));
            free.addAll(findFreeVars(put.e3, bound));
        } else if (exp instanceof Eq) {
            Eq eq = (Eq) exp;
            free.addAll(findFreeVars(eq.e1, bound));
            free.addAll(findFreeVars(eq.e2, bound));
        } else if (exp instanceof LE) {
            LE le = (LE) exp;
            free.addAll(findFreeVars(le.e1, bound));
            free.addAll(findFreeVars(le.e2, bound));
        }

        return free;
    }

    public mincaml.asml.Program convert(Exp exp) {
        ASMLResult result = exp.accept(this);

        mincaml.asml.Stmt mainStmt;
        if (result.stmts.isEmpty()) {
            mainStmt = new mincaml.asml.Result(result.exp);
        } else {
            mainStmt = buildLetChain(result.stmts, new mincaml.asml.Result(result.exp));
        }

        return new mincaml.asml.Program(functions, mainStmt);
    }

    private mincaml.asml.Stmt buildLetChain(List<LetBinding> bindings, mincaml.asml.Stmt body) {
        mincaml.asml.Stmt result = body;
        for (int i = bindings.size() - 1; i >= 0; i--) {
            LetBinding binding = bindings.get(i);
            result = new mincaml.asml.Let(binding.var, binding.exp, result);
        }
        return result;
    }

    @Override
    public ASMLResult visit(Int e) {
        return new ASMLResult(new IntConst(e.i));
    }

    @Override
    public ASMLResult visit(Var e) {
        return new ASMLResult(new mincaml.asml.Var(e.id.toString()));
    }

    @Override
    public ASMLResult visit(Add e) {
        ASMLResult left = e.e1.accept(this);
        ASMLResult right = e.e2.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(left.stmts);
        stmts.addAll(right.stmts);

        // left must be a var
        String leftVar;
        if (left.exp instanceof mincaml.asml.Var) {
            leftVar = ((mincaml.asml.Var) left.exp).id;
        } else {
            leftVar = freshVar();
            stmts.add(new LetBinding(leftVar, left.exp));
        }

        // right can be var or const
        VarOrConst rightOp;
        if (right.exp instanceof mincaml.asml.Var) {
            String varName = ((mincaml.asml.Var) right.exp).id;
            rightOp = new VarOperand(varName);
        } else if (right.exp instanceof IntConst) {
            int value = ((IntConst) right.exp).value;
            rightOp = new Const(value);
        } else {
            String rightVar = freshVar();
            stmts.add(new LetBinding(rightVar, right.exp));
            rightOp = new VarOperand(rightVar);
        }

        return new ASMLResult(new mincaml.asml.Add(leftVar, rightOp), stmts);
    }

    @Override
    public ASMLResult visit(Sub e) {
        ASMLResult left = e.e1.accept(this);
        ASMLResult right = e.e2.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(left.stmts);
        stmts.addAll(right.stmts);

        String leftVar;
        if (left.exp instanceof mincaml.asml.Var) {
            leftVar = ((mincaml.asml.Var) left.exp).id;
        } else {
            leftVar = freshVar();
            stmts.add(new LetBinding(leftVar, left.exp));
        }

        VarOrConst rightOp;
        if (right.exp instanceof mincaml.asml.Var) {
            String varName = ((mincaml.asml.Var) right.exp).id;
            rightOp = new VarOperand(varName);
        } else if (right.exp instanceof IntConst) {
            int value = ((IntConst) right.exp).value;
            rightOp = new Const(value);
        } else {
            String rightVar = freshVar();
            stmts.add(new LetBinding(rightVar, right.exp));
            rightOp = new VarOperand(rightVar);
        }

        return new ASMLResult(new mincaml.asml.Sub(leftVar, rightOp), stmts);
    }

    @Override
    public ASMLResult visit(Neg e) {
        ASMLResult inner = e.e.accept(this);

        List<LetBinding> stmts = new ArrayList<>(inner.stmts);

        String var;
        if (inner.exp instanceof mincaml.asml.Var) {
            var = ((mincaml.asml.Var) inner.exp).id;
        } else {
            var = freshVar();
            stmts.add(new LetBinding(var, inner.exp));
        }

        return new ASMLResult(new mincaml.asml.Neg(var), stmts);
    }

    @Override
    public ASMLResult visit(Let e) {
        ASMLResult e1Result = e.e1.accept(this);
        ASMLResult e2Result = e.e2.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(e1Result.stmts);
        stmts.add(new LetBinding(e.id.toString(), e1Result.exp));
        stmts.addAll(e2Result.stmts);

        return new ASMLResult(e2Result.exp, stmts);
    }

    @Override
    public ASMLResult visit(App e) {
        String funcName;
        if (e.e instanceof Var) {
            funcName = ((Var) e.e).id.toString();
        } else {
            throw new RuntimeException("Only simple function calls supported (function must be a variable)");
        }

        List<LetBinding> stmts = new ArrayList<>();
        List<String> argVars = new ArrayList<>();

        for (Exp arg : e.es) {
            ASMLResult argResult = arg.accept(this);
            stmts.addAll(argResult.stmts);

            if (argResult.exp instanceof mincaml.asml.Var) {
                argVars.add(((mincaml.asml.Var) argResult.exp).id);
            } else {
                String argVar = freshVar();
                stmts.add(new LetBinding(argVar, argResult.exp));
                argVars.add(argVar);
            }
        }

        Set<String> externalFuncs = new HashSet<>(Arrays.asList(
            "print_int", "print_newline", "create_array", "create_float_array",
            "sin", "cos", "sqrt", "abs_float", "int_of_float", "float_of_int", "truncate"
        ));

        if (externalFuncs.contains(funcName)) {
            String label = "_min_caml_" + funcName;
            return new ASMLResult(new Call(label, argVars), stmts);
        } else {
            return new ASMLResult(new ApplyCls(funcName, argVars), stmts);
        }
    }

    // not supported yet

    @Override
    public ASMLResult visit(Unit e) {
        throw new RuntimeException("Unit not supported yet");
    }

    @Override
    public ASMLResult visit(Bool e) {
        throw new RuntimeException("Bool not supported yet");
    }

    @Override
    public ASMLResult visit(Float e) {
        throw new RuntimeException("Float not supported yet");
    }

    @Override
    public ASMLResult visit(Not e) {
        throw new RuntimeException("Not not supported yet");
    }

    @Override
    public ASMLResult visit(FNeg e) {
        throw new RuntimeException("FNeg not supported yet");
    }

    @Override
    public ASMLResult visit(FAdd e) {
        throw new RuntimeException("FAdd not supported yet");
    }

    @Override
    public ASMLResult visit(FSub e) {
        throw new RuntimeException("FSub not supported yet");
    }

    @Override
    public ASMLResult visit(FMul e) {
        throw new RuntimeException("FMul not supported yet");
    }

    @Override
    public ASMLResult visit(FDiv e) {
        throw new RuntimeException("FDiv not supported yet");
    }

    @Override
    public ASMLResult visit(Eq e) {
        throw new RuntimeException("Eq can only be used in if conditions");
    }

    @Override
    public ASMLResult visit(LE e) {
        throw new RuntimeException("LE can only be used in if conditions");
    }

    @Override
    public ASMLResult visit(If e) {
        if (!(e.e1 instanceof Eq || e.e1 instanceof LE)) {
            throw new RuntimeException("If condition must be a comparison (= or <=)");
        }

        List<LetBinding> stmts = new ArrayList<>();

        mincaml.asml.IfExp.CompOp op;
        Exp left, right;

        if (e.e1 instanceof Eq) {
            Eq eq = (Eq) e.e1;
            op = mincaml.asml.IfExp.CompOp.EQ;
            left = eq.e1;
            right = eq.e2;
        } else {
            LE le = (LE) e.e1;
            op = mincaml.asml.IfExp.CompOp.LE;
            left = le.e1;
            right = le.e2;
        }

        ASMLResult leftResult = left.accept(this);
        ASMLResult rightResult = right.accept(this);
        stmts.addAll(leftResult.stmts);
        stmts.addAll(rightResult.stmts);

        String leftVar;
        if (leftResult.exp instanceof mincaml.asml.Var) {
            leftVar = ((mincaml.asml.Var) leftResult.exp).id;
        } else {
            leftVar = freshVar();
            stmts.add(new LetBinding(leftVar, leftResult.exp));
        }

        VarOrConst rightOp;
        if (rightResult.exp instanceof mincaml.asml.Var) {
            rightOp = new VarOperand(((mincaml.asml.Var) rightResult.exp).id);
        } else if (rightResult.exp instanceof IntConst) {
            rightOp = new Const(((IntConst) rightResult.exp).value);
        } else {
            String rightVar = freshVar();
            stmts.add(new LetBinding(rightVar, rightResult.exp));
            rightOp = new VarOperand(rightVar);
        }

        ASMLResult thenResult = e.e2.accept(this);
        ASMLResult elseResult = e.e3.accept(this);

        mincaml.asml.Stmt thenStmt;
        if (thenResult.stmts.isEmpty()) {
            thenStmt = new mincaml.asml.Result(thenResult.exp);
        } else {
            thenStmt = buildLetChain(thenResult.stmts, new mincaml.asml.Result(thenResult.exp));
        }

        mincaml.asml.Stmt elseStmt;
        if (elseResult.stmts.isEmpty()) {
            elseStmt = new mincaml.asml.Result(elseResult.exp);
        } else {
            elseStmt = buildLetChain(elseResult.stmts, new mincaml.asml.Result(elseResult.exp));
        }

        return new ASMLResult(new mincaml.asml.IfExp(leftVar, op, rightOp, thenStmt, elseStmt), stmts);
    }

    @Override
    public ASMLResult visit(LetRec e) {
        Set<String> bound = new HashSet<>();
        bound.add(e.fd.id.toString());
        for (Id arg : e.fd.args) {
            bound.add(arg.toString());
        }
        Set<String> freeVars = findFreeVars(e.fd.e, bound);
        List<String> freeVarList = new ArrayList<>(freeVars);
        Collections.sort(freeVarList);

        ASMLResult bodyResult = e.fd.e.accept(this);

        mincaml.asml.Stmt bodyStmt;
        if (bodyResult.stmts.isEmpty()) {
            bodyStmt = new mincaml.asml.Result(bodyResult.exp);
        } else {
            bodyStmt = buildLetChain(bodyResult.stmts, new mincaml.asml.Result(bodyResult.exp));
        }

        List<String> params = new ArrayList<>();
        String closureParam = freshVar(); // _closure_ptr
        params.add(closureParam);

        // free variables from closure first
        if (!freeVarList.isEmpty()) {
            mincaml.asml.Stmt currentBody = bodyStmt;
            for (int i = freeVarList.size() - 1; i >= 0; i--) {
                String freeVar = freeVarList.get(i);
                // skip function label and count = (i+2)*4
                mincaml.asml.Exp memReadExp = new MemRead(closureParam, new Const((i + 2) * 4));
                currentBody = new mincaml.asml.Let(freeVar, memReadExp, currentBody);
            }
            bodyStmt = currentBody;
        }

        // then bind function name to closure pointer for recursive calls
        // this allow the function to call itself use the closure it received
        String funcId = e.fd.id.toString();
        bodyStmt = new mincaml.asml.Let(funcId, new mincaml.asml.Var(closureParam), bodyStmt);

        for (Id arg : e.fd.args) {
            params.add(arg.toString());
        }

        String funcName = "_" + e.fd.id.toString();
        mincaml.asml.FunDef asmlFunDef = new mincaml.asml.FunDef(funcName, params, bodyStmt);
        functions.add(asmlFunDef);

        ASMLResult contResult = e.e.accept(this);

        List<LetBinding> stmts = new ArrayList<>();

        // create closure even if empty to maintain consistent calling convention
        stmts.add(new LetBinding(e.fd.id.toString(), new MakeCls(funcName, freeVarList)));

        stmts.addAll(contResult.stmts);

        return new ASMLResult(contResult.exp, stmts);
    }

    @Override
    public ASMLResult visit(LetTuple e) {
        ASMLResult tupleResult = e.e1.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(tupleResult.stmts);

        String tupleAddr;
        if (tupleResult.exp instanceof mincaml.asml.Var) {
            tupleAddr = ((mincaml.asml.Var) tupleResult.exp).id;
        } else {
            tupleAddr = freshVar();
            stmts.add(new LetBinding(tupleAddr, tupleResult.exp));
        }

        for (int i = 0; i < e.ids.size(); i++) {
            int offset = i * 4;
            String varName = e.ids.get(i).toString();
            stmts.add(new LetBinding(varName,
                new MemRead(tupleAddr, new Const(offset))));
        }

        ASMLResult bodyResult = e.e2.accept(this);
        stmts.addAll(bodyResult.stmts);

        return new ASMLResult(bodyResult.exp, stmts);
    }

    @Override
    public ASMLResult visit(Array e) {
        ASMLResult sizeResult = e.e1.accept(this);
        ASMLResult initResult = e.e2.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(sizeResult.stmts);
        stmts.addAll(initResult.stmts);

        String sizeVar;
        if (sizeResult.exp instanceof mincaml.asml.Var) {
            sizeVar = ((mincaml.asml.Var) sizeResult.exp).id;
        } else {
            sizeVar = freshVar();
            stmts.add(new LetBinding(sizeVar, sizeResult.exp));
        }

        String initVar;
        if (initResult.exp instanceof mincaml.asml.Var) {
            initVar = ((mincaml.asml.Var) initResult.exp).id;
        } else {
            initVar = freshVar();
            stmts.add(new LetBinding(initVar, initResult.exp));
        }

        List<String> args = new ArrayList<>();
        args.add(sizeVar);
        args.add(initVar);

        return new ASMLResult(new Call("_min_caml_create_array", args), stmts);
    }

    @Override
    public ASMLResult visit(Get e) {
        // arr.(i) -> mem(arr + i*4)
        ASMLResult arrResult = e.e1.accept(this);
        ASMLResult idxResult = e.e2.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(arrResult.stmts);
        stmts.addAll(idxResult.stmts);

        String arrVar;
        if (arrResult.exp instanceof mincaml.asml.Var) {
            arrVar = ((mincaml.asml.Var) arrResult.exp).id;
        } else {
            arrVar = freshVar();
            stmts.add(new LetBinding(arrVar, arrResult.exp));
        }

        String idxVar;
        if (idxResult.exp instanceof mincaml.asml.Var) {
            idxVar = ((mincaml.asml.Var) idxResult.exp).id;
        } else if (idxResult.exp instanceof IntConst) {
            int offset = ((IntConst) idxResult.exp).value * 4;
            return new ASMLResult(new MemRead(arrVar, new Const(offset)), stmts);
        } else {
            idxVar = freshVar();
            stmts.add(new LetBinding(idxVar, idxResult.exp));
        }

        String offsetVar = freshVar();
        stmts.add(new LetBinding(offsetVar, new mincaml.asml.Add(idxVar, new VarOperand(idxVar))));
        stmts.add(new LetBinding(offsetVar, new mincaml.asml.Add(offsetVar, new VarOperand(offsetVar))));

        return new ASMLResult(new MemRead(arrVar, new VarOperand(offsetVar)), stmts);
    }

    @Override
    public ASMLResult visit(Put e) {
        ASMLResult arrResult = e.e1.accept(this);
        ASMLResult idxResult = e.e2.accept(this);
        ASMLResult valResult = e.e3.accept(this);

        List<LetBinding> stmts = new ArrayList<>();
        stmts.addAll(arrResult.stmts);
        stmts.addAll(idxResult.stmts);
        stmts.addAll(valResult.stmts);

        String arrVar;
        if (arrResult.exp instanceof mincaml.asml.Var) {
            arrVar = ((mincaml.asml.Var) arrResult.exp).id;
        } else {
            arrVar = freshVar();
            stmts.add(new LetBinding(arrVar, arrResult.exp));
        }

        String valVar;
        if (valResult.exp instanceof mincaml.asml.Var) {
            valVar = ((mincaml.asml.Var) valResult.exp).id;
        } else {
            valVar = freshVar();
            stmts.add(new LetBinding(valVar, valResult.exp));
        }

        if (idxResult.exp instanceof IntConst) {
            int offset = ((IntConst) idxResult.exp).value * 4;
            return new ASMLResult(new MemWrite(arrVar, new Const(offset), valVar), stmts);
        }

        String idxVar;
        if (idxResult.exp instanceof mincaml.asml.Var) {
            idxVar = ((mincaml.asml.Var) idxResult.exp).id;
        } else {
            idxVar = freshVar();
            stmts.add(new LetBinding(idxVar, idxResult.exp));
        }

        String offsetVar = freshVar();
        stmts.add(new LetBinding(offsetVar, new mincaml.asml.Add(idxVar, new VarOperand(idxVar))));
        stmts.add(new LetBinding(offsetVar, new mincaml.asml.Add(offsetVar, new VarOperand(offsetVar))));

        return new ASMLResult(new MemWrite(arrVar, new VarOperand(offsetVar), valVar), stmts);
    }

    @Override
    public ASMLResult visit(Tuple e) {
        List<LetBinding> stmts = new ArrayList<>();
        List<String> elemVars = new ArrayList<>();

        for (Exp elem : e.es) {
            ASMLResult elemResult = elem.accept(this);
            stmts.addAll(elemResult.stmts);

            String elemVar;
            if (elemResult.exp instanceof mincaml.asml.Var) {
                elemVar = ((mincaml.asml.Var) elemResult.exp).id;
            } else {
                elemVar = freshVar();
                stmts.add(new LetBinding(elemVar, elemResult.exp));
            }
            elemVars.add(elemVar);
        }

        int tupleSize = e.es.size() * 4;
        String addrVar = freshVar();
        stmts.add(new LetBinding(addrVar, new New(new Const(tupleSize))));

        for (int i = 0; i < elemVars.size(); i++) {
            int offset = i * 4;
            String writeVar = freshVar();
            stmts.add(new LetBinding(writeVar,
                new MemWrite(addrVar, new Const(offset), elemVars.get(i))));
        }

        return new ASMLResult(new mincaml.asml.Var(addrVar), stmts);
    }
}

class ASMLResult {
    final mincaml.asml.Exp exp;
    final List<LetBinding> stmts;

    ASMLResult(mincaml.asml.Exp exp) {
        this.exp = exp;
        this.stmts = new ArrayList<>();
    }

    ASMLResult(mincaml.asml.Exp exp, List<LetBinding> stmts) {
        this.exp = exp;
        this.stmts = stmts;
    }
}

class LetBinding {
    final String var;
    final mincaml.asml.Exp exp;

    LetBinding(String var, mincaml.asml.Exp exp) {
        this.var = var;
        this.exp = exp;
    }
}
