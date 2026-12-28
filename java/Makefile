SRC= src/mincaml/frontend/*.java src/mincaml/frontend/nestedletreduction/*.java \
	 src/mincaml/frontend/alphaconversion/*.java src/mincaml/frontend/betareduction/*.java \
	 src/mincaml/typing/*.java src/mincaml/asml/*.java src/mincaml/frontend/inlining/*.java \
	 src/mincaml/frontend/constfolding/*.java src/mincaml/frontend/elimination/*.java \
     src/mincaml/backend/*.java src/mincaml/backend/*/*.java src/mincaml/Main.java

all: ${SRC}
	mkdir -p bin
	javac -cp java-cup-11b-runtime.jar:picocli-4.7.5.jar:src -d bin ${SRC}

Lexer.java: Lexer.flex
	jflex/bin/jflex Lexer.flex

Parser.java: Parser.cup
	java -jar java-cup-11b.jar -nonterms -expect 150 -interface -parser Parser Parser.cup

clean:
	rm -rf bin *.class *.s
