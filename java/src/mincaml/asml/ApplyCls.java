package mincaml.asml;

import java.util.List;

public class ApplyCls extends Exp {
    public final String closure;
    public final List<String> args;

    public ApplyCls(String closure, List<String> args) {
        this.closure = closure;
        this.args = args;
    }

    @Override
    public String toAsml(int indent) {
        if (args.isEmpty()) {
            return "apply_cls " + closure;
        }
        return "apply_cls " + closure + " " + String.join(" ", args);
    }
}
