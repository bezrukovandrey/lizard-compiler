package mincaml.asml;

public class VarOperand extends VarOrConst {
    public final String id;

    public VarOperand(String id) {
        this.id = id;
    }

    @Override
    public boolean isConst() {
        return false;
    }

    @Override
    public int getConst() {
        throw new RuntimeException("Not a constant");
    }

    @Override
    public String getVar() {
        return id;
    }

    @Override
    public String toString() {
        return id;
    }
}
