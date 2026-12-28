package mincaml.frontend.alphaconversion;

import mincaml.frontend.Exp;

import java.util.HashMap;

public final class AlphaConvertor {
    private AlphaConvertor() {
    }

    public static Exp alphaConvert(Exp ast) {
        return ast.accept(new AlphaConvVisitor(new HashMap<>()));
    }
}
