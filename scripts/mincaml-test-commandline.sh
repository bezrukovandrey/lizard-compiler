#!/bin/sh
cd "$(dirname "$0")"/.. || exit 1

MINCAMLC=./mincamlc

echo "Command line tests:"
echo "Option -o test:"
$MINCAMLC tests/syntax/valid/simple_arithmetic/regular_let.ml -o /tmp/out.s
[ -f /tmp/out.s ] && echo "OK -o" || echo "FAIL -o"
rm -f /tmp/out.s

echo "Option -h test:"
$MINCAMLC -h > /dev/null || echo "FAIL -h"

echo "Option -V test:"
$MINCAMLC -V > /dev/null || echo "FAIL -V"

echo "Option -t test:"
$MINCAMLC -t tests/typechecking/valid/simple_arithmetic/regular_let.ml > /dev/null || echo "FAIL -t"

echo "Option -p test:"
$MINCAMLC -p tests/syntax/valid/simple_arithmetic/regular_let.ml > /dev/null || echo "FAIL -p"

echo "Option -asml test:"
$MINCAMLC -asml tests/syntax/valid/simple_arithmetic/regular_let.ml > /tmp/out.asml
[ -s /tmp/out.asml ] && echo "OK -asml" || echo "FAIL -asml"
rm -f /tmp/out.asml
