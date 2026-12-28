package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;

public class AllocatedAdd extends AllocatedExp {
    public final String left;
    public final int leftOffset;
    public final VarOrConst right;

    public AllocatedAdd(String left, int leftOffset, VarOrConst right) {
        this.left = left;
        this.leftOffset = leftOffset;
        this.right = right;
    }

    @Override
    public String toDebugString() {
        return "add " + left + " [fp, #" + leftOffset + "] " + right;
    }
}
