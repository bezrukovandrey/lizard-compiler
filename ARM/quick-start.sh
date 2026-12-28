#!/bin/bash
set -e

if [ $# -eq 0 ]; then
    echo "Usage: $0 <path/to/file.ml>"
    exit 1
fi

ML_FILE="$1"
BASE_NAME=$(basename "$ML_FILE" .ml)
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
RESULTS_DIR="$SCRIPT_DIR/results"

mkdir -p "$RESULTS_DIR"
cd "$SCRIPT_DIR"

cp "$ML_FILE" "$RESULTS_DIR/$BASE_NAME.ml"

echo "=== parse ==="
../java/mincamlc -p "$ML_FILE"

echo ""
echo "=== typecheck ==="
../java/mincamlc -t "$ML_FILE"

echo ""
echo "=== convert to asml ==="
../java/mincamlc -asml "$ML_FILE" > "$RESULTS_DIR/$BASE_NAME.asml"

echo ""
echo "=== compile to asm ==="
../java/mincamlc "$ML_FILE" -o "$RESULTS_DIR/$BASE_NAME.s"

echo ""
echo "=== assemble ==="
arm-none-eabi-as -o "$RESULTS_DIR/$BASE_NAME.o" "$RESULTS_DIR/$BASE_NAME.s" libmincaml.S

echo ""
echo "=== link ==="
arm-none-eabi-ld -o "$RESULTS_DIR/$BASE_NAME.arm" "$RESULTS_DIR/$BASE_NAME.o"

echo ""
echo "=== pipeline is done ==="
echo "to execute, run the following:"
echo "qemu-arm $RESULTS_DIR/$BASE_NAME.arm"