package mincaml.frontend.betareduction;

import mincaml.frontend.*;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

public class BetaReductionVisitor implements ObjVisitor<Exp> {

    private final Map<String, Id> env;
    private final boolean verbose;
    
    public BetaReductionVisitor(boolean verbose) {
        this.env = new HashMap<>();
        this.verbose = verbose;
    }

    public BetaReductionVisitor() {
        this(false);
    }

    private BetaReductionVisitor(Map<String, Id> env, boolean verbose) {
        this.env = new HashMap<>(env);
        this.verbose = verbose;
    }

    private void log(String message) {
        if (verbose) {
            System.out.println("[BetaReductionVisitor.java] " + message);
        }
    }

    private Id find(Id id) {
        String key = id.toString().trim();
        if (env.containsKey(key)) {
            return env.get(key);
        }
        return id;
    }

    private BetaReductionVisitor withAlias(Id oldId, Id newId) {
        Id resolvedNewId = find(newId);
        Map<String, Id> newEnv = new HashMap<>(env);
        newEnv.put(oldId.toString().trim(), resolvedNewId);
        return new BetaReductionVisitor(newEnv, verbose);
    }

    private BetaReductionVisitor copyEnv() {
        return new BetaReductionVisitor(this.env, verbose);
    }

    @Override
    public Exp visit(Var e) {
        return new Var(find(e.id));
    }

    @Override
    public Exp visit(Let e) {
        Exp newE1 = e.e1.accept(this);
        if (newE1 instanceof Var v) {
            log("Beta-reducing: " + e.id + " -> " + v.id);
            return e.e2.accept(withAlias(e.id, v.id));
        }
        return new Let(e.id, e.t, newE1, e.e2.accept(copyEnv()));
    }

    @Override
    public Exp visit(LetRec e) {
         Exp newBody = e.fd.e.accept(copyEnv());
         FunDef newFd = new FunDef(e.fd.id, e.fd.type, e.fd.args, newBody);
         Exp newNext = e.e.accept(copyEnv());
         return new LetRec(newFd, newNext);
    }

    @Override public Exp visit(Unit e) { return e; }
    @Override public Exp visit(mincaml.frontend.Bool e) { return e; }
    @Override public Exp visit(mincaml.frontend.Int e) { return e; }
    @Override public Exp visit(mincaml.frontend.Float e) { return e; }
    
    @Override public Exp visit(Not e) { return new Not(e.e.accept(this)); }
    @Override public Exp visit(Neg e) { return new Neg(e.e.accept(this)); }
    
    @Override public Exp visit(Add e) { return new Add(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(Sub e) { return new Sub(e.e1.accept(this), e.e2.accept(this)); }
    
    @Override public Exp visit(FNeg e) { return new FNeg(e.e.accept(this)); }
    @Override public Exp visit(FAdd e) { return new FAdd(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(FSub e) { return new FSub(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(FMul e) { return new FMul(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(FDiv e) { return new FDiv(e.e1.accept(this), e.e2.accept(this)); }
    
    @Override public Exp visit(Eq e) { return new Eq(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(LE e) { return new LE(e.e1.accept(this), e.e2.accept(this)); }
    
    @Override public Exp visit(If e) { 
        return new If(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this)); 
    }
    
    @Override public Exp visit(App e) {
        Exp newFunc = e.e.accept(this);
        List<Exp> newArgs = new ArrayList<>();
        for(Exp arg : e.es) newArgs.add(arg.accept(this));
        return new App(newFunc, newArgs);
    }
    
    @Override public Exp visit(Tuple e) {
        List<Exp> newEs = new ArrayList<>();
        for(Exp elem : e.es) newEs.add(elem.accept(this));
        return new Tuple(newEs);
    }
    
    @Override public Exp visit(LetTuple e) {
        return new LetTuple(e.ids, e.ts, e.e1.accept(this), e.e2.accept(this));
    }
    
    @Override public Exp visit(mincaml.frontend.Array e) {
        return new mincaml.frontend.Array(e.e1.accept(this), e.e2.accept(this));
    }
    
    @Override public Exp visit(Get e) {
        return new Get(e.e1.accept(this), e.e2.accept(this));
    }
    
    @Override public Exp visit(Put e) {
        return new Put(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this));
    }
}