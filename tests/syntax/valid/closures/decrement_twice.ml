let rec do_twice f x  = f (f x) in
let rec decrement x = x - 1 in
print_int (do_twice decrement 20)