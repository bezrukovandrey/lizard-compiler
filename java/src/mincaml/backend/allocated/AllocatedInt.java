package mincaml.backend.allocated;

public class AllocatedInt extends AllocatedExp {
    public final int value;

    public AllocatedInt(int value) {
        this.value = value;
    }

    @Override
    public String toDebugString() {
        return String.valueOf(value);
    }
}
