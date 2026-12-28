#! /bin/sh
cd "$(dirname "$0")"/.. || exit 1

MINCAMLC=java/mincamlc

echo "Typechecking tests:"
echo "Valid typechecking tests:"
find tests/typechecking/valid -name "*.ml" | while read test_case
do
    echo "testing parser on: $test_case"
    if $MINCAMLC -t "$test_case" 2> /dev/null 1> /dev/null
    then
        echo "OK"
    else
        echo "FAILED"
    fi
done

echo "Invalid typechecking tests:"
find tests/typechecking/invalid -name "*.ml" | while read test_case
do
    echo "testing parser on: $test_case"
    if $MINCAMLC -t "$test_case" 2> /dev/null 1> /dev/null
    then
        echo "FAILED"
    else
        echo "OK"
    fi
done

