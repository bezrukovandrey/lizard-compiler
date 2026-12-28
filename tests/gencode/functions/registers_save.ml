let rec decrement a = a - 1 in
let rec days_left m = 
  let n = decrement 24 in 
  m + n
in
print_int (days_left 3)