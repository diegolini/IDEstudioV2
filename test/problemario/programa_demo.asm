.model small
.stack 100h
.data
SaltoLinea db 10,13,'$'
suma dw 1
n1 dw 2
opcion dw 0
n2 dw 3
promedio dw 6
maximo dw 0
i dw 3
aprobados dw 1
encabezado db '=== reporte de calificaciones ===$',217 dup(' '),'$'
hola db 'hola$',246 dup(' '),'$'
n dw 3
reprobados dw 1
mensaje db 255 dup(' '),'$'
continuar dw 0
nota dw 0
Scad1 db 'hola$'
Scad2 db '=== reporte de calificaciones ===$'
Scad3 db '$'
Scad4 db 'inicio del programa$'
Scad5 db 'ingrese cuantos alumnos evaluara (1..10):$'
Scad6 db 'rango invalido, se usara n := 3$'
Scad7 db 'solo se evaluara un alumno$'
Scad8 db 'rango aceptado$'
Scad9 db 'ingrese la nota del alumno:$'
Scad10 db 'nota fuera de [0..100], se ignora$'
Scad11 db 'promedio calculado:$'
Scad12 db 'maximo:$'
Scad13 db 'elija reporte: 1=aprobados 2=reprobados 3=ambos$'
Scad14 db 'aprobados:$'
Scad15 db 'reprobados:$'
Scad16 db 'opcion no reconocida$'
Scad17 db 'cuenta regresiva:$'
Scad18 db 'grupo con buen desempeno$'
Scad19 db 'ningun alumno aprobo$'
Scad20 db 'desempeno regular$'
Scad21 db 'fin del programa$'
T1 dw 0
T2 dw 0
T3 dw 0
T4 dw 0
T5 dw 0
T6 dw 0
T7 dw 0
T8 dw 0
T9 dw 0
T10 dw 0
T11 dw 0
T12 dw 0
T13 dw 0
T14 dw 0
T15 dw 0
T16 dw 0
T17 dw 0

.code
main:
mov ax,@data
mov ds,ax

lea si,Scad1
lea di,hola
L1:
mov al,[si]
mov [di],al
cmp al,'$'
je L2
inc si
inc di
jmp L1
L2:
mov ax,2
mov n1,ax
mov ax,3
mov n2,ax
mov ax,0
mov suma,ax
mov ax,0
mov aprobados,ax
mov ax,0
mov reprobados,ax
mov ax,0
mov promedio,ax
mov ax,0
mov maximo,ax
lea si,Scad2
lea di,encabezado
L3:
mov al,[si]
mov [di],al
cmp al,'$'
je L4
inc si
inc di
jmp L3
L4:
lea si,Scad3
lea di,mensaje
L5:
mov al,[si]
mov [di],al
cmp al,'$'
je L6
inc si
inc di
jmp L5
L6:
mov ax,1
mov continuar,ax
mov ax,5
mov n,ax
mov ax,1
mov i,ax
mov ax,0
mov opcion,ax
lea si,Scad4
lea di,mensaje
L7:
mov al,[si]
mov [di],al
cmp al,'$'
je L8
inc si
inc di
jmp L7
L8:
mov ah,09h
lea dx,encabezado
int 21h
mov ah,09h
lea dx,mensaje
int 21h
mov ah,09h
lea dx,Scad5
int 21h
call read_num
mov n,ax
mov ax,n
mov bx,1
cmp ax,bx
jl L9
jmp L11
L11:
mov ax,n
mov bx,10
cmp ax,bx
jg L9
jmp L10
L9:
mov ah,09h
lea dx,Scad6
int 21h
mov ax,3
mov n,ax
jmp L12
L10:
mov ax,n
mov bx,1
cmp ax,bx
je L15
jmp L14
L15:
mov ax,continuar
mov bx,1
cmp ax,bx
je L13
jmp L14
L13:
mov ah,09h
lea dx,Scad7
int 21h
jmp L16
L14:
mov ah,09h
lea dx,Scad8
int 21h
L16:
L12:
mov ax,1
mov i,ax
L17:
mov ax,i
mov bx,n
cmp ax,bx
jle L18
jmp L19
L18:
mov ah,09h
lea dx,Scad9
int 21h
mov ax,i
call print_num
call read_num
mov nota,ax
mov ax,i
mov bx,2
imul bx
mov T1,ax
mov ax,T1
mov bx,3
add ax,bx
mov T2,ax
mov ax,suma
mov bx,T2
add ax,bx
mov T3,ax
mov ax,i
cwd
mov bx,2
idiv bx
mov T4,dx
mov ax,T4
mov bx,4
imul bx
mov T5,ax
mov ax,T3
mov bx,T5
sub ax,bx
mov T6,ax
mov ax,T6
mov suma,ax
mov ax,nota
mov bx,70
cmp ax,bx
jge L22
jmp L21
L22:
mov ax,nota
mov bx,100
cmp ax,bx
jle L20
jmp L21
L20:
mov ax,aprobados
mov bx,1
add ax,bx
mov T7,ax
mov ax,T7
mov aprobados,ax
jmp L23
L21:
mov ax,nota
mov bx,0
cmp ax,bx
jge L26
jmp L25
L26:
mov ax,nota
mov bx,70
cmp ax,bx
jl L24
jmp L25
L24:
mov ax,reprobados
mov bx,1
add ax,bx
mov T8,ax
mov ax,T8
mov reprobados,ax
jmp L27
L25:
mov ah,09h
lea dx,Scad10
int 21h
L27:
L23:
mov ax,nota
mov bx,maximo
cmp ax,bx
jg L28
jmp L29
L28:
mov ax,nota
mov maximo,ax
L29:
mov ax,i
mov bx,1
add ax,bx
mov i,ax
jmp L17
L19:
mov ax,suma
mov bx,10
imul bx
mov T9,ax
mov ax,n
mov bx,5
imul bx
mov T10,ax
mov ax,T9
mov bx,T10
add ax,bx
mov T11,ax
mov ax,n
mov bx,1
add ax,bx
mov T12,ax
mov ax,T11
cwd
mov bx,T12
idiv bx
mov T13,ax
mov ax,n
cwd
mov bx,3
idiv bx
mov T14,dx
mov ax,T14
mov bx,2
imul bx
mov T15,ax
mov ax,T13
mov bx,T15
sub ax,bx
mov T16,ax
mov ax,T16
mov promedio,ax
mov ah,09h
lea dx,Scad11
int 21h
mov ax,promedio
call print_num
mov ah,09h
lea dx,Scad12
int 21h
mov ax,maximo
call print_num
mov ah,09h
lea dx,Scad13
int 21h
call read_num
mov opcion,ax
; [asignación a cadena no soportada: mensaje]
mov ah,09h
lea dx,mensaje
int 21h
mov ax,aprobados
call print_num
; [asignación a cadena no soportada: mensaje]
mov ah,09h
lea dx,mensaje
int 21h
mov ax,reprobados
call print_num
mov ah,09h
lea dx,Scad14
int 21h
mov ax,aprobados
call print_num
mov ah,09h
lea dx,Scad15
int 21h
mov ax,reprobados
call print_num
mov ah,09h
lea dx,Scad16
int 21h
mov ax,n
mov i,ax
L30:
mov ax,i
mov bx,0
cmp ax,bx
jg L33
jmp L32
L33:
mov ax,continuar
mov bx,0
cmp ax,bx
je L32
jmp L31
L31:
mov ah,09h
lea dx,Scad17
int 21h
mov ax,i
call print_num
mov ax,i
mov bx,1
cmp ax,bx
je L34
jmp L35
L34:
mov ax,0
mov continuar,ax
L35:
mov ax,i
mov bx,1
sub ax,bx
mov T17,ax
mov ax,T17
mov i,ax
jmp L30
L32:
mov ax,n
mov i,ax
L36:
mov ax,i
mov bx,1
cmp ax,bx
jge L37
jmp L38
L37:
mov ax,i
call print_num
mov ax,i
mov bx,1
sub ax,bx
mov i,ax
jmp L36
L38:
mov ax,aprobados
mov bx,0
cmp ax,bx
jne L41
jmp L40
L41:
mov ax,promedio
mov bx,70
cmp ax,bx
jge L39
jmp L40
L39:
mov ah,09h
lea dx,Scad18
int 21h
jmp L42
L40:
mov ax,aprobados
mov bx,0
cmp ax,bx
je L43
jmp L44
L43:
mov ah,09h
lea dx,Scad19
int 21h
jmp L45
L44:
mov ah,09h
lea dx,Scad20
int 21h
L45:
L42:
mov ah,09h
lea dx,Scad21
int 21h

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
