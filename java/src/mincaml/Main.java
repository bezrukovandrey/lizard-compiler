package mincaml;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.*;
import java.util.concurrent.Callable;

import mincaml.frontend.FrontendPipeline;
import mincaml.asml.Program;
import mincaml.backend.BackendPipeline;
import mincaml.backend.regalloc.SpillRegAlloc;
import mincaml.backend.armgen.ArmGen;

@Command(
    name = "mincaml",
    description = "MinCaml compiler, compiles .ml files to ARM assembly",
    mixinStandardHelpOptions = true,
    version = "mincaml 1.0 (midterm)"
)
public class Main implements Callable<Integer> {

    @Parameters(index = "0", description = "Input .ml file")
    private File inputFile;

    @Option(names = {"-o", "--output"}, description = "Output file (default: stdout)")
    private File outputFile;

    @Option(names = {"-t", "--typecheck"}, description = "Type check only")
    private boolean typeCheckOnly;

    @Option(names = {"-p", "--parse"}, description = "Parse only")
    private boolean parseOnly;

    @Option(names = {"-asml", "--asml"}, description = "Output ASML instead of ARM assembly")
    private boolean asmlOutput;

    @Option(names = {"-verb", "--verbose"}, description = "Additional logs")
    private boolean verbose;

    @Override
    public Integer call() throws Exception {
        try {
            if (!inputFile.exists()) {
                System.err.println("error: file not found: " + inputFile);
                return 1;
            }

            Program asmlProgram = FrontendPipeline.compile(inputFile.getPath(), verbose, parseOnly, typeCheckOnly);

            if (parseOnly || typeCheckOnly) {
                if (typeCheckOnly) {
                    mincaml.frontend.Exp ast = FrontendPipeline.typeCheck(inputFile.getPath());
                    System.out.println(ast.accept(new mincaml.frontend.JsonVisitor()));
                } else {
                    System.err.println("success");
                }
                return 0;
            }

            String output;
            if (asmlOutput) {
                output = asmlProgram.toString();
            } else {
                BackendPipeline backend = new BackendPipeline(new SpillRegAlloc(), new ArmGen());
                output = backend.compile(asmlProgram);
            }

            if (outputFile != null) {
                try (FileWriter fw = new FileWriter(outputFile)) {
                    fw.write(output);
                }
            } else {
                System.out.println(output);
            }

            return 0;

        } catch (Exception e) {
            System.err.println("error: " + e.getMessage());
            if (System.getenv("DEBUG") != null) {
                e.printStackTrace();
            }
            return 1;
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Main()).execute(args);
        System.exit(exitCode);
    }
}
