package mincaml.asml;

public class IntConst extends Exp {
    public final int value;

    public IntConst(int value) {
        this.value = value;
    }

    @Override
    public String toAsml(int indent) {
        return String.valueOf(value);
    }
}
