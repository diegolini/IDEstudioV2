.model small
.stack 100h
.data
SaltoLinea db 10,13,'$'
MULTIPLICADOR_EXTRA dw 1
salarioMax dw -50
promedio dw -16
TASA_IMPUESTO dw 0
salarioBase dw 0
encabezado db '=== Nomina Semanal ===$',228 dup(' '),'$'
datosValidos dw 0
conExtra dw 1
horas dw 0
despedida db 255 dup(' '),'$'
numEmpleados dw 3
procesoOk dw 1
conImpuesto dw 1
salarioExtra dw 0
tarifa dw 0
totalNomina dw -50
opcion dw 0
HORAS_BASE dw 40
i dw 2
k dw 1
SEGURO dw 50
m dw 0
MAX_EMPLEADOS dw 20
salarioNeto dw -50
impuesto dw 0
UMBRAL_IMPUESTO dw 500
salarioMin dw -50
firmas dw 1
empresa db 'Tecnologias IDE S.A.$',230 dup(' '),'$'
salarioBruto dw 0
Scad1 db 'Tecnologias IDE S.A.$'
Scad2 db '=== Nomina Semanal ===$'
Scad3 db '$'
Scad4 db 'Programa iniciado$'
Scad5 db 'Cuantos empleados procesara? (1..20):$'
Scad6 db 'Rango invalido. Se usara 3 empleados.$'
Scad7 db 'Procesando un solo empleado.$'
Scad8 db 'Cantidad de empleados aceptada.$'
Scad9 db '--- Empleado numero ---$'
Scad10 db 'Horas trabajadas esta semana:$'
Scad11 db 'Tarifa por hora:$'
Scad12 db 'Datos invalidos. Empleado descartado.$'
Scad13 db 'Salario bruto:$'
Scad14 db 'Salario neto:$'
Scad15 db '=== MENU DE REPORTES ===$'
Scad16 db '1 = Total de nomina pagada$'
Scad17 db '2 = Empleados con extras o impuesto$'
Scad18 db '3 = Estadisticas (max, min, promedio)$'
Scad19 db '4 = Reporte completo$'
Scad20 db 'Elija una opcion:$'
Scad21 db 'Total de nomina pagada:$'
Scad22 db 'Empleados con horas extra:$'
Scad23 db 'Empleados que pagaron impuesto:$'
Scad24 db 'Salario maximo:$'
Scad25 db 'Salario minimo:$'
Scad26 db 'Promedio salarial:$'
Scad27 db '=== REPORTE COMPLETO ===$'
Scad28 db 'Total nomina:$'
Scad29 db 'Maximo:$'
Scad30 db 'Minimo:$'
Scad31 db 'Promedio:$'
Scad32 db 'Con horas extra:$'
Scad33 db 'Con impuesto:$'
Scad34 db 'Opcion no reconocida.$'
Scad35 db 'Generando resumen final en:$'
Scad36 db 'Empleados procesados (orden inverso):$'
Scad37 db 'Firma del reporte:$'
Scad38 db '=== Nomina procesada $'
Scad39 db 'con exito ===$'
Scad40 db 'Resultado: nomina valida.$'
Scad41 db 'Resultado: no se pago a ningun empleado.$'
Scad42 db 'Resultado: revise los datos ingresados.$'
Scad43 db '=== FIN DEL PROGRAMA ===$'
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

.code
main:
mov ax,@data
mov ds,ax

mov ax,0
mov i,ax
mov ax,0
mov conExtra,ax
mov ax,0
mov conImpuesto,ax
mov ax,0
mov salarioBase,ax
mov ax,0
mov salarioExtra,ax
mov ax,0
mov salarioBruto,ax
mov ax,0
mov salarioNeto,ax
mov ax,0
mov impuesto,ax
mov ax,0
mov totalNomina,ax
mov ax,0
mov salarioMax,ax
mov ax,32767
mov salarioMin,ax
mov ax,0
mov promedio,ax
lea si,Scad1
lea di,empresa
L1:
mov al,[si]
mov [di],al
cmp al,'$'
je L2
inc si
inc di
jmp L1
L2:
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
lea di,despedida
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
mov procesoOk,ax
mov ax,40
mov HORAS_BASE,ax
mov ax,1
mov MULTIPLICADOR_EXTRA,ax
mov ax,50
mov SEGURO,ax
mov ax,0
mov TASA_IMPUESTO,ax
mov ax,500
mov UMBRAL_IMPUESTO,ax
mov ax,20
mov MAX_EMPLEADOS,ax
mov ax,1
mov i,ax
mov ax,0
mov opcion,ax
lea si,Scad4
lea di,despedida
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
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,empresa
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,despedida
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad5
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
call read_num
mov numEmpleados,ax
mov ax,numEmpleados
mov bx,1
cmp ax,bx
jl L9
jmp L11
L11:
mov ax,numEmpleados
mov bx,MAX_EMPLEADOS
cmp ax,bx
jg L9
jmp L10
L9:
mov ah,09h
lea dx,Scad6
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,3
mov numEmpleados,ax
jmp L12
L10:
mov ax,numEmpleados
mov bx,1
cmp ax,bx
je L15
jmp L14
L15:
mov ax,procesoOk
mov bx,1
cmp ax,bx
je L13
jmp L14
L13:
mov ah,09h
lea dx,Scad7
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L16
L14:
mov ah,09h
lea dx,Scad8
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
L16:
L12:
mov ax,1
mov k,ax
L17:
mov ax,k
mov bx,numEmpleados
cmp ax,bx
jle L18
jmp L19
L18:
mov ah,09h
lea dx,Scad9
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,k
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad10
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
call read_num
mov horas,ax
mov ah,09h
lea dx,Scad11
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
call read_num
mov tarifa,ax
mov ax,1
mov datosValidos,ax
mov ax,horas
mov bx,0
cmp ax,bx
jl L20
jmp L22
L22:
mov ax,tarifa
mov bx,0
cmp ax,bx
jl L20
jmp L21
L20:
mov ah,09h
lea dx,Scad12
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,0
mov datosValidos,ax
L21:
mov ax,datosValidos
mov bx,1
cmp ax,bx
je L23
jmp L24
L23:
mov ax,horas
mov bx,HORAS_BASE
cmp ax,bx
jg L25
jmp L26
L25:
mov ax,HORAS_BASE
mov bx,tarifa
imul bx
mov T1,ax
mov ax,T1
mov salarioBase,ax
mov ax,horas
mov bx,HORAS_BASE
sub ax,bx
mov T2,ax
mov ax,T2
mov bx,tarifa
imul bx
mov T3,ax
mov ax,T3
mov bx,MULTIPLICADOR_EXTRA
imul bx
mov T4,ax
mov ax,T4
mov salarioExtra,ax
mov ax,conExtra
mov bx,1
add ax,bx
mov T5,ax
mov ax,T5
mov conExtra,ax
jmp L27
L26:
mov ax,horas
mov bx,tarifa
imul bx
mov T6,ax
mov ax,T6
mov salarioBase,ax
mov ax,0
mov salarioExtra,ax
L27:
mov ax,salarioBase
mov bx,salarioExtra
add ax,bx
mov T7,ax
mov ax,T7
mov salarioBruto,ax
mov ax,salarioBruto
mov bx,UMBRAL_IMPUESTO
cmp ax,bx
jge L30
jmp L29
L30:
mov ax,salarioBruto
mov bx,0
cmp ax,bx
je L29
jmp L28
L28:
mov ax,salarioBruto
mov bx,TASA_IMPUESTO
imul bx
mov T8,ax
mov ax,T8
mov impuesto,ax
mov ax,conImpuesto
mov bx,1
add ax,bx
mov T9,ax
mov ax,T9
mov conImpuesto,ax
jmp L31
L29:
mov ax,0
mov impuesto,ax
L31:
mov ax,salarioBruto
mov bx,impuesto
sub ax,bx
mov T10,ax
mov ax,T10
mov bx,SEGURO
sub ax,bx
mov T11,ax
mov ax,T11
mov salarioNeto,ax
mov ax,totalNomina
mov bx,salarioNeto
add ax,bx
mov T12,ax
mov ax,T12
mov totalNomina,ax
mov ax,salarioNeto
mov bx,salarioMax
cmp ax,bx
jg L32
jmp L33
L32:
mov ax,salarioNeto
mov salarioMax,ax
L33:
mov ax,salarioNeto
mov bx,salarioMin
cmp ax,bx
jl L36
jmp L35
L36:
mov ax,salarioNeto
mov bx,0
cmp ax,bx
jg L34
jmp L35
L34:
mov ax,salarioNeto
mov salarioMin,ax
L35:
mov ah,09h
lea dx,Scad13
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioBruto
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad14
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioNeto
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
L24:
mov ax,k
mov bx,1
add ax,bx
mov k,ax
jmp L17
L19:
mov ax,numEmpleados
mov bx,0
cmp ax,bx
jg L37
jmp L38
L37:
mov ax,totalNomina
mov bx,1
imul bx
mov T13,ax
mov ax,T13
cwd
mov bx,numEmpleados
idiv bx
mov T14,ax
mov ax,T14
mov promedio,ax
L38:
mov ah,09h
lea dx,Scad15
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad16
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad17
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad18
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad19
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad20
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
call read_num
mov opcion,ax
mov ax,opcion
mov bx,1
cmp ax,bx
je L40
mov ax,opcion
mov bx,2
cmp ax,bx
je L41
mov ax,opcion
mov bx,3
cmp ax,bx
je L42
mov ax,opcion
mov bx,4
cmp ax,bx
je L43
jmp L44
L40:
mov ah,09h
lea dx,Scad21
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,totalNomina
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L39
L41:
mov ah,09h
lea dx,Scad22
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,conExtra
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad23
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,conImpuesto
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L39
L42:
mov ah,09h
lea dx,Scad24
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioMax
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad25
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioMin
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad26
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,promedio
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L39
L43:
mov ah,09h
lea dx,Scad27
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad28
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,totalNomina
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad29
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioMax
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad30
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,salarioMin
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad31
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,promedio
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad32
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,conExtra
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ah,09h
lea dx,Scad33
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,conImpuesto
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L39
L44:
mov ah,09h
lea dx,Scad34
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
L39:
mov ah,09h
lea dx,Scad35
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,3
mov i,ax
L45:
mov ax,i
mov bx,0
cmp ax,bx
jg L48
jmp L47
L48:
mov ax,procesoOk
mov bx,1
cmp ax,bx
je L46
jmp L47
L46:
mov ax,i
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,i
mov bx,1
sub ax,bx
mov T15,ax
mov ax,T15
mov i,ax
jmp L45
L47:
mov ah,09h
lea dx,Scad36
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,numEmpleados
mov m,ax
L49:
mov ax,m
mov bx,1
cmp ax,bx
jge L50
jmp L51
L50:
mov ax,m
call print_num
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,m
mov bx,1
sub ax,bx
mov m,ax
jmp L49
L51:
mov ax,0
mov firmas,ax
mov ah,09h
lea dx,Scad37
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
L52:
mov ah,09h
lea dx,empresa
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,firmas
mov bx,1
add ax,bx
mov T16,ax
mov ax,T16
mov firmas,ax
mov ax,firmas
mov bx,2
cmp ax,bx
jl L52
jmp L53
L53:
lea di,despedida
lea si,Scad38
L54:
mov al,[si]
cmp al,'$'
je L55
mov [di],al
inc si
inc di
jmp L54
L55:
lea si,Scad39
L56:
mov al,[si]
cmp al,'$'
je L57
mov [di],al
inc si
inc di
jmp L56
L57:
mov al,'$'
mov [di],al
mov ah,09h
lea dx,despedida
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
mov ax,totalNomina
mov bx,0
cmp ax,bx
jg L60
jmp L59
L60:
mov ax,numEmpleados
mov bx,0
cmp ax,bx
jg L58
jmp L59
L58:
mov ah,09h
lea dx,Scad40
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L61
L59:
mov ax,totalNomina
mov bx,0
cmp ax,bx
je L62
jmp L63
L62:
mov ah,09h
lea dx,Scad41
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
jmp L64
L63:
mov ah,09h
lea dx,Scad42
int 21h
mov ah,09h
lea dx,SaltoLinea
int 21h
L64:
L61:
mov ah,09h
lea dx,Scad43
int 21h
mov ah,09h
lea dx,SaltoLinea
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
