package mincaml.typing;

public abstract class Type {
    private static int x = 0;
    public static Type gen() {
        return new TVar("?" + x++);
    }

    public static final TUnit TUnit = new TUnit();
    public static final TBool TBool = new TBool();
    public static final TInt TInt = new TInt();
    public static final TFloat TFloat = new TFloat();
    public static final TUnknown UNKNOWN = new TUnknown();

    public static class FuncType extends Type {
        public final java.util.List<Type> args;
        public final Type ret;
        public FuncType(java.util.List<Type> args, Type ret) {
            this.args = java.util.List.copyOf(args);
            this.ret = ret;
        }

        public java.util.List<Type> paramTypes() {
            return args;
        }

        public Type returnType() {
            return ret;
        }
    }

    public static class TupleType extends Type {
        public final java.util.List<Type> elems;
        public TupleType(java.util.List<Type> elems) {
            this.elems = java.util.List.copyOf(elems);
        }
    }

    public static class ArrayType extends Type {
        public final Type elem;
        public ArrayType(Type elem) {
            this.elem = elem;
        }

        public Type elementType() {
            return elem;
        }
    }

    private static final class TUnknown extends Type {
        @Override public String toString() { return "unknown"; }
    }
}
