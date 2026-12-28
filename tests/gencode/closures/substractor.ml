let rec make_sub x =
  let rec sub y = x - y in
  sub
in
let sub5 = make_sub 5 in
print_int (sub5 12) 
