package mincaml.backend.allocated;

import java.util.List;

public class AllocatedMakeCls extends AllocatedExp {
    public final String label;
    public final List<Integer> freeVarOffsets;

    public AllocatedMakeCls(String label, List<Integer> freeVarOffsets) {
        this.label = label;
        this.freeVarOffsets = freeVarOffsets;
    }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder("make_cls " + label);
        for (int offset : freeVarOffsets) {
            sb.append(" [fp, #").append(offset).append("]");
        }
        return sb.toString();
    }
}
