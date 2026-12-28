package mincaml.frontend.elimination;

import mincaml.frontend.*;
import mincaml.frontend.Float;

public class UsageVisitor implements ObjVisitor<Boolean> {
    private final Id target;

    public UsageVisitor(Id target) {
        this.target = target;
    }

    @Override
    public Boolean visit(Var e) {
        return e.id.equals(target);
    }

    @Override public Boolean visit(Unit e) { return false; }
    @Override public Boolean visit(Bool e) { return false; }
    @Override public Boolean visit(Int e) { return false; }
    @Override public Boolean visit(Float e) { return false; }

    @Override public Boolean visit(Not e) { return e.e.accept(this); }
    @Override public Boolean visit(Neg e) { return e.e.accept(this); }
    @Override public Boolean visit(FNeg e) { return e.e.accept(this); }

    @Override public Boolean visit(Add e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(Sub e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(FAdd e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(FSub e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(FMul e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(FDiv e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(Eq e) { return e.e1.accept(this) || e.e2.accept(this); }
    @Override public Boolean visit(LE e) { return e.e1.accept(this) || e.e2.accept(this); }

    @Override
    public Boolean visit(If e) {
        return e.e1.accept(this) || e.e2.accept(this) || e.e3.accept(this);
    }

    @Override
    public Boolean visit(Let e) {
        return e.e1.accept(this) || e.e2.accept(this);
    }

    @Override
    public Boolean visit(LetRec e) {
        return e.fd.e.accept(this) || e.e.accept(this);
    }

    @Override
    public Boolean visit(App e) {
        if (e.e.accept(this)) return true;
        for (Exp arg : e.es) {
            if (arg.accept(this)) return true;
        }
        return false;
    }

    @Override
    public Boolean visit(Tuple e) {
        for (Exp exp : e.es) {
            if (exp.accept(this)) return true;
        }
        return false;
    }

    @Override
    public Boolean visit(LetTuple e) {
        return e.e1.accept(this) || e.e2.accept(this);
    }

    @Override
    public Boolean visit(Array e) {
        return e.e1.accept(this) || e.e2.accept(this);
    }

    @Override
    public Boolean visit(Get e) {
        return e.e1.accept(this) || e.e2.accept(this);
    }

    @Override
    public Boolean visit(Put e) {
        return e.e1.accept(this) || e.e2.accept(this) || e.e3.accept(this);
    }
}