let rec func1 a b =
  let rec func2 c d =
    let rec func3 e f = a - b + c - d + e - f in
    func3
  in func2
in
print_int (((func1 10 7) 5 3) 2 1)