package mincaml.typing;

import mincaml.typing.Type;
import java.util.List;
import java.util.Objects;

public final class TTuple extends Type {
    public final List<Type> elems;

    public TTuple(List<Type> elems) {
        this.elems = List.copyOf(elems);
    }

    @Override public String toString() { return "tuple" + elems; }

    @Override public boolean equals(Object o) {
        if (!(o instanceof TTuple other)) return false;
        return elems.equals(other.elems);
    }

    @Override public int hashCode() { return Objects.hash(elems); }
}
