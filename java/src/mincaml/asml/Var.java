package mincaml.asml;

public class Var extends Exp {
    public final String id;

    public Var(String id) {
        this.id = id;
    }

    @Override
    public String toAsml(int indent) {
        return id;
    }
}
