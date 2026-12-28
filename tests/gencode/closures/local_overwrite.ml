let a = 17 in
let rec func b = 
  let a = 20 in a - b in
print_int (func 5)