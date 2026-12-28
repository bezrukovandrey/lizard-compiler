package mincaml.backend.allocated;

import java.util.*;

public class AllocatedProgram {
    public final List<AllocatedFunDef> functions;
    public final AllocatedStmt main;
    public final Map<String, Integer> varToOffset;
    public final int stackSize;

    public AllocatedProgram(List<AllocatedFunDef> functions, AllocatedStmt main,
                           Map<String, Integer> varToOffset, int stackSize) {
        this.functions = functions;
        this.main = main;
        this.varToOffset = varToOffset;
        this.stackSize = stackSize;
    }

    public AllocatedProgram(AllocatedStmt main, Map<String, Integer> varToOffset, int stackSize) {
        this.functions = new ArrayList<>();
        this.main = main;
        this.varToOffset = varToOffset;
        this.stackSize = stackSize;
    }
}
