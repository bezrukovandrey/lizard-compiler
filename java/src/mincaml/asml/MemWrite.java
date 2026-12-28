package mincaml.asml;

public class MemWrite extends Exp {
    public final String addr;
    public final VarOrConst offset;
    public final String value;

    public MemWrite(String addr, VarOrConst offset, String value) {
        this.addr = addr;
        this.offset = offset;
        this.value = value;
    }

    @Override
    public String toAsml(int indent) {
        String offsetStr = offset.isConst() ? String.valueOf(offset.getConst()) : offset.getVar();
        return "mem(" + addr + " + " + offsetStr + ") <- " + value;
    }
}
