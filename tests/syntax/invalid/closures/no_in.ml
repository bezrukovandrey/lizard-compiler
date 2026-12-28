let rec make_sub a =
  let rec sub b = a - b
  sub
in
(make_sub 20) 10