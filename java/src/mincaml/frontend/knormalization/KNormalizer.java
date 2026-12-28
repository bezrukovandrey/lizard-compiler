package mincaml.frontend.knormalization;

import mincaml.frontend.Exp;

public final class KNormalizer {
    private KNormalizer() {}

    public static Exp kNormalize(Exp ast) {
        return ast.accept(new KNormVisitor());
    }
}
