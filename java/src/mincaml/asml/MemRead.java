package mincaml.asml;

public class MemRead extends Exp {
    public final String addr;
    public final VarOrConst offset;

    public MemRead(String addr, VarOrConst offset) {
        this.addr = addr;
        this.offset = offset;
    }

    @Override
    public String toAsml(int indent) {
        String offsetStr = offset.isConst() ? String.valueOf(offset.getConst()) : offset.getVar();
        return "mem(" + addr + " + " + offsetStr + ")";
    }
}
