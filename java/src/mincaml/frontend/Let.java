
package mincaml.frontend;

import mincaml.typing.Type;

public class Let extends Exp {
    public final Id id;
    public final Type t; // binder type: type of variable 'id' (must match e1.type after typing)
    public final Exp e1; // bound expression
    public final Exp e2; // body

    // Typing invariants (after successful type inference):
    // 1) e1.type == t
    // 2) this.type == e2.type (type of whole 'let ... in ...' expression)

    public Let(Id id, Type t, Exp e1, Exp e2) {
        this.id = id;
        this.t = t;
        this.e1 = e1;
        this.e2 = e2;
    }

    public <E> E accept(ObjVisitor<E> v) {
        return v.visit(this);
    }
    void accept(Visitor v) {
        v.visit(this);
    }
}
