let t = ((1, 2), (3, 4)) in
let (m, n) = t in
let (o, p) = m in
let (q, r) = n in
print_int (p - o + r - q)