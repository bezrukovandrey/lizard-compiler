package mincaml.backend.allocated;

public class AllocatedLet extends AllocatedStmt {
    public final String id;
    public final int offset;
    public final AllocatedExp exp;
    public final AllocatedStmt body;

    public AllocatedLet(String id, int offset, AllocatedExp exp, AllocatedStmt body) {
        this.id = id;
        this.offset = offset;
        this.exp = exp;
        this.body = body;
    }

    @Override
    public String toDebugString(int indent) {
        String spaces = "  ".repeat(indent);
        return spaces + "let " + id + " [fp, #" + offset + "] = " +
               exp.toDebugString() + " in\n" + body.toDebugString(indent);
    }
}
