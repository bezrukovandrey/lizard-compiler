#! /bin/sh
cd "$(dirname "$0")"/.. || exit 1

MINCAMLC=java/mincamlc

echo "Parser tests:"
echo "Valid parser tests:"
find tests/syntax/valid -name "*.ml" | while read test_case
do
    echo "testing parser on: $test_case"
    if $MINCAMLC "$test_case" 2> /dev/null 1> /dev/null
    then
        echo "OK"
    else
        echo "FAILED"
    fi
done

echo "Invalid parser tests:"
find tests/syntax/invalid -name "*.ml" | while read test_case
do
    echo "testing parser on: $test_case"
    if $MINCAMLC "$test_case" 2> /dev/null 1> /dev/null
    then
        echo "FAILED"
    else
        echo "OK"
    fi
done

