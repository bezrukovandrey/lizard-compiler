package mincaml.asml;

public class Add extends Exp {
    public final String left;
    public final VarOrConst right;

    public Add(String left, VarOrConst right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toAsml(int indent) {
        return "add " + left + " " + right;
    }
}
