package mincaml.typing;
import java.util.*;

public class TypeSolver {

    private static class Equation {
        public final Type left;
        public final Type right;
        public Equation(Type left, Type right) {
            this.left = left;
            this.right = right;
        }
    }

    private final List<Equation> equations = new ArrayList<>();

    public void addEquation(Type t1, Type t2) {
        equations.add(new Equation(t1, t2));
    }

    private Type deref(Type t) {
        if (t instanceof TVar var && var.link != null) {
            var.link = deref(var.link);
            return var.link;
        }
        return t;
    }

    public void solve() throws TypeCheckError {
        while (!equations.isEmpty()) {
            Equation eq = equations.remove(0);
            unify(eq.left, eq.right);
        }
    }

    private void unify(Type t1, Type t2) throws TypeCheckError {
        t1 = deref(t1);
        t2 = deref(t2);

        if (t1 == t2 || t1.equals(t2)) return;

        if (t1 instanceof TVar var1) {
            if (occurs(var1, t2)) throw new TypeCheckError("Occurs check failed: cyclic type expected", -1, -1);
            var1.link = t2;
        } else if (t2 instanceof TVar var2) {
            if (occurs(var2, t1)) throw new TypeCheckError("Occurs check failed: cyclic type expected", -1, -1);
            var2.link = t1;
        } else if (t1 instanceof TFun f1 && t2 instanceof TFun f2) {
            if (f1.args.size() != f2.args.size()) 
                throw new TypeCheckError("Function arity mismatch: " + f1 + " vs " + f2, -1, -1);
            for (int i = 0; i < f1.args.size(); i++) {
                addEquation(f1.args.get(i), f2.args.get(i));
            }
            addEquation(f1.ret, f2.ret);
        } else if (t1 instanceof TTuple tup1 && t2 instanceof TTuple tup2) {
            if (tup1.elems.size() != tup2.elems.size()) 
                throw new TypeCheckError("Tuple size mismatch", -1, -1);
            for (int i = 0; i < tup1.elems.size(); i++) {
                addEquation(tup1.elems.get(i), tup2.elems.get(i));
            }
        } else if (t1 instanceof TArray arr1 && t2 instanceof TArray arr2) {
            addEquation(arr1.elem, arr2.elem);
        } else {
            throw new TypeCheckError("Type mismatch: cannot unify " + t1 + " with " + t2, -1, -1);
        }
    }

    private boolean occurs(TVar v, Type t) {
        t = deref(t);
        if (t == v) return true;
        if (t instanceof TFun f) {
            for (Type arg : f.args) if (occurs(v, arg)) return true;
            return occurs(v, f.ret);
        }
        if (t instanceof TTuple tup) {
            for (Type e : tup.elems) if (occurs(v, e)) return true;
            return false;
        }
        if (t instanceof TArray arr) return occurs(v, arr.elem);
        return false;
    }
}