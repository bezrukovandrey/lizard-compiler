let rec func1 x = 
  let rec func2 y = y in
  func2
in
let result = func1 4 in
result 5 6 