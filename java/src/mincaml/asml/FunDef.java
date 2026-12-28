package mincaml.asml;

import java.util.List;

public class FunDef {
    public final String name;
    public final List<String> params;
    public final Stmt body;

    public FunDef(String name, List<String> params, Stmt body) {
        this.name = name;
        this.params = params;
        this.body = body;
    }

    public String toAsml(int indent) {
        StringBuilder sb = new StringBuilder();
        String indentStr = " ".repeat(indent);

        sb.append(indentStr).append("let rec ").append(name);

        for (String param : params) {
            sb.append(" ").append(param);
        }

        sb.append(" =\n");
        sb.append(body.toAsml(indent + 2));

        return sb.toString();
    }
}
