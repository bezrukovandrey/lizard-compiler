package mincaml.backend.allocated;

import java.util.List;
import java.util.Map;


public class AllocatedCall extends AllocatedExp {
    public final String label;
    public final List<String> args;
    public final Map<String, Integer> argOffsets;

    public AllocatedCall(String label, List<String> args, Map<String, Integer> argOffsets) {
        this.label = label;
        this.args = args;
        this.argOffsets = argOffsets;
    }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder("call " + label);
        for (String arg : args) {
            sb.append(" ").append(arg);
            if (argOffsets.containsKey(arg)) {
                sb.append(" [fp, #").append(argOffsets.get(arg)).append("]");
            }
        }
        return sb.toString();
    }
}
