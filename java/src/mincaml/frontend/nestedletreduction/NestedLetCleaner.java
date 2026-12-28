package mincaml.frontend.nestedletreduction;

import mincaml.frontend.Exp;

public final class NestedLetCleaner {
    private NestedLetCleaner() {}

    public static Exp cleanNestedLetExpressions(Exp ast) {
        return ast.accept(new NestedLetVisitor());
    }
}
