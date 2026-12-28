let rec func tuple = 
  let (a, b, c) = tuple in a - b + c
in
func (10, 20, 30)