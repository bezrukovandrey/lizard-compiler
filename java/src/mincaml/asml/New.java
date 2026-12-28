package mincaml.asml;

public class New extends Exp {
    public final VarOrConst size;

    public New(VarOrConst size) {
        this.size = size;
    }

    @Override
    public String toAsml(int indent) {
        if (size.isConst()) {
            return "new " + size.getConst();
        } else {
            return "new " + size.getVar();
        }
    }
}
