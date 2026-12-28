package mincaml.typing;

import mincaml.typing.*;
import mincaml.frontend.*;
import java.util.*;

public class TypeInferenceVisitor implements ObjVisitor<Type> {

    private final Map<String, Type> env;
    private final TypeSolver solver;

    public TypeInferenceVisitor(Map<String, Type> env, TypeSolver solver) {
        this.env = new HashMap<>(env);
        this.solver = solver;
    }

    private TypeInferenceVisitor withVar(String name, Type t) {
        Map<String, Type> newEnv = new HashMap<>(env);
        newEnv.put(name, t);
        return new TypeInferenceVisitor(newEnv, solver);
    }

    private TypeInferenceVisitor withVars(Map<String, Type> vars) {
        Map<String, Type> newEnv = new HashMap<>(env);
        newEnv.putAll(vars);
        return new TypeInferenceVisitor(newEnv, solver);
    }

    private String getKey(Id id) {
        return id.toString().trim();
    }

    @Override public Type visit(Unit e) { e.setType(Type.TUnit); return Type.TUnit; }
    @Override public Type visit(mincaml.frontend.Bool e) { e.setType(Type.TBool); return Type.TBool; }
    @Override public Type visit(mincaml.frontend.Int e) { e.setType(Type.TInt); return Type.TInt; }
    @Override public Type visit(mincaml.frontend.Float e) { e.setType(Type.TFloat); return Type.TFloat; }

    @Override public Type visit(Var e) {
        Type t = env.get(getKey(e.id));
        if (t == null) {
            throw new RuntimeException("Type Error: Unbound variable '" + e.id + "'");
        }
        e.setType(t);
        return t;
    }

    @Override public Type visit(Not e) {
        Type t = e.e.accept(this);
        solver.addEquation(t, Type.TBool);
        e.setType(Type.TBool);
        return Type.TBool;
    }

    @Override public Type visit(Neg e) {
        Type t = e.e.accept(this);
        solver.addEquation(t, Type.TInt);
        e.setType(Type.TInt);
        return Type.TInt;
    }

    @Override public Type visit(Add e) { Type t = visitIntBinOp(e.e1, e.e2); e.setType(t); return t; }
    @Override public Type visit(Sub e) { Type t = visitIntBinOp(e.e1, e.e2); e.setType(t); return t; }

    private Type visitIntBinOp(Exp e1, Exp e2) {
        Type t1 = e1.accept(this);
        Type t2 = e2.accept(this);
        solver.addEquation(t1, Type.TInt);
        solver.addEquation(t2, Type.TInt);
        return Type.TInt;
    }

    @Override public Type visit(FNeg e) {
        Type t = e.e.accept(this);
        solver.addEquation(t, Type.TFloat);
        e.setType(Type.TFloat);
        return Type.TFloat;
    }

    @Override public Type visit(FAdd e) { Type t = visitFloatBinOp(e.e1, e.e2); e.setType(t); return t; }
    @Override public Type visit(FSub e) { Type t = visitFloatBinOp(e.e1, e.e2); e.setType(t); return t; }
    @Override public Type visit(FMul e) { Type t = visitFloatBinOp(e.e1, e.e2); e.setType(t); return t; }
    @Override public Type visit(FDiv e) { Type t = visitFloatBinOp(e.e1, e.e2); e.setType(t); return t; }

    private Type visitFloatBinOp(Exp e1, Exp e2) {
        Type t1 = e1.accept(this);
        Type t2 = e2.accept(this);
        solver.addEquation(t1, Type.TFloat);
        solver.addEquation(t2, Type.TFloat);
        return Type.TFloat;
    }

    @Override public Type visit(Eq e) {
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);
        solver.addEquation(t1, t2);
        e.setType(Type.TBool);
        return Type.TBool;
    }

    @Override public Type visit(LE e) {
        Type t1 = e.e1.accept(this);
        Type t2 = e.e2.accept(this);
        solver.addEquation(t1, t2);
        e.setType(Type.TBool);
        return Type.TBool;
    }

    @Override public Type visit(If e) {
        Type tCond = e.e1.accept(this);
        solver.addEquation(tCond, Type.TBool);
        Type tThen = e.e2.accept(this);
        Type tElse = e.e3.accept(this);
        solver.addEquation(tThen, tElse);
        e.setType(tThen);
        return tThen;
    }

    @Override public Type visit(Let e) {
        Type t1 = e.e1.accept(this);
        Type t = e.e2.accept(withVar(getKey(e.id), t1));
        e.setType(t);
        return t;
    }

    @Override public Type visit(LetRec e) {
        FunDef fd = e.fd;

        List<Type> argTypes = new ArrayList<>();
        Map<String, Type> argsEnv = new HashMap<>();

        for (Id arg : fd.args) {
            Type tArg = Type.gen();
            argTypes.add(tArg);
            argsEnv.put(getKey(arg), tArg);
        }

        Type retType = Type.gen();
        TFun funType = new TFun(argTypes, retType);

        Map<String, Type> bodyEnv = new HashMap<>(env);
        bodyEnv.put(getKey(fd.id), funType);
        bodyEnv.putAll(argsEnv);

        TypeInferenceVisitor bodyVisitor = new TypeInferenceVisitor(bodyEnv, solver);
        Type bodyActualType = fd.e.accept(bodyVisitor);
        solver.addEquation(bodyActualType, retType);
        Type t = e.e.accept(withVar(getKey(fd.id), funType));
        e.setType(t);
        return t;
    }

    @Override public Type visit(App e) {
        Type tFun = e.e.accept(this);
        List<Type> tArgs = new ArrayList<>();
        for (Exp arg : e.es) tArgs.add(arg.accept(this));

        Type tRet = Type.gen();
        solver.addEquation(tFun, new TFun(tArgs, tRet));
        e.setType(tRet);
        return tRet;
    }

    @Override public Type visit(Tuple e) {
        List<Type> types = new ArrayList<>();
        for (Exp el : e.es) types.add(el.accept(this));
        Type t = new TTuple(types);
        e.setType(t);
        return t;
    }

    @Override public Type visit(LetTuple e) {
        Type t1 = e.e1.accept(this);
        List<Type> elemTypes = new ArrayList<>();
        Map<String, Type> newVars = new HashMap<>();

        for (Id id : e.ids) {
            Type tVar = Type.gen();
            elemTypes.add(tVar);
            newVars.put(getKey(id), tVar);
        }

        solver.addEquation(t1, new TTuple(elemTypes));
        Type t = e.e2.accept(withVars(newVars));
        e.setType(t);
        return t;
    }

    @Override public Type visit(Array e) {
        Type tSize = e.e1.accept(this);
        solver.addEquation(tSize, Type.TInt);
        Type tInit = e.e2.accept(this);
        Type t = new TArray(tInit);
        e.setType(t);
        return t;
    }

    @Override public Type visit(Get e) {
        Type tArr = e.e1.accept(this);
        Type tIdx = e.e2.accept(this);
        solver.addEquation(tIdx, Type.TInt);
        Type tElem = Type.gen();
        solver.addEquation(tArr, new TArray(tElem));
        e.setType(tElem);
        return tElem;
    }

    @Override public Type visit(Put e) {
        Type tArr = e.e1.accept(this);
        Type tIdx = e.e2.accept(this);
        Type tVal = e.e3.accept(this);
        solver.addEquation(tIdx, Type.TInt);
        solver.addEquation(tArr, new TArray(tVal));
        e.setType(Type.TUnit);
        return Type.TUnit;
    }
}
