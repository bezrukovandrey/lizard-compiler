let rec func1 x = 
  let rec func2 y = x - y in
  func2
in 
let result = func1 2.0 in
result 3
