package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;

public class AllocatedMemRead extends AllocatedExp {
    public final int addrOffset;
    public final VarOrConst offset;

    public AllocatedMemRead(int addrOffset, VarOrConst offset) {
        this.addrOffset = addrOffset;
        this.offset = offset;
    }

    @Override
    public String toDebugString() {
        String offsetStr = offset.isConst() ? String.valueOf(offset.getConst()) : offset.getVar();
        return "mem([fp, #" + addrOffset + "] + " + offsetStr + ")";
    }
}
