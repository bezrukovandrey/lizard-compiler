package mincaml.frontend.knormalization;

import mincaml.frontend.*;
import mincaml.frontend.Float;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class KNormVisitor implements ObjVisitor<Exp> {

    private boolean isAtom(Exp exp) {
        return exp instanceof Var ||
                exp instanceof Int ||
                exp instanceof Bool ||
                exp instanceof Float ||
                exp instanceof Unit;
    }

    private Exp insertLet(Exp exp, Function<Exp, Exp> k) {
        Exp normalized = exp.accept(this);
        if (isAtom(normalized)) {
            return k.apply(normalized);
        }

        // if not atom - introduce let-expression
        var tempVarId = Id.gen();
        var tempType = mincaml.typing.Type.gen();
        return new Let(tempVarId, tempType, normalized, k.apply(new Var(tempVarId)));
    }

    private Exp insertLets(List<Exp> args, int i, List<Exp> acc, Function<List<Exp>, Exp> k) {
        if (i == args.size()) return k.apply(acc);
        return insertLet(args.get(i), a -> {
            acc.add(a);
            return insertLets(args, i + 1, acc, k);
        });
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
    public Exp visit(Not e) {
        return insertLet(e.e, a -> new Not(a));
    }

    @Override
    public Exp visit(Neg e) {
        return insertLet(e.e, a -> new Neg(a));
    }

    @Override
    public Exp visit(Add e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new Add(a, b))
        );
    }

    @Override
    public Exp visit(Sub e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new Sub(a, b))
        );
    }

    @Override
    public Exp visit(FNeg e) {
        return insertLet(e.e, a -> new FNeg(a));
    }

    @Override
    public Exp visit(FAdd e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new FAdd(a, b))
        );
    }

    @Override
    public Exp visit(FSub e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new FSub(a, b))
        );
    }

    @Override
    public Exp visit(FMul e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new FMul(a, b))
        );
    }

    @Override
    public Exp visit(FDiv e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new FDiv(a, b))
        );
    }

    @Override
    public Exp visit(Eq e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new Eq(a, b))
        );
    }

    @Override
    public Exp visit(LE e) {
        return insertLet(e.e1, a ->
                insertLet(e.e2, b -> new LE(a, b))
        );
    }

    @Override
    public Exp visit(If e) {
        Exp thenK = e.e2.accept(this);
        Exp elseK = e.e3.accept(this);
        Exp cond = e.e1;

        if (cond instanceof Not n) {
            return new If(n.e, elseK, thenK).accept(this);
        }

        if (cond instanceof Eq eq) {
            return insertLet(eq.e1, a ->
                    insertLet(eq.e2, b -> new If(new Eq(a, b), thenK, elseK)));
        }

        if (cond instanceof LE le) {
            return insertLet(le.e1, a ->
                    insertLet(le.e2, b -> new If(new LE(a, b), thenK, elseK)));
        }

        return insertLet(cond, c -> new If(c, thenK, elseK));
    }

    @Override
    public Exp visit(Let e) {
        Exp rhs = e.e1.accept(this);
        Exp body = e.e2.accept(this);

        return new Let(e.id, e.t, rhs, body);
    }

    @Override
    public Exp visit(Var e) {
        return e;
    }

    @Override
    public Exp visit(LetRec e) {
        FunDef fd = e.fd;
        Exp funBodyK = fd.e.accept(this);

        FunDef fdK = new FunDef(fd.id, fd.type, fd.args, funBodyK);
        Exp contK = e.e.accept(this);

        return new LetRec(fdK, contK);
    }

    @Override
    public Exp visit(App e) {
        return insertLet(e.e, f ->
                insertLets(e.es, 0, new ArrayList<>(), atoms -> new App(f, atoms))
        );
    }

    @Override
    public Exp visit(Tuple e) {
        return insertLets(e.es, 0, new ArrayList<>(), atoms -> new Tuple(atoms));
    }

    @Override
    public Exp visit(LetTuple e) {
        return insertLet(e.e1, tup ->
                new LetTuple(e.ids, e.ts, tup, e.e2.accept(this))
        );
    }

    @Override
    public Exp visit(Array e) {
        return insertLet(e.e1, size ->
                insertLet(e.e2, init -> new Array(size, init))
        );
    }

    @Override
    public Exp visit(Get e) {
        return insertLet(e.e1, arr ->
                insertLet(e.e2, idx -> new Get(arr, idx))
        );
    }

    @Override
    public Exp visit(Put e) {
        return insertLet(e.e1, arr ->
                insertLet(e.e2, idx ->
                        insertLet(e.e3, v -> new Put(arr, idx, v))
                )
        );
    }
}
