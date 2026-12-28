package mincaml.asml;

public class Sub extends Exp {
    public final String left;
    public final VarOrConst right;

    public Sub(String left, VarOrConst right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public String toAsml(int indent) {
        return "sub " + left + " " + right;
    }
}
