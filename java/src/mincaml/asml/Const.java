package mincaml.asml;

public class Const extends VarOrConst {
    public final int value;

    public Const(int value) {
        this.value = value;
    }

    @Override
    public boolean isConst() {
        return true;
    }

    @Override
    public int getConst() {
        return value;
    }

    @Override
    public String getVar() {
        throw new RuntimeException("Not a variable");
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}
