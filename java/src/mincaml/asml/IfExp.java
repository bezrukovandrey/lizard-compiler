package mincaml.asml;

public class IfExp extends Exp {
    public enum CompOp {
        EQ,
        LE,
        GE
    }

    public final String left;
    public final CompOp op;
    public final VarOrConst right;
    public final Stmt thenBranch;
    public final Stmt elseBranch;

    public IfExp(String left, CompOp op, VarOrConst right, Stmt thenBranch, Stmt elseBranch) {
        this.left = left;
        this.op = op;
        this.right = right;
        this.thenBranch = thenBranch;
        this.elseBranch = elseBranch;
    }

    @Override
    public String toAsml(int indent) {
        String indentStr = " ".repeat(indent);
        StringBuilder sb = new StringBuilder();

        String opStr = switch (op) {
            case EQ -> "=";
            case LE -> "<=";
            case GE -> ">=";
        };

        String rightStr = right.isConst() ? String.valueOf(right.getConst()) : right.getVar();

        sb.append("if ").append(left).append(" ").append(opStr).append(" ").append(rightStr)
          .append(" then (\n");
        sb.append(thenBranch.toAsml(indent + 2));
        sb.append("\n").append(indentStr).append(") else (\n");
        sb.append(elseBranch.toAsml(indent + 2));
        sb.append("\n").append(indentStr).append(")");

        return sb.toString();
    }
}
