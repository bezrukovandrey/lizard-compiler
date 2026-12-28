package mincaml.backend.allocated;

import java.util.List;
import java.util.Map;

public class AllocatedFunDef {
    public final String name;
    public final List<String> params;
    public final AllocatedStmt body;
    public final Map<String, Integer> varToOffset;
    public final int stackSize;

    public AllocatedFunDef(String name, List<String> params, AllocatedStmt body,
                          Map<String, Integer> varToOffset, int stackSize) {
        this.name = name;
        this.params = params;
        this.body = body;
        this.varToOffset = varToOffset;
        this.stackSize = stackSize;
    }
}
