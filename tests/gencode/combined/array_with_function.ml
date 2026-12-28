let rec sum_array arr n =
  if n <= 0 then arr.(0)
  else arr.(n) + sum_array arr (n - 1)
in
let arr = Array.create 3 0 in
let _ = arr.(0) <- 10 in
let _ = arr.(1) <- 20 in
let _ = arr.(2) <- 30 in
print_int (sum_array arr 2)
