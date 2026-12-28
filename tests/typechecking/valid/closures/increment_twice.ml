let rec do_twice f x  = f (f x) in
let rec increment x = x + 1 in
print_int (do_twice increment 20)