package mincaml.asml;

public class Neg extends Exp {
    public final String id;

    public Neg(String id) {
        this.id = id;
    }

    @Override
    public String toAsml(int indent) {
        return "neg " + id;
    }
}
