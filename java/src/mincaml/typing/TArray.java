package mincaml.typing;

import mincaml.typing.Type;
import java.util.Objects;

public final class TArray extends Type {
    public final Type elem;

    public TArray(Type elem) {
        this.elem = Objects.requireNonNull(elem);
    }

    @Override public String toString() { return elem + " array"; }

    @Override public boolean equals(Object o) {
        if (!(o instanceof TArray other)) return false;
        return elem.equals(other.elem);
    }

    @Override public int hashCode() { return Objects.hash(elem); }
}
