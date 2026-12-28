package mincaml.frontend.alphaconversion;

import mincaml.frontend.*;
import mincaml.frontend.Float;

import java.util.*;
import java.util.stream.Collectors;

public class AlphaConvVisitor implements ObjVisitor<Exp> {
    private final Map<Id, Id> env;

    public AlphaConvVisitor(Map<Id, Id> env) {
        this.env = env;
    }

    private Id useRenamed(Id x) {
        // free vars (externals) are left unchanged
        return env.getOrDefault(x, x);
    }

    private AlphaConvVisitor extend(Id oldId, Id newId) {
        Map<Id, Id> env2 = new HashMap<>(this.env);
        env2.put(oldId, newId);

        // extending outer scope without overwriting previous env
        return new AlphaConvVisitor(env2);
    }

    @Override
    public Exp visit(Unit e) {
        return e;
    }

    @Override
    public Exp visit(Bool e) {
        return e;
    }

    @Override
    public Exp visit(Int e) {
        return e;
    }

    @Override
    public Exp visit(Float e) {
        return e;
    }

    @Override
    public Exp visit(Var e) {
        return new Var(useRenamed(e.id));
    }

    @Override
    public Exp visit(Not e) {
        return new Not(e.e.accept(this));
    }

    @Override
    public Exp visit(Neg e) {
        return new Neg(e.e.accept(this));
    }

    @Override
    public Exp visit(Add e) {
        return new Add(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(Sub e) {
        return new Sub(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(FNeg e) {
        return new FNeg(e.e.accept(this));
    }

    @Override
    public Exp visit(FAdd e) {
        return new FAdd(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(FSub e) {
        return new FSub(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(FMul e) {
        return new FMul(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(FDiv e) {
        return new FDiv(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(Eq e) {
        return new Eq(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(LE e) {
        return new LE(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(If e) {
        Exp cond = e.e1.accept(this);
        Exp thenExp = e.e2.accept(this);
        Exp elseExp = e.e3.accept(this);

        return new If(cond, thenExp, elseExp);
    }

    @Override
    public Exp visit(Let e) {
        // rename right-hand-side under current env
        Exp rhs = e.e1.accept(this);

        Id newBinder = Id.gen();

        // rename body under extended env
        Exp bodyK = e.e2.accept(this.extend(e.id, newBinder));

        return new Let(newBinder, e.t, rhs, bodyK);
    }

    @Override
    public Exp visit(LetRec e) {
        FunDef fd = e.fd;

        // 1) fresh name for function itself
        Id freshFunBinder = Id.gen();

        // 2) fresh names for args
        List<Id> freshArgs = new ArrayList<>();
        Map<Id, Id> env2 = new HashMap<>(this.env);
        env2.put(fd.id, freshFunBinder);

        for (Id a : fd.args) {
            Id af = Id.gen();
            env2.put(a, af);
            freshArgs.add(af);
        }

        // 3) convert function body under env2
        Exp funBody = fd.e.accept(new AlphaConvVisitor(env2));
        FunDef newFd = new FunDef(freshFunBinder, fd.type, freshArgs, funBody);

        // 4) convert continuation under env where f is renamed, but args are not in scope
        Exp contK = e.e.accept(this.extend(fd.id, freshFunBinder));

        return new LetRec(newFd, contK);
    }

    @Override
    public Exp visit(LetTuple e) {
        // e1 is evaluated in the current env
        var tupleExp = e.e1.accept(this);

        // fresh ids for binders
        List<Id> freshIds = new ArrayList<>(e.ids.size());
        Map<Id, Id> env2 = new HashMap<>(this.env);

        for (Id old : e.ids) {
            Id fresh = Id.gen();
            env2.put(old, fresh);
            freshIds.add(fresh);
        }

        Exp bodyK = e.e2.accept(new AlphaConvVisitor(env2));
        return new LetTuple(freshIds, e.ts, tupleExp, bodyK);
    }

    @Override
    public Exp visit(App e) {
        Exp fn = e.e.accept(this);
        List<Exp> args = e.es.stream()
                .map(arg -> arg.accept(this))
                .toList();

        return new App(fn, args);
    }

    @Override
    public Exp visit(Tuple e) {
        List<Exp> xs = e.es.stream().map(x -> x.accept(this)).toList();
        return new Tuple(xs);
    }

    @Override
    public Exp visit(Array e) {
        return new Array(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(Get e) {
        return new Get(e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(Put e) {
        return new Put(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this));
    }
}
