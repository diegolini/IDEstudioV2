package code.intermedio;

import code.semantico.Simbolo;
import code.semantico.TokenTipo;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Emisor de código ensamblador 8086 (compatible emu8086). Espejo de
 * {@link Generador3D}: gestiona contadores de temporales/etiquetas,
 * acumula declaraciones (.data) y cuerpo (.code) en buffers separados,
 * y los vuelca al archivo .asm con encabezado y subrutinas auxiliares
 * (print_num / read_num) sólo cuando se utilizan.
 */
public class GeneradorASM {

    private static final Logger LOG = Logger.getLogger(GeneradorASM.class.getName());

    private int contadorTemp = 0;
    private int contadorEtiq = 0;
    private int contadorCadenaTmp = 0;

    private final ArrayList<String> codigoASM_TMP = new ArrayList<>();
    private final ArrayList<String> declaracionesASM_TMP = new ArrayList<>();
    private final LinkedHashSet<String> temporalesNumDecl = new LinkedHashSet<>();
    private final ArrayList<String> cadenasTmpDecl = new ArrayList<>();

    private PrintStream archivoASM = System.out;
    private boolean usaReadNum = false;
    private boolean usaPrintNum = false;

    // ── Ciclo de vida ────────────────────────────────────────────────────

    public void inicializar() {
        contadorTemp = 0;
        contadorEtiq = 0;
        contadorCadenaTmp = 0;
        codigoASM_TMP.clear();
        declaracionesASM_TMP.clear();
        temporalesNumDecl.clear();
        cadenasTmpDecl.clear();
        usaReadNum = false;
        usaPrintNum = false;
    }

    public String nuevaTemp() {
        contadorTemp++;
        String t = "T" + contadorTemp;
        temporalesNumDecl.add(t);
        return t;
    }

    public String nuevaEtiq() {
        contadorEtiq++;
        return "L" + contadorEtiq;
    }

    // ── Tabla de símbolos → declaraciones .data ──────────────────────────

    public void convertirDeclaracionesASM(HashMap<String, Simbolo> tablaSimbolos) {
        declaracionesASM_TMP.add("SaltoLinea db 10,13,'$'");

        for (Simbolo simb : tablaSimbolos.values()) {
            String tipo   = simb.getTipoDato();
            String nombre = simb.getIdent();
            String valor  = simb.getValor() == null ? "" : simb.getValor();

            if (TokenTipo.TIPO_TEXTO.equals(tipo)) {
                declaracionesASM_TMP.add(declaracionTexto(nombre, valor));
            } else if (TokenTipo.TIPO_CAR.equals(tipo)) {
                String v = valor.replace("'", "");
                if (v.isEmpty()) v = " ";
                declaracionesASM_TMP.add(nombre + " db '" + v.charAt(0) + "'");
            } else if (TokenTipo.TIPO_LOGICO.equals(tipo)) {
                declaracionesASM_TMP.add(nombre + " dw " + ("cierto".equalsIgnoreCase(valor) ? 1 : 0));
            } else {
                int v;
                try { v = saturar16(Double.parseDouble(valor)); }
                catch (NumberFormatException e) { v = 0; }
                declaracionesASM_TMP.add(nombre + " dw " + v);
            }
        }
    }

    /**
     * Para variables texto siempre se reserva un buffer de ~256 bytes
     * para permitir asignaciones posteriores y lecturas por teclado sin
     * desbordar memoria.
     */
    private String declaracionTexto(String nombre, String valor) {
        // El procesador semántico puede dejar valores no-string en variables
        // de tipo texto (p.ej. "0" tras evaluar mal una concatenación con
        // &+). Si el valor no viene rodeado de comillas dobles, lo
        // tratamos como buffer vacío para no introducir basura en .data.
        if (valor == null || valor.isEmpty()
                || !(valor.startsWith("\"") && valor.endsWith("\""))) {
            return nombre + " db 255 dup(' '),'$'";
        }
        String v = valor.substring(1, valor.length() - 1);
        if (v.isEmpty()) {
            return nombre + " db 255 dup(' '),'$'";
        }
        int relleno = 250 - v.length();
        if (relleno <= 0) {
            return nombre + " db '" + v + "$'";
        }
        return nombre + " db '" + v + "$'," + relleno + " dup(' '),'$'";
    }

    /** Declara un literal cadena temporal (SX) y devuelve su nombre. */
    public String declararLiteralCadena(String literalConComillas) {
        contadorCadenaTmp++;
        String nombre = "Scad" + contadorCadenaTmp;
        String v = literalConComillas.replace("\"", "");
        cadenasTmpDecl.add(nombre + " db '" + v + "$'");
        return nombre;
    }

    // ── Emisión a cuerpo (.code) ─────────────────────────────────────────

    public void emit(String inst)             { codigoASM_TMP.add(inst); }
    public void etiqueta(String etiq)         { codigoASM_TMP.add(etiq + ":"); }
    public void salto(String etiq)            { codigoASM_TMP.add("jmp " + etiq); }
    public void comentario(String c)          { codigoASM_TMP.add("; " + c); }

    public void imprimirCadena(String var) {
        codigoASM_TMP.add("mov ah,09h");
        codigoASM_TMP.add("lea dx," + var);
        codigoASM_TMP.add("int 21h");
    }

    public void imprimirNumero(String operando) {
        usaPrintNum = true;
        codigoASM_TMP.add("mov ax," + operando);
        codigoASM_TMP.add("call print_num");
    }

    public void saltoLinea() {
        codigoASM_TMP.add("mov ah,09h");
        codigoASM_TMP.add("lea dx,SaltoLinea");
        codigoASM_TMP.add("int 21h");
    }

    public void leerCadena(String var) {
        String et1 = nuevaEtiq();
        String et2 = nuevaEtiq();
        codigoASM_TMP.add("mov si,0");
        codigoASM_TMP.add(et1 + ":");
        codigoASM_TMP.add("mov ah,01h");
        codigoASM_TMP.add("int 21h");
        codigoASM_TMP.add("cmp al,13");
        codigoASM_TMP.add("je " + et2);
        codigoASM_TMP.add("mov " + var + "[si],al");
        codigoASM_TMP.add("inc si");
        codigoASM_TMP.add("jmp " + et1);
        codigoASM_TMP.add(et2 + ":");
        codigoASM_TMP.add("mov " + var + "[si],'$'");
    }

    public void leerNumero(String var) {
        usaReadNum = true;
        codigoASM_TMP.add("call read_num");
        codigoASM_TMP.add("mov " + var + ",ax");
    }

    // ── Concatenación de cadenas: dst := s1 &+ s2 &+ ... ────────────────
    //
    // Se emite una única `lea di, destino` al inicio y, por cada
    // segmento, una copia byte a byte que no escribe el '$' del origen
    // (deja DI apuntando al siguiente hueco). Al cerrar se escribe un
    // '$' final como terminador real de la cadena resultante.

    public void iniciarConcat(String destino) {
        codigoASM_TMP.add("lea di," + destino);
    }

    public void agregarSegmentoConcat(String origen) {
        String et1 = nuevaEtiq();
        String et2 = nuevaEtiq();
        codigoASM_TMP.add("lea si," + origen);
        codigoASM_TMP.add(et1 + ":");
        codigoASM_TMP.add("mov al,[si]");
        codigoASM_TMP.add("cmp al,'$'");
        codigoASM_TMP.add("je " + et2);
        codigoASM_TMP.add("mov [di],al");
        codigoASM_TMP.add("inc si");
        codigoASM_TMP.add("inc di");
        codigoASM_TMP.add("jmp " + et1);
        codigoASM_TMP.add(et2 + ":");
    }

    public void terminarConcat() {
        codigoASM_TMP.add("mov al,'$'");
        codigoASM_TMP.add("mov [di],al");
    }

    /** Copia byte a byte hasta encontrar '$' (cadena → cadena). */
    public void copiarCadena(String origen, String destino) {
        String et1 = nuevaEtiq();
        String et2 = nuevaEtiq();
        codigoASM_TMP.add("lea si," + origen);
        codigoASM_TMP.add("lea di," + destino);
        codigoASM_TMP.add(et1 + ":");
        codigoASM_TMP.add("mov al,[si]");
        codigoASM_TMP.add("mov [di],al");
        codigoASM_TMP.add("cmp al,'$'");
        codigoASM_TMP.add("je " + et2);
        codigoASM_TMP.add("inc si");
        codigoASM_TMP.add("inc di");
        codigoASM_TMP.add("jmp " + et1);
        codigoASM_TMP.add(et2 + ":");
    }

    /** Asignación numérica: dst := src. */
    public void asignar(String src, String dst) {
        codigoASM_TMP.add("mov ax," + src);
        codigoASM_TMP.add("mov " + dst + ",ax");
    }

    /** Aritmética 16-bit con signo. Soporta + - * / %. */
    public void operacionAritmetica(String op, String op1, String op2, String resultado) {
        codigoASM_TMP.add("mov ax," + op1);
        switch (op) {
            case "+":
                codigoASM_TMP.add("mov bx," + op2);
                codigoASM_TMP.add("add ax,bx");
                codigoASM_TMP.add("mov " + resultado + ",ax");
                break;
            case "-":
                codigoASM_TMP.add("mov bx," + op2);
                codigoASM_TMP.add("sub ax,bx");
                codigoASM_TMP.add("mov " + resultado + ",ax");
                break;
            case "*":
                codigoASM_TMP.add("mov bx," + op2);
                codigoASM_TMP.add("imul bx");
                codigoASM_TMP.add("mov " + resultado + ",ax");
                break;
            case "/":
                codigoASM_TMP.add("cwd");
                codigoASM_TMP.add("mov bx," + op2);
                codigoASM_TMP.add("idiv bx");
                codigoASM_TMP.add("mov " + resultado + ",ax");
                break;
            case "%":
                codigoASM_TMP.add("cwd");
                codigoASM_TMP.add("mov bx," + op2);
                codigoASM_TMP.add("idiv bx");
                codigoASM_TMP.add("mov " + resultado + ",dx");
                break;
            default:
                LOG.log(Level.WARNING, "Operación aritmética no soportada: {0}", op);
        }
    }

    // ── Comparaciones ────────────────────────────────────────────────────

    /** Salta a {@code etiqTrue} si op1 OP op2; cae al siguiente cuando no. */
    public void compararSiCumple(String op1, String operador, String op2, String etiqTrue) {
        codigoASM_TMP.add("mov ax," + op1);
        codigoASM_TMP.add("mov bx," + op2);
        codigoASM_TMP.add("cmp ax,bx");
        codigoASM_TMP.add(instruccionSalto(operador) + " " + etiqTrue);
    }

    /** Salta a {@code etiqFalse} si NO se cumple op1 OP op2. */
    public void compararSiNoCumple(String op1, String operador, String op2, String etiqFalse) {
        codigoASM_TMP.add("mov ax," + op1);
        codigoASM_TMP.add("mov bx," + op2);
        codigoASM_TMP.add("cmp ax,bx");
        codigoASM_TMP.add(instruccionSaltoNegado(operador) + " " + etiqFalse);
    }

    private String instruccionSalto(String op) {
        switch (op) {
            case ">":  case "OP_MAYOR":       return "jg";
            case "<":  case "OP_MENOR":       return "jl";
            case ">=": case "OP_MAYOR_IGUAL": return "jge";
            case "<=": case "OP_MENOR_IGUAL": return "jle";
            case "::": case "OP_IGUAL_IGUAL": return "je";
            case ":!": case "OP_DIFERENTE":   return "jne";
            default: return "jmp";
        }
    }

    private String instruccionSaltoNegado(String op) {
        switch (op) {
            case ">":  case "OP_MAYOR":       return "jle";
            case "<":  case "OP_MENOR":       return "jge";
            case ">=": case "OP_MAYOR_IGUAL": return "jl";
            case "<=": case "OP_MENOR_IGUAL": return "jg";
            case "::": case "OP_IGUAL_IGUAL": return "jne";
            case ":!": case "OP_DIFERENTE":   return "je";
            default: return "jmp";
        }
    }

    // ── Sanitización de operandos ────────────────────────────────────────

    /**
     * Convierte literales decimales/booleanos a un literal entero válido
     * en ASM. Satura al rango representable en una palabra de 16 bits
     * con signo (-32768..32767) para evitar el error "over 16 bits" que
     * emu8086 levanta cuando un literal numérico se sale de rango.
     */
    public static String sanitizarOperando(String op) {
        if (op == null || op.isEmpty()) return "0";
        if ("cierto".equalsIgnoreCase(op)) return "1";
        if ("falso".equalsIgnoreCase(op))  return "0";
        try {
            double d = Double.parseDouble(op);
            return String.valueOf(saturar16(d));
        } catch (NumberFormatException ignored) { }
        return op;
    }

    /** Trunca a entero y satura al rango de palabra con signo de 16 bits. */
    private static int saturar16(double d) {
        long v = (long) d;
        if (v > 32767)  v = 32767;
        if (v < -32768) v = -32768;
        return (int) v;
    }

    // ── Salida a archivo ─────────────────────────────────────────────────

    public void crearArchivo(String rutaFuente) {
        String rutaASM = obtenerRutaASM(rutaFuente);
        try {
            archivoASM = new PrintStream(new FileOutputStream(rutaASM), false, StandardCharsets.UTF_8);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "No se pudo crear el archivo .asm en " + rutaASM, e);
        }
    }

    public void guardarEncabezadoASM() {
        archivoASM.println(".model small");
        archivoASM.println(".stack 100h");
        archivoASM.println(".data");
    }

    public void guardarDeclaracionesASM() {
        for (String d : declaracionesASM_TMP)  archivoASM.println(d);
        for (String s : cadenasTmpDecl)        archivoASM.println(s);
        for (String t : temporalesNumDecl)     archivoASM.println(t + " dw 0");
    }

    public void guardarSegmentoCodigo() {
        archivoASM.println("");
        archivoASM.println(".code");
        archivoASM.println("main:");
        archivoASM.println("mov ax,@data");
        archivoASM.println("mov ds,ax");
        archivoASM.println("");
    }

    public void guardarCuerpoASM() {
        for (String inst : codigoASM_TMP) archivoASM.println(inst);
    }

    public void guardarFinalASM() {
        archivoASM.println("");
        archivoASM.println("mov ah,4Ch");
        archivoASM.println("int 21h");
        if (usaPrintNum) escribirPrintNum();
        if (usaReadNum)  escribirReadNum();
        archivoASM.println("end main");
    }

    private void escribirPrintNum() {
        archivoASM.println("");
        archivoASM.println("print_num proc near");
        archivoASM.println("    push ax");
        archivoASM.println("    push bx");
        archivoASM.println("    push cx");
        archivoASM.println("    push dx");
        archivoASM.println("    mov bx,10");
        archivoASM.println("    xor cx,cx");
        archivoASM.println("    cmp ax,0");
        archivoASM.println("    jge pn_pos");
        archivoASM.println("    push ax");
        archivoASM.println("    mov ah,02h");
        archivoASM.println("    mov dl,'-'");
        archivoASM.println("    int 21h");
        archivoASM.println("    pop ax");
        archivoASM.println("    neg ax");
        archivoASM.println("pn_pos:");
        archivoASM.println("    cmp ax,0");
        archivoASM.println("    jne pn_loop");
        archivoASM.println("    mov ah,02h");
        archivoASM.println("    mov dl,'0'");
        archivoASM.println("    int 21h");
        archivoASM.println("    jmp pn_end");
        archivoASM.println("pn_loop:");
        archivoASM.println("    cmp ax,0");
        archivoASM.println("    je pn_print");
        archivoASM.println("    xor dx,dx");
        archivoASM.println("    div bx");
        archivoASM.println("    push dx");
        archivoASM.println("    inc cx");
        archivoASM.println("    jmp pn_loop");
        archivoASM.println("pn_print:");
        archivoASM.println("    cmp cx,0");
        archivoASM.println("    je pn_end");
        archivoASM.println("    pop dx");
        archivoASM.println("    add dl,'0'");
        archivoASM.println("    mov ah,02h");
        archivoASM.println("    int 21h");
        archivoASM.println("    dec cx");
        archivoASM.println("    jmp pn_print");
        archivoASM.println("pn_end:");
        archivoASM.println("    pop dx");
        archivoASM.println("    pop cx");
        archivoASM.println("    pop bx");
        archivoASM.println("    pop ax");
        archivoASM.println("    ret");
        archivoASM.println("print_num endp");
    }

    private void escribirReadNum() {
        archivoASM.println("");
        archivoASM.println("read_num proc near");
        archivoASM.println("    push bx");
        archivoASM.println("    push cx");
        archivoASM.println("    push dx");
        archivoASM.println("    push si");
        archivoASM.println("    xor cx,cx");
        archivoASM.println("    xor si,si");
        archivoASM.println("    mov bx,10");
        archivoASM.println("rn_loop:");
        archivoASM.println("    mov ah,01h");
        archivoASM.println("    int 21h");
        archivoASM.println("    cmp al,13");
        archivoASM.println("    je rn_done");
        archivoASM.println("    cmp al,'-'");
        archivoASM.println("    jne rn_check");
        archivoASM.println("    mov si,1");
        archivoASM.println("    jmp rn_loop");
        archivoASM.println("rn_check:");
        archivoASM.println("    cmp al,'0'");
        archivoASM.println("    jb rn_loop");
        archivoASM.println("    cmp al,'9'");
        archivoASM.println("    ja rn_loop");
        archivoASM.println("    sub al,'0'");
        archivoASM.println("    xor ah,ah");
        archivoASM.println("    push ax");
        archivoASM.println("    mov ax,cx");
        archivoASM.println("    mul bx");
        archivoASM.println("    mov cx,ax");
        archivoASM.println("    pop ax");
        archivoASM.println("    add cx,ax");
        archivoASM.println("    jmp rn_loop");
        archivoASM.println("rn_done:");
        archivoASM.println("    mov ax,cx");
        archivoASM.println("    cmp si,0");
        archivoASM.println("    je rn_end");
        archivoASM.println("    neg ax");
        archivoASM.println("rn_end:");
        archivoASM.println("    pop si");
        archivoASM.println("    pop dx");
        archivoASM.println("    pop cx");
        archivoASM.println("    pop bx");
        archivoASM.println("    ret");
        archivoASM.println("read_num endp");
    }

    public void cerrar() {
        if (archivoASM != System.out) archivoASM.close();
    }

    public static String obtenerRutaASM(String rutaFuente) {
        String ruta = rutaFuente.replaceAll("(?i)\\.id$", ".asm");
        return ruta.equals(rutaFuente) ? rutaFuente + ".asm" : ruta;
    }
}
