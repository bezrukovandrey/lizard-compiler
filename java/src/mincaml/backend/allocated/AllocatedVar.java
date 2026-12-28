package mincaml.backend.allocated;

public class AllocatedVar extends AllocatedExp {
    public final String id;
    public final int offset;

    public AllocatedVar(String id, int offset) {
        this.id = id;
        this.offset = offset;
    }

    @Override
    public String toDebugString() {
        return id + " [fp, #" + offset + "]";
    }
}
