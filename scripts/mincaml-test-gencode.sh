#! /bin/sh
cd "$(dirname "$0")"/.. || exit 1

MINCAMLC=java/mincamlc
RUNTIME=ARM/libmincaml.S
TMPDIR=$(mktemp -d)

# cleanup on exit
trap 'rm -rf "$TMPDIR"' EXIT INT TERM

export PATH="$(pwd)/bin:$PATH"

echo "Code generation tests:"

if [ $# -gt 0 ]; then
    for arg in "$@"; do
        if [ -f "$arg" ]; then
            echo "$arg"
        elif [ -d "$arg" ]; then
            find "$arg" -name "*.ml"
        fi
    done
else
    find tests/gencode -name "*.ml"
fi | while read test_case

do
    base=$(basename "$test_case" .ml)
    dir=$(dirname "$test_case")

    echo "Compiling $test_case"

    if ! $MINCAMLC "$test_case" -o "$TMPDIR/$base.s" 2> /dev/null
    then
        echo "COMPILATION FAILED"
        continue
    fi

    if command -v arm-none-eabi-gcc > /dev/null && command -v qemu-arm > /dev/null
    then
        arm-none-eabi-gcc "$TMPDIR/$base.s" "$RUNTIME" -o "$TMPDIR/$base" -nostartfiles -nostdlib 2> /dev/null
        qemu-arm "$TMPDIR/$base" > "$TMPDIR/$base.actual" 2> /dev/null

        if diff "$TMPDIR/$base.actual" "$dir/$base.expected" > /dev/null 2>&1
        then
            echo "OK"
        else
            echo "FAILED (output mismatch)"
        fi
    else
        echo "SKIPPED (ARM toolchain not available)"
    fi
done
