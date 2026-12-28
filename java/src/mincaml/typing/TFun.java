package mincaml.typing;

import mincaml.typing.Type;
import java.util.List;
import java.util.Objects;

public final class TFun extends Type {
    public final List<Type> args;
    public final Type ret;

    public TFun(List<Type> args, Type ret) {
        this.args = List.copyOf(args);
        this.ret = Objects.requireNonNull(ret);
    }

    @Override public String toString() {
        return "(" + args + " -> " + ret + ")";
    }

    @Override public boolean equals(Object o) {
        if (!(o instanceof TFun other)) return false;
        return args.equals(other.args) && ret.equals(other.ret);
    }

    @Override public int hashCode() {
        return Objects.hash(args, ret);
    }
}
