package mincaml.backend.allocated;

import mincaml.asml.VarOrConst;

public class AllocatedNew extends AllocatedExp {
    public final VarOrConst size;

    public AllocatedNew(VarOrConst size) {
        this.size = size;
    }

    @Override
    public String toDebugString() {
        String sizeStr = size.isConst() ? String.valueOf(size.getConst()) : size.getVar();
        return "new " + sizeStr;
    }
}
