all:
	cd java && make

test: all
	./scripts/all-tests.sh

clean:
	cd java && make clean
	rm -f *.s *.actual

.PHONY: all test clean
