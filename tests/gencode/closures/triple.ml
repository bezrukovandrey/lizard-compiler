let rec do f x = f x in
let rec triple a = a + a + a in
print_int (do triple 10)