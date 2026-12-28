package mincaml.frontend.elimination;

import mincaml.frontend.*;
import mincaml.frontend.Float;

public class EliminationVisitor implements ObjVisitor<Exp> {

    private final SideEffectVisitor effectVisitor = new SideEffectVisitor();
    private final boolean verbose;

    public EliminationVisitor(boolean verbose) {
        this.verbose = verbose;
    }

    public EliminationVisitor() {
        this(false);
    }

    private boolean isUsed(Id id, Exp where) {
        return where.accept(new UsageVisitor(id));
    }

    private boolean hasEffect(Exp e) {
        return e.accept(effectVisitor);
    }

    @Override
    public Exp visit(Let e) {
        Exp e1 = e.e1.accept(this);
        Exp e2 = e.e2.accept(this);

        if (!hasEffect(e1) && !isUsed(e.id, e2)) {
            if (verbose) {
                System.out.println("[EliminationVisitor.java] Removing unused variable: " + e.id);
            }
            return e2;
        }

        return new Let(e.id, e.t, e1, e2);
    }

    @Override
    public Exp visit(LetRec e) {
        Exp funBody = e.fd.e.accept(this);
        Exp cont = e.e.accept(this);
        if (!isUsed(e.fd.id, cont)) {
             if (verbose) {
                System.out.println("[EliminationVisitor.java] Removing unused function: " + e.fd.id);
            }
            return cont;
        }

        FunDef fd = new FunDef(e.fd.id, e.fd.type, e.fd.args, funBody);
        return new LetRec(fd, cont);
    }

    @Override
    public Exp visit(LetTuple e) {
        Exp e1 = e.e1.accept(this);
        Exp e2 = e.e2.accept(this);
        boolean used = false;
        for (Id id : e.ids) {
            if (isUsed(id, e2)) {
                used = true;
                break;
            }
        }

        if (!hasEffect(e1) && !used) {
            if (verbose) {
                System.out.println("[EliminationVisitor.java] Removing unused tuple: " + e.ids);
            }
            return e2;
        }

        return new LetTuple(e.ids, e.ts, e1, e2);
    }

    @Override public Exp visit(If e) {
        return new If(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this));
    }

    @Override public Exp visit(Unit e) { return e; }
    @Override public Exp visit(Bool e) { return e; }
    @Override public Exp visit(Int e) { return e; }
    @Override public Exp visit(Float e) { return e; }
    @Override public Exp visit(Var e) { return e; }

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

    @Override public Exp visit(App e) {
        return new App(e.e.accept(this), e.es.stream().map(a -> a.accept(this)).toList());
    }

    @Override public Exp visit(Tuple e) {
        return new Tuple(e.es.stream().map(a -> a.accept(this)).toList());
    }

    @Override public Exp visit(Array e) { return new Array(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(Get e) { return new Get(e.e1.accept(this), e.e2.accept(this)); }
    @Override public Exp visit(Put e) { return new Put(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this)); }
}