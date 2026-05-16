.model small
.stack 100h
.data
SaltoLinea db 10,13,'$'
a dw 10
b dw 3
r dw 23
c dw 1
saludo db 'resultado:$',240 dup(' '),'$'
x dw 0
i dw 1
Scad1 db 'resultado:$'
Scad2 db 'positivo$'
Scad3 db 'no positivo$'
Scad4 db 'dame un numero:$'
T1 dw 0
T2 dw 0
T3 dw 0
T4 dw 0
T5 dw 0
T6 dw 0
T7 dw 0

.code
main:
mov ax,@data
mov ds,ax

mov ax,10
mov a,ax
mov ax,3
mov b,ax
lea si,Scad1
lea di,saludo
L1:
mov al,[si]
mov [di],al
cmp al,'$'
je L2
inc si
inc di
jmp L1
L2:
mov ax,a
mov bx,b
add ax,bx
mov T1,ax
mov ax,T1
mov bx,2
imul bx
mov T2,ax
mov ax,a
cwd
mov bx,b
idiv bx
mov T3,ax
mov ax,T2
mov bx,T3
sub ax,bx
mov T4,ax
mov ax,a
cwd
mov bx,b
idiv bx
mov T5,dx
mov ax,T4
mov bx,T5
add ax,bx
mov T6,ax
mov ax,T6
mov r,ax
mov ah,09h
lea dx,saludo
int 21h
mov ax,r
call print_num
mov ax,r
mov bx,0
cmp ax,bx
jg L3
jmp L4
L3:
mov ah,09h
lea dx,Scad2
int 21h
jmp L5
L4:
mov ah,09h
lea dx,Scad3
int 21h
L5:
mov ax,0
mov c,ax
L6:
mov ax,c
mov bx,3
cmp ax,bx
jl L7
jmp L8
L7:
mov ax,c
call print_num
mov ax,c
mov bx,1
add ax,bx
mov T7,ax
mov ax,T7
mov c,ax
jmp L6
L8:
mov ax,1
mov i,ax
L9:
mov ax,i
mov bx,3
cmp ax,bx
jle L10
jmp L11
L10:
mov ax,i
call print_num
mov ax,i
mov bx,1
add ax,bx
mov i,ax
jmp L9
L11:
mov ah,09h
lea dx,Scad4
int 21h
call read_num
mov x,ax
mov ax,x
call print_num

mov ah,4Ch
int 21h

print_num proc near
    push ax
    push bx
    push cx
    push dx
    mov bx,10
    xor cx,cx
    cmp ax,0
    jge pn_pos
    push ax
    mov ah,02h
    mov dl,'-'
    int 21h
    pop ax
    neg ax
pn_pos:
    cmp ax,0
    jne pn_loop
    mov ah,02h
    mov dl,'0'
    int 21h
    jmp pn_end
pn_loop:
    cmp ax,0
    je pn_print
    xor dx,dx
    div bx
    push dx
    inc cx
    jmp pn_loop
pn_print:
    cmp cx,0
    je pn_end
    pop dx
    add dl,'0'
    mov ah,02h
    int 21h
    dec cx
    jmp pn_print
pn_end:
    pop dx
    pop cx
    pop bx
    pop ax
    ret
print_num endp

read_num proc near
    push bx
    push cx
    push dx
    push si
    xor cx,cx
    xor si,si
    mov bx,10
rn_loop:
    mov ah,01h
    int 21h
    cmp al,13
    je rn_done
    cmp al,'-'
    jne rn_check
    mov si,1
    jmp rn_loop
rn_check:
    cmp al,'0'
    jb rn_loop
    cmp al,'9'
    ja rn_loop
    sub al,'0'
    xor ah,ah
    push ax
    mov ax,cx
    mul bx
    mov cx,ax
    pop ax
    add cx,ax
    jmp rn_loop
rn_done:
    mov ax,cx
    cmp si,0
    je rn_end
    neg ax
rn_end:
    pop si
    pop dx
    pop cx
    pop bx
    ret
read_num endp
end main
