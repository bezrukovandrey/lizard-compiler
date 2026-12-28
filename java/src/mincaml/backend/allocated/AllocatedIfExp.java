package mincaml.backend.allocated;

import mincaml.asml.IfExp.CompOp;
import mincaml.asml.VarOrConst;

public class AllocatedIfExp extends AllocatedExp {
    public final int leftOffset;
    public final CompOp op;
    public final VarOrConst right;
    public final AllocatedStmt thenBranch;
    public final AllocatedStmt elseBranch;

    public AllocatedIfExp(int leftOffset, CompOp op, VarOrConst right,
                          AllocatedStmt thenBranch, AllocatedStmt elseBranch) {
        this.leftOffset = leftOffset;
        this.op = op;
        this.right = right;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    @Override
    public String toDebugString() {
        String opStr = switch (op) {
            case EQ -> "=";
            case LE -> "<=";
            case GE -> ">=";
        };
        String rightStr = right.isConst() ? String.valueOf(right.getConst()) : right.getVar();
        return "if [fp, #" + leftOffset + "] " + opStr + " " + rightStr + " then ... else ...";
    }
}
