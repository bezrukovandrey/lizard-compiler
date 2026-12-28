package mincaml.frontend.nestedletreduction;
import mincaml.frontend.*;
import mincaml.frontend.Float;

import java.util.List;

public class NestedLetVisitor implements ObjVisitor<Exp> {
    public NestedLetVisitor() {
    }

    // insert "let x = <rhs> in body" into the tail position of rhs
    // if rhs is a Let / LetRec / LetTuple, push inside; otherwise build the Let now
    private Exp insert(Let outer, Exp rhsReduced, Exp bodyReduced) {
        if (rhsReduced instanceof Let inner) {
            // let x = (let y = e3 in e4) in body
            // => let y = e3 in (let x = e4 in body)
            Exp pushed = insert(outer, inner.e2, bodyReduced);

            return new Let(inner.id, inner.t, inner.e1, pushed);
        }

        if (rhsReduced instanceof LetRec lr) {
            // keep let rec intact; push outer let into its continuation
            Exp pushed = insert(outer, lr.e, bodyReduced);

            return new LetRec(lr.fd, pushed);
        }

        if (rhsReduced instanceof LetTuple lt) {
            // keep destructuring intact; push outer let into its continuation
            Exp pushed = insert(outer, lt.e2, bodyReduced);

            return new LetTuple(lt.ids, lt.ts, lt.e1, pushed);
        }

        if (rhsReduced instanceof If ifExpr) {
            Exp thenBranch = insert(outer, ifExpr.e2, bodyReduced);
            Exp elseBranch = insert(outer, ifExpr.e3, bodyReduced);

            return new If(ifExpr.e1, thenBranch, elseBranch);
        }

        return new Let(outer.id, outer.t, rhsReduced, bodyReduced);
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
        return e;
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
        return new If(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this));
    }

    @Override
    public Exp visit(Let e) {
        Exp rhs = e.e1.accept(this);
        Exp body = e.e2.accept(this);

        return insert(e, rhs, body);
    }

    @Override
    public Exp visit(LetRec e) {
        // do NOT flatten "let rec" itself; just recurse into bodies
        FunDef fd = e.fd;
        Exp funBody = fd.e.accept(this);
        FunDef fd2 = new FunDef(fd.id, fd.type, fd.args, funBody);

        Exp cont = e.e.accept(this);

        return new LetRec(fd2, cont);
    }

    @Override
    public Exp visit(App e) {
        Exp fn = e.e.accept(this);
        List<Exp> args = e.es.stream().map(x -> x.accept(this)).toList();

        return new App(fn, args);
    }

    @Override
    public Exp visit(Tuple e) {
        List<Exp> xs = e.es.stream().map(x -> x.accept(this)).toList();

        return new Tuple(xs);
    }

    @Override
    public Exp visit(LetTuple e) {
        Exp rhs = e.e1.accept(this);
        Exp body = e.e2.accept(this);

        return new LetTuple(e.ids, e.ts, rhs, body);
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
