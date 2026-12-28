let r = Array.create 3 0 in
let m = Array.create 3 r in
(m.(0)).(1) <- 2;
print_int (m.(0).(1))