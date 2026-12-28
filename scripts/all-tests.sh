#!/bin/bash

./scripts/mincaml-test-commandline.sh
echo ""
./scripts/mincaml-test-gencode.sh
echo ""
./scripts/mincaml-test-parser.sh
echo ""
./scripts/mincaml-test-typechecking.sh