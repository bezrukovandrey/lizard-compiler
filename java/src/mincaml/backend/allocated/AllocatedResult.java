package mincaml.backend.allocated;

public class AllocatedResult extends AllocatedStmt {
    public final AllocatedExp exp;

    public AllocatedResult(AllocatedExp exp) {
        this.exp = exp;
    }

    @Override
    public String toDebugString(int indent) {
        String spaces = "  ".repeat(indent);
        return spaces + exp.toDebugString();
    }
}
