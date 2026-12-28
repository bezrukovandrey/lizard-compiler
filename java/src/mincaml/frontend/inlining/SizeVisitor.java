package mincaml.frontend.inlining;
import mincaml.frontend.*;
import mincaml.frontend.Float;

public class SizeVisitor implements ObjVisitor<Integer> {

    @Override
    public Integer visit(Unit e) { return 1; }
    @Override
    public Integer visit(Bool e) { return 1; }
    @Override
    public Integer visit(Int e) { return 1; }
    @Override
    public Integer visit(Float e) { return 1; }
    @Override
    public Integer visit(Var e) { return 1; }

    @Override
    public Integer visit(Not e) { return 1 + e.e.accept(this); }
    @Override
    public Integer visit(Neg e) { return 1 + e.e.accept(this); }
    @Override
    public Integer visit(FNeg e) { return 1 + e.e.accept(this); }

    @Override
    public Integer visit(Add e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(Sub e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(FAdd e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(FSub e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(FMul e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(FDiv e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(Eq e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }
    @Override
    public Integer visit(LE e) { return 1 + e.e1.accept(this) + e.e2.accept(this); }

    @Override
    public Integer visit(If e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this) + e.e3.accept(this);
    }

    @Override
    public Integer visit(Let e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this);
    }

    @Override
    public Integer visit(LetRec e) {
        return 1 + e.fd.e.accept(this) + e.e.accept(this);
    }

    @Override
    public Integer visit(App e) {
        int sumArgs = 0;
        for (Exp arg : e.es) {
            sumArgs += arg.accept(this);
        }
        return 1 + e.e.accept(this) + sumArgs;
    }

    @Override
    public Integer visit(Tuple e) {
        int sum = 0;
        for (Exp exp : e.es) {
            sum += exp.accept(this);
        }
        return 1 + sum;
    }

    @Override
    public Integer visit(LetTuple e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this);
    }

    @Override
    public Integer visit(Array e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this);
    }

    @Override
    public Integer visit(Get e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this);
    }

    @Override
    public Integer visit(Put e) {
        return 1 + e.e1.accept(this) + e.e2.accept(this) + e.e3.accept(this);
    }
}
