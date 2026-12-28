package mincaml.asml;

public class Let extends Stmt {
    public final String id;
    public final Exp exp;
    public final Stmt body;

    public Let(String id, Exp exp, Stmt body) {
        this.id = id;
        this.exp = exp;
        this.body = body;
    }

    @Override
    public String toAsml(int indent) {
        String spaces = "  ".repeat(indent);
        return spaces + "let " + id + " = " + exp.toAsml(indent) + " in\n" +
               body.toAsml(indent);
    }
}
