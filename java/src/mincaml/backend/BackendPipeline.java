package mincaml.backend;

import mincaml.asml.Program;
import mincaml.backend.allocated.AllocatedProgram;

public class BackendPipeline {
    private final RegAlloc regAlloc;
    private final CodeGen codeGen;

    public BackendPipeline(RegAlloc regAlloc, CodeGen codeGen) {
        this.regAlloc = regAlloc;
        this.codeGen = codeGen;
    }

    public String compile(Program prog) {
        AllocatedProgram allocated = regAlloc.allocate(prog);
        String code = codeGen.generate(allocated);
        return code;
    }
}
