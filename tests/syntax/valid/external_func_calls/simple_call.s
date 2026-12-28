	.text

	.global main

main:
	push	{fp, lr}
	mov	fp, sp
	sub	sp, sp, #8

	mov	r4, #1

	str	r4, [fp, #0]

	ldr	r0, [fp, #-4]
	bl	min_caml_print_int


	add	sp, sp, #8
	mov	sp, fp
	pop	{fp, lr}
	bx	lr

