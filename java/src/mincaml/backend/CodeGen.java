package mincaml.backend;

import mincaml.backend.allocated.AllocatedProgram;

public interface CodeGen {
    String generate(AllocatedProgram prog);
}
