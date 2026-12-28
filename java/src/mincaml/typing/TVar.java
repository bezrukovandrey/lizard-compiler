package mincaml.typing;

import mincaml.typing.Type;

public final class TVar extends Type {
    public final String name;
    public Type link = null; // link for unification

    public TVar(String name) { this.name = name; }
}
