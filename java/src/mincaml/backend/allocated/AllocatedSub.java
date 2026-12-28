package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;

public class AllocatedSub extends AllocatedExp {
    public final String left;
    public final int leftOffset;
    public final VarOrConst right;

    public AllocatedSub(String left, int leftOffset, VarOrConst right) {
        this.left = left;
        this.leftOffset = leftOffset;
        this.right = right;
    }

    @Override
    public String toDebugString() {
        return "sub " + left + " [fp, #" + leftOffset + "] " + right;
    }
}
