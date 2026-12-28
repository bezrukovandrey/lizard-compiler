package mincaml.frontend;

import mincaml.typing.Type;

public abstract class Exp {
    abstract void accept(Visitor v);

    public abstract <E> E accept(ObjVisitor<E> v);

    private Type type = Type.UNKNOWN;

    public Type getType() {
        return type;
    }

    public void setType(Type t) {
        this.type = t;
    }
}
