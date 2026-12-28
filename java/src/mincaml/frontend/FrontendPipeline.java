package mincaml.frontend;

import java.io.*;
import java.util.Map;

import mincaml.typing.*;
import mincaml.frontend.knormalization.KNormVisitor;
import mincaml.frontend.alphaconversion.AlphaConvVisitor;
import mincaml.frontend.nestedletreduction.NestedLetCleaner;
import mincaml.frontend.betareduction.BetaReductionVisitor;
import mincaml.frontend.PrintVisitor;
import mincaml.frontend.inlining.InliningVisitor;
import mincaml.frontend.constfolding.ConstFoldingVisitor;
import mincaml.frontend.elimination.EliminationVisitor;
import mincaml.asml.Program;

public class FrontendPipeline {

    public static Program compile(String inputFile, boolean verbose, boolean parseOnly, boolean typeCheckOnly) throws Exception {
        Parser parser = new Parser(new Lexer(new FileReader(inputFile)));
        Exp ast = (Exp) parser.parse().value;

        if (verbose || parseOnly) {
            System.out.println("\nparsed\n");
        }
        if (parseOnly) {
            return null;
        }

        try {
            TypeChecker.infer(ast);
        } catch (TypeCheckError e) {
            System.out.println("\ntype error: " + e.getMessage());
            throw e;
        }

        if (verbose) {
            ast.accept(new PrintVisitor());
        }

        if (verbose || typeCheckOnly) {
            System.out.println("\ntyped");
        }
        if (typeCheckOnly) {
            ast.accept(new JsonVisitor());
            return null;
        }

        ast = ast.accept(new KNormVisitor());
        
        if (verbose) {
            System.out.println("\nK-Normalization done:");
            ast.accept(new PrintVisitor());
        }

        ast = ast.accept(new AlphaConvVisitor(Map.of()));
        
        if (verbose) {
            System.out.println("\nAlpha-Conversion done:");
            ast.accept(new PrintVisitor());
        }

        ast = NestedLetCleaner.cleanNestedLetExpressions(ast);

        if (verbose) {
            System.out.println("\nNested let processing done:");
            ast.accept(new PrintVisitor());
        }

        int inlineThreshold = 20; 
        ast = ast.accept(new InliningVisitor(inlineThreshold));

        if (verbose) {
            System.out.println("\nInline expansion done:");
            ast.accept(new PrintVisitor());
        }

        ast = ast.accept(new BetaReductionVisitor(verbose));
        
        if (verbose) {
            System.out.println("\nBeta-Reduction done:");
            ast.accept(new PrintVisitor());
        }

        ast = ast.accept(new ConstFoldingVisitor(verbose));

        if (verbose) {
            System.out.println("\nConstant Folding done:");
            ast.accept(new PrintVisitor());
            System.out.println();
        }

        ast = ast.accept(new EliminationVisitor(verbose));

        if (verbose) {
            System.out.println("\nElimination of unused definitions done:");
            ast.accept(new PrintVisitor());
        }

        ASMLConverter asmlConverter = new ASMLConverter();
        Program asmlProgram = asmlConverter.convert(ast);

        if (verbose) {
            System.out.println("\nconverted to asml");
        }

        return asmlProgram;
    }

    public static Exp typeCheck(String inputFile) throws Exception {
        Parser parser = new Parser(new Lexer(new FileReader(inputFile)));
        Exp ast = (Exp) parser.parse().value;
        TypeChecker.infer(ast);
        return ast;
    }
}
