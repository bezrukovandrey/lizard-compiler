let a1 = Array.create 1 2 3 in
let a2 = Array.create 4 5 6 in
let t = (a1, a2, 7) in
let (arr1, arr2, coeff) = t in
print_int arr1.(2)