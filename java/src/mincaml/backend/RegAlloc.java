package mincaml.backend;

import mincaml.asml.Program;
import mincaml.backend.allocated.AllocatedProgram;

public interface RegAlloc {
    AllocatedProgram allocate(Program prog);
}
