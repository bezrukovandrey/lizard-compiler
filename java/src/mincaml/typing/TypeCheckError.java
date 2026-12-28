package mincaml.typing;

public class TypeCheckError extends Exception {
	public final int line;
	public final int column;

	public TypeCheckError(String message, int line, int column) {
		super(message);
		this.line = line;
		this.column = column;
	}
}
