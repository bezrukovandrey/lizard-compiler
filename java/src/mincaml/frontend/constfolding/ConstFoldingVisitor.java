package mincaml.frontend.constfolding;

import mincaml.frontend.*;
import mincaml.frontend.Float;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConstFoldingVisitor implements ObjVisitor<Exp> {

    private final Map<String, Exp> env;
    private final boolean verbose;

    public ConstFoldingVisitor(boolean verbose) {
        this.env = new HashMap<>();
        this.verbose = verbose;
    }

    public ConstFoldingVisitor() {
        this(false);
    }

    private void log(String msg) {
        if (verbose) {
            System.out.println("[ConstFold] " + msg);
        }
    }

    @Override
    public Exp visit(Unit e) { return e; }

    @Override
    public Exp visit(Bool e) { return e; }

    @Override
    public Exp visit(Int e) { return e; }

    @Override
    public Exp visit(Float e) { return e; }

    @Override
    public Exp visit(Var e) {
        if (env.containsKey(e.id.toString())) {
            return env.get(e.id.toString());
        }
        return e;
    }

    @Override
    public Exp visit(Not e) {
        Exp inner = e.e.accept(this);
        if (inner instanceof Bool b) {
            return new Bool(!b.b);
        }
        return new Not(inner);
    }

    @Override
    public Exp visit(Neg e) {
        Exp inner = e.e.accept(this);
        if (inner instanceof Int i) {
            return new Int(-i.i);
        }
        return new Neg(inner);
    }

    @Override
    public Exp visit(Add e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Int i1 && r instanceof Int i2) {
            return new Int(i1.i + i2.i);
        }
        return new Add(l, r);
    }

    @Override
    public Exp visit(Sub e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Int i1 && r instanceof Int i2) {
            return new Int(i1.i - i2.i);
        }
        return new Sub(l, r);
    }

    @Override
    public Exp visit(FNeg e) {
        Exp inner = e.e.accept(this);
        if (inner instanceof Float f) {
            return new Float(-f.f);
        }
        return new FNeg(inner);
    }

    @Override
    public Exp visit(FAdd e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Float(f1.f + f2.f);
        }
        return new FAdd(l, r);
    }

    @Override
    public Exp visit(FSub e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Float(f1.f - f2.f);
        }
        return new FSub(l, r);
    }

    @Override
    public Exp visit(FMul e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Float(f1.f * f2.f);
        }
        return new FMul(l, r);
    }

    @Override
    public Exp visit(FDiv e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);
        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Float(f1.f / f2.f);
        }
        return new FDiv(l, r);
    }

    @Override
    public Exp visit(Eq e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);

        if (l instanceof Int i1 && r instanceof Int i2) {
            return new Bool(i1.i == i2.i);
        }

        if (l instanceof Bool b1 && r instanceof Bool b2) {
            return new Bool(b1.b == b2.b);
        }

        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Bool(f1.f == f2.f);
        }
        
        return new Eq(l, r);
    }

    @Override
    public Exp visit(LE e) {
        Exp l = e.e1.accept(this);
        Exp r = e.e2.accept(this);

        if (l instanceof Int i1 && r instanceof Int i2) {
            return new Bool(i1.i <= i2.i);
        }
        if (l instanceof Float f1 && r instanceof Float f2) {
            return new Bool(f1.f <= f2.f);
        }
        
        return new LE(l, r);
    }

    @Override
    public Exp visit(If e) {
        Exp cond = e.e1.accept(this);
        if (cond instanceof Bool b) {
            if (b.b) {
                return e.e2.accept(this);
            } else {
                return e.e3.accept(this);
            }
        }

        return new If(cond, e.e2.accept(this), e.e3.accept(this));
    }

    @Override
    public Exp visit(Let e) {
        Exp e1Reduced = e.e1.accept(this);

        boolean isConst = (e1Reduced instanceof Int) || 
                          (e1Reduced instanceof Bool) || 
                          (e1Reduced instanceof Float) ||
                          (e1Reduced instanceof Unit) ||
                          (e1Reduced instanceof Tuple);

        if (isConst) {
            env.put(e.id.toString(), e1Reduced);
        }

        Exp e2Reduced = e.e2.accept(this);

        if (isConst) {
            env.remove(e.id.toString());
        }

        return new Let(e.id, e.t, e1Reduced, e2Reduced);
    }

    @Override
    public Exp visit(LetTuple e) {
        Exp e1Reduced = e.e1.accept(this);

        if (e1Reduced instanceof Tuple t) {
            if (e.ids.size() == t.es.size()) {
                for (int i = 0; i < e.ids.size(); i++) {
                    env.put(e.ids.get(i).toString(), t.es.get(i));
                }
            }
        }

        Exp e2Reduced = e.e2.accept(this);

        if (e1Reduced instanceof Tuple t && e.ids.size() == t.es.size()) {
            for (int i = 0; i < e.ids.size(); i++) {
                env.remove(e.ids.get(i).toString());
            }
        }

        return new LetTuple(e.ids, e.ts, e1Reduced, e2Reduced);
    }

    @Override
    public Exp visit(LetRec e) {
        Exp funBody = e.fd.e.accept(this);
        FunDef newFd = new FunDef(e.fd.id, e.fd.type, e.fd.args, funBody);
        
        Exp next = e.e.accept(this);
        
        return new LetRec(newFd, next);
    }

    @Override
    public Exp visit(App e) {
        Exp fun = e.e.accept(this);
        List<Exp> args = e.es.stream().map(arg -> arg.accept(this)).toList();
        return new App(fun, args);
    }

    @Override
    public Exp visit(Tuple e) {
        List<Exp> args = e.es.stream().map(arg -> arg.accept(this)).toList();
        return new Tuple(args);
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