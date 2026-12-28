package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;
import java.util.List;

public class AllocatedApplyCls extends AllocatedExp {
    public final int closureOffset;
    public final List<VarOrConst> args;

    public AllocatedApplyCls(int closureOffset, List<VarOrConst> args) {
        this.closureOffset = closureOffset;
        this.args = args;
    }

    @Override
    public String toDebugString() {
        StringBuilder sb = new StringBuilder("apply_cls [fp, #" + closureOffset + "]");
        for (VarOrConst arg : args) {
            String argStr = arg.isConst() ? String.valueOf(arg.getConst()) : arg.getVar();
            sb.append(" ").append(argStr);
        }
        return sb.toString();
    }
}
