package mincaml.asml;

import java.util.List;
import java.util.ArrayList;

public class Program {
    public final List<FunDef> functions;
    public final Stmt main;

    public Program(List<FunDef> functions, Stmt main) {
        this.functions = functions;
        this.main = main;
    }

    public Program(Stmt main) {
        this.functions = new ArrayList<>();
        this.main = main;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        for (FunDef fun : functions) {
            sb.append(fun.toAsml(0));
            sb.append("\n\n");
        }

        sb.append("let _ =\n");
        sb.append(main.toAsml(1));

        return sb.toString();
    }
}
