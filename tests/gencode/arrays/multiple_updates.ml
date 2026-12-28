let a = Array.create 4 6 in
a.(0) <- 1;
a.(2) <- 2;
a.(3) <- 3;
a.(0) <- 4;
print_int (a.(0) + a.(1) + a.(2) + a.(3))

