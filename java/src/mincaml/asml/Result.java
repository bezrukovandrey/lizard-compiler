package mincaml.asml;

public class Result extends Stmt {
    public final Exp exp;

    public Result(Exp exp) {
        this.exp = exp;
    }

    @Override
    public String toAsml(int indent) {
        String spaces = "  ".repeat(indent);
        return spaces + exp.toAsml(indent);
    }
}
