package code.intermedio;

import code.semantico.EvaluadorExpresiones;
import code.semantico.Repositorio;
import code.semantico.Simbolo;
import code.semantico.TokenTipo;
import compilerTools.Token;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * Recorre la lista de tokens (post-semántica) y emite código ensamblador
 * 8086 a través de {@link GeneradorASM}. Versión espejo de
 * {@link GeneradorCodigoIntermedio}: mantiene la misma estrategia de
 * cursor + switch por tipo de token, pero traduce a instrucciones .asm
 * en lugar de tres direcciones.
 *
 * Esta primera pasada cubre: declaraciones, asignaciones, expresiones
 * aritméticas, MOSTRAR/LEER (cadenas y números), condicionales si/sino,
 * ciclos while e isac (for). Quedan fuera por ahora suich (switch) y
 * repite/hasta.
 */
public class GeneradorCodigoASM {

    private final ArrayList<Token> tokens;
    private final GeneradorASM gen;
    private int pos;

    public GeneradorCodigoASM(GeneradorASM generador) {
        ArrayList<Token> base = Repositorio.listaTokensFiltrados.isEmpty()
                ? Repositorio.listaTokens
                : Repositorio.listaTokensFiltrados;

        ArrayList<Token> limpios = new ArrayList<>();
        for (Token t : base) {
            if (!TokenTipo.ERROR.equals(t.getLexicalComp())) limpios.add(t);
        }
        this.tokens = limpios;
        this.gen = generador;
        this.pos = 0;
    }

    // ── Helpers de cursor ────────────────────────────────────────────────

    private String comp(int i) {
        return (i < 0 || i >= tokens.size()) ? "" : tokens.get(i).getLexicalComp();
    }

    private String lex(int i) {
        return (i < 0 || i >= tokens.size()) ? "" : tokens.get(i).getLexeme();
    }

    private boolean skipParenIzq() {
        if (TokenTipo.PAREN_IZQ.equals(comp(pos))) { pos++; return true; }
        return false;
    }
    private boolean skipParenDer() {
        if (TokenTipo.PAREN_DER.equals(comp(pos))) { pos++; return true; }
        return false;
    }
    private boolean skipLlaveIzq() {
        if (TokenTipo.LLAVE_IZQ.equals(comp(pos))) { pos++; return true; }
        return false;
    }
    private boolean skipLlaveDer() {
        if (TokenTipo.LLAVE_DER.equals(comp(pos))) { pos++; return true; }
        return false;
    }
    private boolean skipPuntoComa() {
        if (TokenTipo.PUNTO_COMA.equals(comp(pos))) { pos++; return true; }
        return false;
    }

    /** Devuelve el índice del ')' que cierra a {@code start} (donde apunta al primer token DESPUÉS del '('). */
    private int posCierreParen(int start) {
        int depth = 0;
        for (int j = start; j < tokens.size(); j++) {
            String c = comp(j);
            if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
            else if (TokenTipo.PAREN_DER.equals(c)) {
                if (depth == 0) return j;
                depth--;
            }
        }
        return tokens.size();
    }

    // ── Punto de entrada ─────────────────────────────────────────────────

    public void generar(String tipoTokenFinal) {
        while (pos < tokens.size() && !comp(pos).equals(tipoTokenFinal)) {
            generarSentencia();
        }
    }

    private void generarSentencia() {
        switch (comp(pos)) {
            case TokenTipo.VAR:
            case TokenTipo.CONST:          procesarDeclaracion(); break;
            case TokenTipo.MOSTRAR:        procesarMostrar();     break;
            case TokenTipo.LEER:           procesarLeer();        break;
            case TokenTipo.SI:             procesarSi();          break;
            case TokenTipo.WHILE:          procesarWhile();       break;
            case TokenTipo.FOR:            procesarFor();         break;
            case TokenTipo.REPITE:         procesarRepite();      break;
            case TokenTipo.SWITCH:         procesarSwitch();      break;
            case TokenTipo.IDENTIFICADOR:
                if (TokenTipo.ASIGNACION.equals(comp(pos + 1))) procesarAsignacion();
                else pos++;
                break;
            case TokenTipo.BREAK:
                pos++;
                skipPuntoComa();
                break;
            default:
                pos++;
                break;
        }
    }

    // ── Declaración: VAR tipo id [:= expr] (, id [:= expr])* ; ───────────

    private void procesarDeclaracion() {
        pos++;                                   // VAR / CONST
        if (pos < tokens.size()) pos++;          // tipo

        while (pos < tokens.size() && !TokenTipo.PUNTO_COMA.equals(comp(pos))) {
            if (TokenTipo.COMA.equals(comp(pos))) { pos++; continue; }

            if (TokenTipo.IDENTIFICADOR.equals(comp(pos))
                    && TokenTipo.ASIGNACION.equals(comp(pos + 1))) {
                String nombreVar = lex(pos);

                int j = pos + 2;
                while (j < tokens.size()
                        && !TokenTipo.PUNTO_COMA.equals(comp(j))
                        && !TokenTipo.COMA.equals(comp(j))) j++;

                emitirAsignacion(nombreVar, pos + 2, j);
                pos = j;
                continue;
            }
            pos++;
        }
        skipPuntoComa();
    }

    // ── id := expr ; ─────────────────────────────────────────────────────

    private void procesarAsignacion() {
        String nombreVar = lex(pos);
        pos++;                                   // id
        pos++;                                   // :=

        int start = pos;
        while (pos < tokens.size() && !TokenTipo.PUNTO_COMA.equals(comp(pos))) pos++;
        int end = pos;
        skipPuntoComa();

        emitirAsignacion(nombreVar, start, end);
    }

    /**
     * Núcleo de la asignación: si el destino es de tipo texto y la fuente
     * es un literal cadena o un identificador texto, emite una copia byte
     * a byte. En cualquier otro caso, evalúa la expresión numérica en
     * [start, end) y la asigna.
     */
    private void emitirAsignacion(String nombreVar, int start, int end) {
        if (end <= start) return;

        Simbolo dest = Repositorio.tablaSimbolos.get(nombreVar);
        boolean destEsTexto = dest != null && TokenTipo.TIPO_TEXTO.equals(dest.getTipoDato());

        // Asignación a variable texto: literal, identificador texto o
        // concatenación de varios segmentos con &+.
        if (destEsTexto) {
            if (buscarOpProf0(start, end, TokenTipo.CONCAT) >= 0) {
                if (emitirConcatATexto(nombreVar, start, end)) return;
                // Si no se pudo armar, caer al comentario de no soportada
            } else if (end - start == 1) {
                String c = comp(start);
                if (TokenTipo.CADENA.equals(c)) {
                    String tmp = gen.declararLiteralCadena(lex(start));
                    gen.copiarCadena(tmp, nombreVar);
                    return;
                }
                if (TokenTipo.IDENTIFICADOR.equals(c)) {
                    Simbolo fuente = Repositorio.tablaSimbolos.get(lex(start));
                    if (fuente != null && TokenTipo.TIPO_TEXTO.equals(fuente.getTipoDato())) {
                        gen.copiarCadena(lex(start), nombreVar);
                        return;
                    }
                }
            }
            gen.comentario("[asignación a cadena no soportada: " + nombreVar + "]");
            return;
        }

        // Asignación numérica
        String resultado = emitirExpresionEnRango(start, end);
        if (!resultado.isEmpty()) gen.asignar(resultado, nombreVar);
    }

    /**
     * Concatena segmentos `s1 &+ s2 &+ ...` en la variable texto destino.
     * Cada segmento debe ser un literal cadena o un identificador de
     * tipo texto. Devuelve false si encuentra un segmento no admisible
     * (en cuyo caso el llamador imprime el comentario de "no soportada").
     */
    private boolean emitirConcatATexto(String destino, int start, int end) {
        ArrayList<String> fuentes = new ArrayList<>();
        int segStart = start;
        int depth = 0;
        for (int j = start; j <= end; j++) {
            boolean cierreSegmento = (j == end);
            String c = j < end ? comp(j) : "";

            if (!cierreSegmento) {
                if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
                else if (TokenTipo.PAREN_DER.equals(c)) depth--;
                else if (depth == 0 && TokenTipo.CONCAT.equals(c)) cierreSegmento = true;
            }

            if (cierreSegmento) {
                String fuente = fuenteSegmentoTexto(segStart, j);
                if (fuente == null) return false;
                fuentes.add(fuente);
                segStart = j + 1;
            }
        }
        if (fuentes.isEmpty()) return false;

        gen.iniciarConcat(destino);
        for (String f : fuentes) gen.agregarSegmentoConcat(f);
        gen.terminarConcat();
        return true;
    }

    /** Devuelve el nombre ASM (Scad temporal o variable) de un segmento de 1 token. */
    private String fuenteSegmentoTexto(int s, int e) {
        if (e - s != 1) return null;
        String c = comp(s);
        if (TokenTipo.CADENA.equals(c)) {
            return gen.declararLiteralCadena(lex(s));
        }
        if (TokenTipo.IDENTIFICADOR.equals(c)) {
            Simbolo simb = Repositorio.tablaSimbolos.get(lex(s));
            if (simb != null && TokenTipo.TIPO_TEXTO.equals(simb.getTipoDato())) {
                return lex(s);
            }
        }
        return null;
    }

    // ── MOSTRAR (expr) ; ─────────────────────────────────────────────────

    private void procesarMostrar() {
        pos++;                                   // MOSTRAR
        if (!skipParenIzq()) {
            avanzarHasta(TokenTipo.PUNTO_COMA);
            return;
        }
        int start = pos;
        int end   = posCierreParen(start);

        emitirMostrar(start, end);
        gen.saltoLinea();

        pos = end;
        skipParenDer();
        skipPuntoComa();
    }

    private void emitirMostrar(int start, int end) {
        if (end <= start) return;

        // Caso 1: un solo token
        if (end - start == 1) {
            String c = comp(start);
            if (TokenTipo.CADENA.equals(c)) {
                String tmp = gen.declararLiteralCadena(lex(start));
                gen.imprimirCadena(tmp);
                return;
            }
            if (TokenTipo.IDENTIFICADOR.equals(c)) {
                Simbolo s = Repositorio.tablaSimbolos.get(lex(start));
                if (s != null && TokenTipo.TIPO_TEXTO.equals(s.getTipoDato())) {
                    gen.imprimirCadena(lex(start));
                } else {
                    gen.imprimirNumero(lex(start));
                }
                return;
            }
            if (TokenTipo.ENTERO.equals(c) || TokenTipo.FLOTANTE.equals(c)) {
                gen.imprimirNumero(GeneradorASM.sanitizarOperando(lex(start)));
                return;
            }
            if (TokenTipo.CARACTER.equals(c)) {
                String tmp = gen.declararLiteralCadena("\"" + lex(start).replace("'", "") + "\"");
                gen.imprimirCadena(tmp);
                return;
            }
        }

        // Caso 2: expresión aritmética
        String resultado = emitirExpresionEnRango(start, end);
        if (!resultado.isEmpty()) gen.imprimirNumero(resultado);
    }

    // ── LEER (id) ; ──────────────────────────────────────────────────────

    private void procesarLeer() {
        pos++;                                   // LEER
        skipParenIzq();

        if (TokenTipo.IDENTIFICADOR.equals(comp(pos))) {
            String id = lex(pos);
            Simbolo s = Repositorio.tablaSimbolos.get(id);
            if (s != null && TokenTipo.TIPO_TEXTO.equals(s.getTipoDato())) {
                gen.leerCadena(id);
            } else {
                gen.leerNumero(id);
            }
            pos++;
        }
        skipParenDer();
        skipPuntoComa();
    }

    // ── SI (cond) { } [SINO ...] ─────────────────────────────────────────

    private void procesarSi() {
        String etiqTrue  = gen.nuevaEtiq();
        String etiqFalso = gen.nuevaEtiq();

        pos++;                                   // SI
        skipParenIzq();
        int condStart = pos;
        int condEnd   = posCierreParen(condStart);

        procesarCondicion(condStart, condEnd, etiqTrue, etiqFalso);

        pos = condEnd;
        skipParenDer();

        gen.etiqueta(etiqTrue);
        skipLlaveIzq();
        generar(TokenTipo.LLAVE_DER);
        skipLlaveDer();

        if (TokenTipo.SINO.equals(comp(pos))) {
            pos++;
            String etiqFin = gen.nuevaEtiq();
            gen.salto(etiqFin);
            gen.etiqueta(etiqFalso);

            if (TokenTipo.SI.equals(comp(pos))) {
                procesarSi();
            } else {
                skipLlaveIzq();
                generar(TokenTipo.LLAVE_DER);
                skipLlaveDer();
            }
            gen.etiqueta(etiqFin);
        } else {
            gen.etiqueta(etiqFalso);
        }
    }

    // ── WHILE (cond) { } ─────────────────────────────────────────────────

    private void procesarWhile() {
        String etiqInicio = gen.nuevaEtiq();
        String etiqCuerpo = gen.nuevaEtiq();
        String etiqFin    = gen.nuevaEtiq();

        gen.etiqueta(etiqInicio);

        pos++;                                   // WHILE
        skipParenIzq();
        int condStart = pos;
        int condEnd   = posCierreParen(condStart);

        procesarCondicion(condStart, condEnd, etiqCuerpo, etiqFin);

        pos = condEnd;
        skipParenDer();

        gen.etiqueta(etiqCuerpo);
        skipLlaveIzq();
        generar(TokenTipo.LLAVE_DER);
        skipLlaveDer();

        gen.salto(etiqInicio);
        gen.etiqueta(etiqFin);
    }

    // ── FOR (init ; cond ; incr) { } ─────────────────────────────────────

    private void procesarFor() {
        String etiqInicio = gen.nuevaEtiq();
        String etiqCuerpo = gen.nuevaEtiq();
        String etiqFin    = gen.nuevaEtiq();

        pos++;                                   // FOR
        skipParenIzq();

        // Localizar punto-y-coma del init y de la condición, y el ')' final.
        int firstSemi = -1, secondSemi = -1, parenClose = -1, depth = 0;
        for (int j = pos; j < tokens.size(); j++) {
            String c = comp(j);
            if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
            else if (TokenTipo.PAREN_DER.equals(c)) {
                if (depth == 0) { parenClose = j; break; }
                depth--;
            } else if (TokenTipo.PUNTO_COMA.equals(c) && depth == 0) {
                if (firstSemi == -1)       firstSemi  = j;
                else if (secondSemi == -1) secondSemi = j;
            }
        }
        if (firstSemi < 0 || secondSemi < 0 || parenClose < 0) {
            avanzarHasta(TokenTipo.LLAVE_DER);
            return;
        }

        // Inicialización: var T id := expr  ó  id := expr
        emitirInitFor(firstSemi);
        pos = firstSemi + 1;

        gen.etiqueta(etiqInicio);
        procesarCondicion(pos, secondSemi, etiqCuerpo, etiqFin);
        pos = secondSemi + 1;

        // Capturar los incrementos para diferirlos al final del cuerpo
        ArrayList<String[]> incrementos = new ArrayList<>();
        while (pos < parenClose) {
            String c = comp(pos);
            if (TokenTipo.OP_INCREMENTO.equals(c) && pos + 1 < parenClose) {
                incrementos.add(new String[]{"++", lex(pos + 1)});
                pos += 2;
            } else if (TokenTipo.OP_DECREMENTO.equals(c) && pos + 1 < parenClose) {
                incrementos.add(new String[]{"--", lex(pos + 1)});
                pos += 2;
            } else {
                pos++;
            }
        }
        skipParenDer();

        gen.etiqueta(etiqCuerpo);
        skipLlaveIzq();
        generar(TokenTipo.LLAVE_DER);
        skipLlaveDer();

        for (String[] incr : incrementos) {
            String op = "++".equals(incr[0]) ? "+" : "-";
            gen.operacionAritmetica(op, incr[1], "1", incr[1]);
        }

        gen.salto(etiqInicio);
        gen.etiqueta(etiqFin);
    }

    // ── REPITE { } HASTA (cond);  (do-while, cont. mientras cond cierta) ──
    //
    // LABEL Linicio:
    //   <cuerpo>
    //   IF cond GOTO Linicio        (si la condición se cumple, vuelve)
    // LABEL Lfin:
    private void procesarRepite() {
        String etiqInicio = gen.nuevaEtiq();
        String etiqFin    = gen.nuevaEtiq();

        gen.etiqueta(etiqInicio);

        pos++;                                   // REPITE
        skipLlaveIzq();
        generar(TokenTipo.LLAVE_DER);
        skipLlaveDer();

        if (TokenTipo.HASTA.equals(comp(pos))) pos++;
        skipParenIzq();
        int condStart = pos;
        int condEnd   = posCierreParen(condStart);

        procesarCondicion(condStart, condEnd, etiqInicio, etiqFin);

        pos = condEnd;
        skipParenDer();
        skipPuntoComa();

        gen.etiqueta(etiqFin);
    }

    // ── SUICH (expr) { caso V: ... rompe; ... defecto: ... } ─────────────
    //
    // Estrategia (espejo del generador intermedio):
    //  1) Evaluar expr en un operando (variable o temp).
    //  2) Pasada 1: registrar valor, etiqueta y posición de cada caso.
    //  3) Pasada 2: emitir cadena de comparaciones `if var==valor goto Lc`.
    //  4) Pasada 3: emitir cada cuerpo prefijado por su etiqueta y
    //     terminado en `goto Lfin`.
    private void procesarSwitch() {
        pos++;                                   // SWITCH
        skipParenIzq();
        int expStart = pos;
        int expEnd   = posCierreParen(expStart);
        String varSwitch = emitirExpresionEnRango(expStart, expEnd);
        pos = expEnd;
        skipParenDer();
        skipLlaveIzq();

        List<String>  valoresCaso = new ArrayList<>();
        List<String>  etiqsCaso   = new ArrayList<>();
        List<Integer> iniciosCaso = new ArrayList<>();
        String etiqDefecto = null;
        int    inicioDefecto = -1;
        String etiqFin = gen.nuevaEtiq();

        int depthL = 0;
        while (pos < tokens.size()) {
            String c = comp(pos);
            if (TokenTipo.LLAVE_DER.equals(c) && depthL == 0) break;

            if (TokenTipo.LLAVE_IZQ.equals(c)) { depthL++; pos++; continue; }
            if (TokenTipo.LLAVE_DER.equals(c)) { depthL--; pos++; continue; }

            if (depthL == 0) {
                if (TokenTipo.CASE.equals(c)) {
                    pos++;
                    String valor = GeneradorASM.sanitizarOperando(lex(pos));
                    pos++;
                    if (TokenTipo.DOS_PUNTOS.equals(comp(pos))) pos++;
                    valoresCaso.add(valor);
                    etiqsCaso.add(gen.nuevaEtiq());
                    iniciosCaso.add(pos);
                } else if (TokenTipo.DEFAULT.equals(c)) {
                    pos++;
                    if (TokenTipo.DOS_PUNTOS.equals(comp(pos))) pos++;
                    etiqDefecto = gen.nuevaEtiq();
                    inicioDefecto = pos;
                } else {
                    pos++;
                }
            } else {
                pos++;
            }
        }
        int finSwitch = pos;

        // Saltos: comparar var con cada valor
        for (int i = 0; i < valoresCaso.size(); i++) {
            gen.compararSiCumple(varSwitch, "::", valoresCaso.get(i), etiqsCaso.get(i));
        }
        gen.salto(etiqDefecto != null ? etiqDefecto : etiqFin);

        // Cuerpos de cada caso
        for (int i = 0; i < valoresCaso.size(); i++) {
            gen.etiqueta(etiqsCaso.get(i));
            generarCuerpoCaso(iniciosCaso.get(i));
            gen.salto(etiqFin);
        }

        if (etiqDefecto != null && inicioDefecto >= 0) {
            gen.etiqueta(etiqDefecto);
            generarCuerpoCaso(inicioDefecto);
        }

        gen.etiqueta(etiqFin);

        pos = finSwitch;
        skipLlaveDer();
    }

    /** Genera código desde {@code inicio} hasta el primer break/case/default/'}'. */
    private void generarCuerpoCaso(int inicio) {
        pos = inicio;
        int depth = 0;
        while (pos < tokens.size()) {
            String c = comp(pos);
            if (depth == 0 && (TokenTipo.BREAK.equals(c)   || TokenTipo.CASE.equals(c)
                            || TokenTipo.DEFAULT.equals(c) || TokenTipo.LLAVE_DER.equals(c))) {
                break;
            }
            if (TokenTipo.LLAVE_IZQ.equals(c)) depth++;
            if (TokenTipo.LLAVE_DER.equals(c)) depth--;
            generarSentencia();
        }
    }

    private void emitirInitFor(int endExcl) {
        if (TokenTipo.VAR.equals(comp(pos))) {
            pos++;
            if (pos < tokens.size()) pos++;      // tipo
        }
        if (TokenTipo.IDENTIFICADOR.equals(comp(pos))
                && TokenTipo.ASIGNACION.equals(comp(pos + 1))) {
            String nombreVar = lex(pos);
            emitirAsignacion(nombreVar, pos + 2, endExcl);
        }
        pos = endExcl;
    }

    // ── Condiciones (-y- / -o- / -n- + comparaciones) ────────────────────

    /**
     * Si la condición [start, end) es cierta salta a {@code etiqTrue};
     * en caso contrario, a {@code etiqFalso}. Resuelve precedencia con
     * el clásico OR < AND < NOT < comparación y respeta paréntesis.
     */
    private void procesarCondicion(int start, int end, String etiqTrue, String etiqFalso) {
        // Eliminar paréntesis externos redundantes
        while (start < end - 1
                && TokenTipo.PAREN_IZQ.equals(comp(start))
                && cierreCoincide(start, end - 1)) {
            start++;
            end--;
        }

        int orPos = buscarOpProf0(start, end, TokenTipo.LOGICO_OR);
        if (orPos >= 0) {
            String evalDer = gen.nuevaEtiq();
            procesarCondicion(start, orPos, etiqTrue, evalDer);
            gen.etiqueta(evalDer);
            procesarCondicion(orPos + 1, end, etiqTrue, etiqFalso);
            return;
        }

        int andPos = buscarOpProf0(start, end, TokenTipo.LOGICO_AND);
        if (andPos >= 0) {
            String evalDer = gen.nuevaEtiq();
            procesarCondicion(start, andPos, evalDer, etiqFalso);
            gen.etiqueta(evalDer);
            procesarCondicion(andPos + 1, end, etiqTrue, etiqFalso);
            return;
        }

        if (TokenTipo.LOGICO_NOT.equals(comp(start))) {
            procesarCondicion(start + 1, end, etiqFalso, etiqTrue);
            return;
        }

        // Hoja: buscar comparación
        int cmpPos = buscarComparacionProf0(start, end);
        if (cmpPos < 0) {
            // Condición sin comparador: tratar como (valor != 0)
            String op = emitirExpresionEnRango(start, end);
            gen.compararSiCumple(op, ":!", "0", etiqTrue);
            gen.salto(etiqFalso);
            return;
        }

        String operador = comp(cmpPos);
        String op1 = emitirExpresionEnRango(start, cmpPos);
        String op2 = emitirExpresionEnRango(cmpPos + 1, end);
        gen.compararSiCumple(op1, operador, op2, etiqTrue);
        gen.salto(etiqFalso);
    }

    /** True si el '(' en {@code aper} cierra exactamente en {@code cer}. */
    private boolean cierreCoincide(int aper, int cer) {
        int depth = 0;
        for (int j = aper; j <= cer; j++) {
            String c = comp(j);
            if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
            else if (TokenTipo.PAREN_DER.equals(c)) {
                depth--;
                if (depth == 0) return j == cer;
            }
        }
        return false;
    }

    /** Primer índice de {@code tipo} en [start, end) con profundidad 0 de paréntesis. */
    private int buscarOpProf0(int start, int end, String tipo) {
        int depth = 0;
        for (int j = start; j < end; j++) {
            String c = comp(j);
            if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
            else if (TokenTipo.PAREN_DER.equals(c)) depth--;
            else if (depth == 0 && tipo.equals(c)) return j;
        }
        return -1;
    }

    private int buscarComparacionProf0(int start, int end) {
        int depth = 0;
        for (int j = start; j < end; j++) {
            String c = comp(j);
            if (TokenTipo.PAREN_IZQ.equals(c))      depth++;
            else if (TokenTipo.PAREN_DER.equals(c)) depth--;
            else if (depth == 0 && esComparacion(c)) return j;
        }
        return -1;
    }

    private boolean esComparacion(String c) {
        return TokenTipo.OP_MAYOR.equals(c)
            || TokenTipo.OP_MENOR.equals(c)
            || TokenTipo.OP_MAYOR_IGUAL.equals(c)
            || TokenTipo.OP_MENOR_IGUAL.equals(c)
            || TokenTipo.OP_IGUAL_IGUAL.equals(c)
            || TokenTipo.OP_DIFERENTE.equals(c);
    }

    // ── Expresiones aritméticas ──────────────────────────────────────────

    private String emitirExpresionEnRango(int start, int end) {
        ArrayList<String> exp = new ArrayList<>();
        for (int j = start; j < end; j++) {
            String op = tokenAOperando(j);
            if (op != null) exp.add(op);
        }
        if (exp.isEmpty())   return "0";
        if (exp.size() == 1) return GeneradorASM.sanitizarOperando(exp.get(0));
        return generarPostfijaASM(EvaluadorExpresiones.infijaAPostfija(exp));
    }

    private String generarPostfijaASM(ArrayList<String> postfija) {
        Stack<String> pila = new Stack<>();
        for (String tok : postfija) {
            if (esOperador(tok)) {
                String op2 = pila.isEmpty() ? "0" : pila.pop();
                String op1 = pila.isEmpty() ? "0" : pila.pop();
                String temp = gen.nuevaTemp();
                gen.operacionAritmetica(
                        tok,
                        GeneradorASM.sanitizarOperando(op1),
                        GeneradorASM.sanitizarOperando(op2),
                        temp);
                pila.push(temp);
            } else {
                pila.push(tok);
            }
        }
        return pila.isEmpty() ? "0" : GeneradorASM.sanitizarOperando(pila.pop());
    }

    private String tokenAOperando(int i) {
        switch (comp(i)) {
            case TokenTipo.IDENTIFICADOR:
            case TokenTipo.ENTERO:
            case TokenTipo.FLOTANTE:       return lex(i);
            case TokenTipo.BOOLEAN_TRUE:   return "cierto";
            case TokenTipo.BOOLEAN_FALSE:  return "falso";
            case TokenTipo.SUMA:           return "+";
            case TokenTipo.RESTA:          return "-";
            case TokenTipo.MULTIPLICACION: return "*";
            case TokenTipo.DIVISION:       return "/";
            case TokenTipo.MODULO:         return "%";
            case TokenTipo.PAREN_IZQ:      return "(";
            case TokenTipo.PAREN_DER:      return ")";
            default:                       return null;
        }
    }

    private boolean esOperador(String tok) {
        return "+".equals(tok) || "-".equals(tok)
            || "*".equals(tok) || "/".equals(tok)
            || "%".equals(tok);
    }

    private void avanzarHasta(String tipoTokenObjetivo) {
        while (pos < tokens.size() && !tipoTokenObjetivo.equals(comp(pos))) pos++;
        if (pos < tokens.size()) pos++;
    }
}
