package mincaml.asml;

import java.util.List;

public class MakeCls extends Exp {
    public final String label;
    public final List<String> freeVars;

    public MakeCls(String label, List<String> freeVars) {
        this.label = label;
        this.freeVars = freeVars;
    }

    @Override
    public String toAsml(int indent) {
        if (freeVars.isEmpty()) {
            return "make_cls " + label;
        }
        return "make_cls " + label + " " + String.join(" ", freeVars);
    }
}
