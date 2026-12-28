package mincaml.backend.armgen;

import mincaml.asml.*;
import mincaml.backend.CodeGen;
import mincaml.backend.allocated.*;
import java.util.*;

public class ArmGen implements CodeGen {
    private final ArmBuilder arm;
    private int labelCounter;
    private Map<String, Integer> varToOffset;

    public ArmGen() {
        this.arm = new ArmBuilder();
        this.labelCounter = 0;
    }

    // heap pointer register
    private static final String HEAP_PTR = "r10";

    private void generateCreateArrayFunction() {
        arm.directive(".global _min_caml_create_array")
           .newline()
           .label("_min_caml_create_array")
           .comment("r0 = size, r1 = init_value")
           .push("fp", "lr")
           .mov("fp", "sp")
           .newline();

        arm.mov("r2", "r0")
           .add("r2", "r2", "r2")
           .add("r2", "r2", "r2")
           .newline();

        arm.mov("r3", HEAP_PTR)
           .add(HEAP_PTR, HEAP_PTR, "r2")
           .newline();

        arm.mov("r4", 0)
           .mov("r5", "r3")
           .newline();

        String loopLabel = "create_array_loop";
        String endLabel = "create_array_end";

        arm.label(loopLabel)
           .cmp("r4", "r0")
           .branch("bge", endLabel)
           .newline();

        arm.str("r1", "r5", 0)
           .add("r4", "r4", 1)
           .add("r5", "r5", 4)
           .b(loopLabel)
           .newline();

        arm.label(endLabel)
           .mov("r0", "r3")
           .newline();

        arm.mov("sp", "fp")
           .pop("fp", "lr")
           .bx("lr")
           .newline()
           .newline();
    }

    @Override
    public String generate(AllocatedProgram prog) {
        arm.clear();

        arm.directive(".text")
           .newline();

        generateCreateArrayFunction();

        for (AllocatedFunDef fun : prog.functions) {
            generateFunction(fun);
            arm.newline();
        }

        this.varToOffset = prog.varToOffset;
        arm.directive(".global _start")
           .newline()
           .label("_start");

        arm.mov("fp", "sp");

        if (prog.stackSize > 0) {
            arm.sub("sp", "sp", prog.stackSize);
        }

        arm.ldr(HEAP_PTR, "_heap_start");

        generateStmt(prog.main, "r0");

        arm.bl("_min_caml_exit");

        arm.newline()
           .directive(".data")
           .newline()
           .label("_heap_start")
           .directive(".space 100000");  // 100KB heap

        return arm.toString();
    }

    private void generateFunction(AllocatedFunDef fun) {
        this.varToOffset = fun.varToOffset;

        String sanitizedName = sanitizeLabel(fun.name);
        arm.directive(".global " + sanitizedName)
           .newline()
           .label(sanitizedName);

        generatePrologue(fun.stackSize);

        String[] paramRegs = {"r0", "r1", "r2", "r3"};

        for (int i = 0; i < fun.params.size(); i++) {
            String param = fun.params.get(i);
            int localOffset = fun.varToOffset.get(param);

            if (i < 4) {
                arm.str(paramRegs[i], "fp", localOffset);
            } else {
                int callerOffset = 8 + (i - 4) * 4;
                arm.ldr("r4", "fp", callerOffset)
                   .str("r4", "fp", localOffset);
            }
        }

        if (fun.params.size() > 0) {
            arm.newline();
        }

        generateStmt(fun.body, "r0");
        generateEpilogue(fun.stackSize);
    }

    private void generatePrologue(int stackSize) {
        arm.push("fp", "lr")
           .mov("fp", "sp");

        if (stackSize > 0) {
            arm.sub("sp", "sp", stackSize);
        }

        arm.newline();
    }

    private void generateEpilogue(int stackSize) {
        arm.newline();

        if (stackSize > 0) {
            arm.add("sp", "sp", stackSize);
        }

        arm.mov("sp", "fp")
           .pop("fp", "lr")
           .bx("lr");
    }

    private void generateStmt(AllocatedStmt stmt, String destReg) {
        if (stmt instanceof AllocatedLet) {
            AllocatedLet let = (AllocatedLet) stmt;

            generateExp(let.exp, "r4");
            arm.str("r4", "fp", let.offset)
               .newline();

            generateStmt(let.body, destReg);

        } else if (stmt instanceof AllocatedResult) {
            AllocatedResult res = (AllocatedResult) stmt;
            generateExp(res.exp, destReg);
        }
    }

    private void generateExp(AllocatedExp exp, String destReg) {
        if (exp instanceof AllocatedInt) {
            int value = ((AllocatedInt) exp).value;
            arm.mov(destReg, value);

        } else if (exp instanceof AllocatedVar) {
            AllocatedVar var = (AllocatedVar) exp;
            arm.ldr(destReg, "fp", var.offset);

        } else if (exp instanceof AllocatedAdd) {
            AllocatedAdd add = (AllocatedAdd) exp;

            arm.ldr("r4", "fp", add.leftOffset);

            if (add.right.isConst()) {
                arm.add(destReg, "r4", add.right.getConst());
            } else {
                int rightOffset = getVarOffset(add.right.getVar());
                arm.ldr("r5", "fp", rightOffset)
                   .add(destReg, "r4", "r5");
            }

        } else if (exp instanceof AllocatedSub) {
            AllocatedSub sub = (AllocatedSub) exp;

            arm.ldr("r4", "fp", sub.leftOffset);

            if (sub.right.isConst()) {
                arm.sub(destReg, "r4", sub.right.getConst());
            } else {
                int rightOffset = getVarOffset(sub.right.getVar());
                arm.ldr("r5", "fp", rightOffset)
                   .sub(destReg, "r4", "r5");
            }

        } else if (exp instanceof AllocatedNeg) {
            AllocatedNeg neg = (AllocatedNeg) exp;
            arm.ldr("r4", "fp", neg.offset)
               .rsb(destReg, "r4", 0);

        } else if (exp instanceof AllocatedCall) {
            AllocatedCall call = (AllocatedCall) exp;

            int extraParams = Math.max(0, call.args.size() - 4);

            for (int i = call.args.size() - 1; i >= 4; i--) {
                String arg = call.args.get(i);
                int offset = call.argOffsets.get(arg);
                arm.ldr("r4", "fp", offset)
                   .push("r4");
            }

            int regParams = Math.min(call.args.size(), 4);
            for (int i = 0; i < regParams; i++) {
                String arg = call.args.get(i);
                int offset = call.argOffsets.get(arg);
                arm.ldr("r" + i, "fp", offset);
            }

            String functionName = call.label;
            if (!functionName.startsWith("_")) {
                functionName = "_min_caml_" + functionName;
            }
            arm.bl(sanitizeLabel(functionName));
            if (extraParams > 0) {
                arm.add("sp", "sp", extraParams * 4);
            }

            if (!destReg.equals("r0")) {
                arm.mov(destReg, "r0");
            }

        } else if (exp instanceof AllocatedIfExp) {
            AllocatedIfExp ifExp = (AllocatedIfExp) exp;

            String elseLabel = genLabel("else");
            String endLabel = genLabel("endif");

            arm.ldr("r4", "fp", ifExp.leftOffset);

            if (ifExp.right.isConst()) {
                arm.cmp("r4", ifExp.right.getConst());
            } else {
                int rightOffset = getVarOffset(ifExp.right.getVar());
                arm.ldr("r5", "fp", rightOffset)
                   .cmp("r4", "r5");
            }

            String branchInst = switch (ifExp.op) {
                case EQ -> "bne";
                case LE -> "bgt";
                case GE -> "blt";
            };
            arm.branch(branchInst, elseLabel);

            generateStmt(ifExp.thenBranch, destReg);
            arm.b(endLabel);

            arm.label(elseLabel);
            generateStmt(ifExp.elseBranch, destReg);

            arm.label(endLabel);

        } else if (exp instanceof AllocatedNew) {
            AllocatedNew newExp = (AllocatedNew) exp;

            arm.mov(destReg, HEAP_PTR);

            if (newExp.size.isConst()) {
                arm.add(HEAP_PTR, HEAP_PTR, newExp.size.getConst());
            } else {
                int sizeOffset = getVarOffset(newExp.size.getVar());
                arm.ldr("r4", "fp", sizeOffset)
                   .add(HEAP_PTR, HEAP_PTR, "r4");
            }

        } else if (exp instanceof AllocatedMemRead) {
            AllocatedMemRead memRead = (AllocatedMemRead) exp;

            arm.ldr("r4", "fp", memRead.addrOffset);

            if (memRead.offset.isConst()) {
                arm.ldr(destReg, "r4", memRead.offset.getConst());
            } else {
                int offsetVal = getVarOffset(memRead.offset.getVar());
                arm.ldr("r5", "fp", offsetVal)
                   .add("r4", "r4", "r5")
                   .ldr(destReg, "r4", 0);
            }

        } else if (exp instanceof AllocatedMemWrite) {
            AllocatedMemWrite memWrite = (AllocatedMemWrite) exp;

            arm.ldr("r4", "fp", memWrite.addrOffset);

            arm.ldr("r5", "fp", memWrite.valueOffset);

            if (memWrite.offset.isConst()) {
                arm.str("r5", "r4", memWrite.offset.getConst());
            } else {
                int offsetVal = getVarOffset(memWrite.offset.getVar());
                arm.ldr("r6", "fp", offsetVal)
                   .add("r4", "r4", "r6")
                   .str("r5", "r4", 0);
            }

            arm.mov(destReg, 0);

        } else if (exp instanceof AllocatedMakeCls) {
            AllocatedMakeCls makeCls = (AllocatedMakeCls) exp;

            // closure layout in memory:
            // [0] = function label (address)
            // [4] = number of free variables
            // [8] = first free variable
            // [12] = second free variable, etc.

            // current heap pointer as closure pointer in destReg
            arm.mov(destReg, HEAP_PTR);
            String funcLabel = sanitizeLabel(makeCls.label);
            arm.ldr("r5", funcLabel)
               .str("r5", HEAP_PTR, 0);

            arm.add(HEAP_PTR, HEAP_PTR, 4);

            arm.mov("r5", makeCls.freeVarOffsets.size())
               .str("r5", HEAP_PTR, 0)
               .add(HEAP_PTR, HEAP_PTR, 4);

            for (int i = 0; i < makeCls.freeVarOffsets.size(); i++) {
                int freeVarOffset = makeCls.freeVarOffsets.get(i);
                arm.ldr("r5", "fp", freeVarOffset)
                   .str("r5", HEAP_PTR, 0)
                   .add(HEAP_PTR, HEAP_PTR, 4);
            }

        } else if (exp instanceof AllocatedApplyCls) {
            AllocatedApplyCls applyCls = (AllocatedApplyCls) exp;

            arm.ldr("r4", "fp", applyCls.closureOffset);
            arm.ldr("r5", "r4", 0);
            arm.ldr("r6", "r4", 4);

            for (int i = applyCls.args.size() - 1; i >= 3; i--) {
                VarOrConst arg = applyCls.args.get(i);
                if (arg.isConst()) {
                    arm.mov("r7", arg.getConst())
                       .push("r7");
                } else {
                    int argOffset = getVarOffset(arg.getVar());
                    arm.ldr("r7", "fp", argOffset)
                       .push("r7");
                }
            }

            for (int i = 0; i < Math.min(applyCls.args.size(), 3); i++) {
                VarOrConst arg = applyCls.args.get(i);
                String reg = "r" + (i + 1);
                if (arg.isConst()) {
                    arm.mov(reg, arg.getConst());
                } else {
                    int argOffset = getVarOffset(arg.getVar());
                    arm.ldr(reg, "fp", argOffset);
                }
            }

            arm.mov("r0", "r4");

            arm.mov("lr", "pc")
               .mov("pc", "r5");

            int extraParams = Math.max(0, applyCls.args.size() - 3);
            if (extraParams > 0) {
                arm.add("sp", "sp", extraParams * 4);
            }

            if (!destReg.equals("r0")) {
                arm.mov(destReg, "r0");
            }
        }

        arm.newline();
    }

    private int getVarOffset(String varId) {
        Integer offset = varToOffset.get(varId);
        if (offset == null) {
            throw new RuntimeException("Variable not found: " + varId);
        }
        return offset;
    }

    private String genLabel(String prefix) {
        return prefix + "_" + (labelCounter++);
    }

    private String sanitizeLabel(String label) {
        return label.replace("?", "Q");
    }

    private static class ArmBuilder {
        private StringBuilder code;

        ArmBuilder() {
            this.code = new StringBuilder();
        }

        void clear() {
            code = new StringBuilder();
        }

        ArmBuilder directive(String dir) {
            code.append("\t").append(dir).append("\n");
            return this;
        }

        ArmBuilder label(String name) {
            code.append(name).append(":\n");
            return this;
        }

        ArmBuilder comment(String text) {
            code.append("\t@ ").append(text).append("\n");
            return this;
        }

        ArmBuilder newline() {
            code.append("\n");
            return this;
        }

        ArmBuilder mov(String dest, String src) {
            code.append("\tmov\t").append(dest).append(", ").append(src).append("\n");
            return this;
        }

        ArmBuilder mov(String dest, int imm) {
            code.append("\tmov\t").append(dest).append(", #").append(imm).append("\n");
            return this;
        }

        ArmBuilder ldr(String reg, String base, int offset) {
            code.append("\tldr\t").append(reg).append(", [").append(base)
                .append(", #").append(offset).append("]\n");
            return this;
        }

        ArmBuilder ldr(String reg, String label) {
            code.append("\tldr\t").append(reg).append(", =").append(label).append("\n");
            return this;
        }

        ArmBuilder str(String reg, String base, int offset) {
            code.append("\tstr\t").append(reg).append(", [").append(base)
                .append(", #").append(offset).append("]\n");
            return this;
        }

        ArmBuilder add(String dest, String src1, String src2) {
            code.append("\tadd\t").append(dest).append(", ").append(src1)
                .append(", ").append(src2).append("\n");
            return this;
        }

        ArmBuilder add(String dest, String src, int imm) {
            code.append("\tadd\t").append(dest).append(", ").append(src)
                .append(", #").append(imm).append("\n");
            return this;
        }

        ArmBuilder sub(String dest, String src1, String src2) {
            code.append("\tsub\t").append(dest).append(", ").append(src1)
                .append(", ").append(src2).append("\n");
            return this;
        }

        ArmBuilder sub(String dest, String src, int imm) {
            code.append("\tsub\t").append(dest).append(", ").append(src)
                .append(", #").append(imm).append("\n");
            return this;
        }

        ArmBuilder rsb(String dest, String src, int imm) {
            code.append("\trsb\t").append(dest).append(", ").append(src)
                .append(", #").append(imm).append("\n");
            return this;
        }

        ArmBuilder push(String... regs) {
            code.append("\tpush\t{").append(String.join(", ", regs)).append("}\n");
            return this;
        }

        ArmBuilder pop(String... regs) {
            code.append("\tpop\t{").append(String.join(", ", regs)).append("}\n");
            return this;
        }

        ArmBuilder bx(String reg) {
            code.append("\tbx\t").append(reg).append("\n");
            return this;
        }

        ArmBuilder bl(String label) {
            code.append("\tbl\t").append(label).append("\n");
            return this;
        }

        ArmBuilder blx(String reg) {
            code.append("\tblx\t").append(reg).append("\n");
            return this;
        }

        ArmBuilder b(String label) {
            code.append("\tb\t").append(label).append("\n");
            return this;
        }

        ArmBuilder branch(String condition, String label) {
            code.append("\t").append(condition).append("\t").append(label).append("\n");
            return this;
        }

        ArmBuilder cmp(String reg1, String reg2) {
            code.append("\tcmp\t").append(reg1).append(", ").append(reg2).append("\n");
            return this;
        }

        ArmBuilder cmp(String reg, int imm) {
            code.append("\tcmp\t").append(reg).append(", #").append(imm).append("\n");
            return this;
        }

        @Override
        public String toString() {
            return code.toString();
        }
    }
}
