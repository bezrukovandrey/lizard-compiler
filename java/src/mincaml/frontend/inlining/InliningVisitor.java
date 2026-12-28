package mincaml.frontend.inlining;
import mincaml.frontend.inlining.SizeVisitor;
import mincaml.frontend.alphaconversion.AlphaConvVisitor;
import mincaml.frontend.*;
import mincaml.frontend.Float;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InliningVisitor implements ObjVisitor<Exp> {

    private final int threshold;
    private final Map<String, FunDef> knownFuncs;
    private final SizeVisitor sizeVisitor;

    public InliningVisitor(int threshold) {
        this.threshold = threshold;
        this.knownFuncs = new HashMap<>();
        this.sizeVisitor = new SizeVisitor();
    }

    private Exp bindArgs(List<Id> params, List<Exp> args, Exp body) {
        if (params.isEmpty()) {
            return body;
        }
        Id param = params.get(0);
        Exp arg = args.get(0);
        Exp inner = bindArgs(params.subList(1, params.size()), args.subList(1, args.size()), body);
        return new Let(param, arg.getType(), arg, inner);
    }

    @Override
    public Exp visit(LetRec e) {
        int size = e.fd.e.accept(sizeVisitor);
        boolean isSmall = size < threshold;
        if (isSmall) {
            knownFuncs.put(e.fd.id.toString(), e.fd);
        }
        Exp newFunBody = e.fd.e.accept(this);
        Exp newCont = e.e.accept(this);
        if (isSmall) {
            knownFuncs.remove(e.fd.id.toString());
        }

        FunDef newFd = new FunDef(e.fd.id, e.fd.type, e.fd.args, newFunBody);
        return new LetRec(newFd, newCont);
    }

    @Override
    public Exp visit(App e) {
        List<Exp> newArgs = e.es.stream().map(arg -> arg.accept(this)).toList();
        if (e.e instanceof Var v) {
            String funcName = v.id.toString();

            if (knownFuncs.containsKey(funcName)) {
                FunDef fd = knownFuncs.get(funcName);
                Exp bodyCopy = fd.e.accept(new AlphaConvVisitor(Map.of())); // for new id names
                Exp inlinedExp = bindArgs(fd.args, newArgs, bodyCopy);
                return inlinedExp;
            }
        }

        return new App(e.e.accept(this), newArgs);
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
    public Exp visit(Var e) { return e; }

    @Override
    public Exp visit(If e) {
        return new If(e.e1.accept(this), e.e2.accept(this), e.e3.accept(this));
    }

    @Override
    public Exp visit(Let e) {
        return new Let(e.id, e.t, e.e1.accept(this), e.e2.accept(this));
    }
    
    @Override
    public Exp visit(LetTuple e) {
        return new LetTuple(e.ids, e.ts, e.e1.accept(this), e.e2.accept(this));
    }

    @Override
    public Exp visit(Not e) { return new Not(e.e.accept(this)); }
    @Override
    public Exp visit(Neg e) { return new Neg(e.e.accept(this)); }
    @Override
    public Exp visit(Add e) { return new Add(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(Sub e) { return new Sub(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(FNeg e) { return new FNeg(e.e.accept(this)); }
    @Override
    public Exp visit(FAdd e) { return new FAdd(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(FSub e) { return new FSub(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(FMul e) { return new FMul(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(FDiv e) { return new FDiv(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(Eq e) { return new Eq(e.e1.accept(this), e.e2.accept(this)); }
    @Override
    public Exp visit(LE e) { return new LE(e.e1.accept(this), e.e2.accept(this)); }

    @Override
    public Exp visit(Tuple e) {
        return new Tuple(e.es.stream().map(el -> el.accept(this)).toList());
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