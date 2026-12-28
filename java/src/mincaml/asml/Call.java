package mincaml.asml;

import java.util.List;
import java.util.stream.Collectors;

public class Call extends Exp {
    public final String label;
    public final List<String> args;

    public Call(String label, List<String> args) {
        this.label = label;
        this.args = args;
    }

    @Override
    public String toAsml(int indent) {
        if (args.isEmpty()) {
            return "call " + label;
        }
        return "call " + label + " " + String.join(" ", args);
    }
}
