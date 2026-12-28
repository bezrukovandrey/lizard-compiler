let rec swap t =
  let (a, b) = t in
  (b, a)
in
let t1 = (5, 10) in
let t2 = swap t1 in
let (x, y) = t2 in
print_int (x + y)
