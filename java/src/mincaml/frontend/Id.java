package mincaml.frontend;

public class Id {
    String id;
    public Id(String id) {
        this.id = id;
    }
    @Override
    public String toString() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Id other = (Id) o;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    static int x = -1;
    public static Id gen() {
        x++;
        return new Id("?v" + x);
    }

}
