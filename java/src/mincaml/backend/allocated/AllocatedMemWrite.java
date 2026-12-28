package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;

public class AllocatedMemWrite extends AllocatedExp {
    public final int addrOffset;
    public final VarOrConst offset;
    public final int valueOffset;

    public AllocatedMemWrite(int addrOffset, VarOrConst offset, int valueOffset) {
        this.addrOffset = addrOffset;
        this.offset = offset;
        this.valueOffset = valueOffset;
    }

    @Override
    public String toDebugString() {
        String offsetStr = offset.isConst() ? String.valueOf(offset.getConst()) : offset.getVar();
        return "mem([fp, #" + addrOffset + "] + " + offsetStr + ") <- [fp, #" + valueOffset + "]";
    }
}
