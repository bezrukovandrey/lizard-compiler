package mincaml.backend.allocated;

public class AllocatedNeg extends AllocatedExp {
    public final String id;
    public final int offset;

    public AllocatedNeg(String id, int offset) {
        this.id = id;
        this.offset = offset;
    }

    @Override
    public String toDebugString() {
        return "neg " + id + " [fp, #" + offset + "]";
    }
}
