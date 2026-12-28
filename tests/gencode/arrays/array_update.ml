let arr = Array.create 2 0 in
let _ = arr.(0) <- 100 in
let _ = arr.(1) <- 200 in
print_int (arr.(0) + arr.(1))
