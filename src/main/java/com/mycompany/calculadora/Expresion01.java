package com.mycompany.calculadora;

import java.util.ArrayDeque;
import java.util.Deque;

public class Expresion01 {

    public static final String OPERADORES = "^*/+-";

    public Expresion01() {
        // Constructor público requerido para instanciar la clase.
    }

    public int evaluaPosfija(String posfija) {
        validarExpresion(posfija, "La expresión posfija");

        Deque<Integer> pila = new ArrayDeque<>();

        for (int i = 0; i < posfija.length(); i++) {
            char simbolo = posfija.charAt(i);

            if (Character.isWhitespace(simbolo)) {
                continue;
            }

            if (Character.isDigit(simbolo)) {
                pila.push(Character.getNumericValue(simbolo));
            } else if (esOperador(simbolo)) {
                validarOperandosSuficientes(pila, simbolo);

                int op2 = pila.pop();
                int op1 = pila.pop();
                int resultado = realizarOperacion(op1, simbolo, op2);

                pila.push(resultado);
            } else {
                throw new IllegalArgumentException("Símbolo no válido en expresión posfija: " + simbolo);
            }
        }

        if (pila.size() != 1) {
            throw new IllegalArgumentException("Expresión posfija inválida: sobran operandos");
        }

        return pila.pop();
    }

    public String infija2posfija(String infija) {
        validarExpresion(infija, "La expresión infija");

        StringBuilder posfija = new StringBuilder();
        Deque<Character> pila = new ArrayDeque<>();
        TipoToken tokenAnterior = TipoToken.NINGUNO;

        for (int i = 0; i < infija.length(); i++) {
            char simbolo = infija.charAt(i);

            if (Character.isWhitespace(simbolo)) {
                continue;
            }

            TipoToken tipoActual = obtenerTipoToken(simbolo);

            switch (tipoActual) {
                case OPERANDO:
                    validarOperando(tokenAnterior, simbolo);
                    posfija.append(simbolo);
                    tokenAnterior = TipoToken.OPERANDO;
                    break;

                case PARENTESIS_IZQ:
                    validarParentesisIzquierdo(tokenAnterior);
                    pila.push(simbolo);
                    tokenAnterior = TipoToken.PARENTESIS_IZQ;
                    break;

                case PARENTESIS_DER:
                    validarParentesisDerecho(tokenAnterior);
                    vaciarHastaParentesisIzquierdo(pila, posfija);
                    tokenAnterior = TipoToken.PARENTESIS_DER;
                    break;

                case OPERADOR:
                    validarOperador(tokenAnterior, simbolo);
                    procesarOperador(simbolo, pila, posfija);
                    tokenAnterior = TipoToken.OPERADOR;
                    break;

                default:
                    throw new IllegalArgumentException("Símbolo no válido en expresión infija: " + simbolo);
            }
        }

        validarFinalExpresion(tokenAnterior);
        vaciarOperadoresRestantes(pila, posfija);

        return posfija.toString();
    }

    private int realizarOperacion(int op1, char operador, int op2) {
        switch (operador) {
            case '^':
                return (int) Math.pow(op1, op2);
            case '*':
                return op1 * op2;
            case '/':
                if (op2 == 0) {
                    throw new ArithmeticException("No se puede dividir entre cero");
                }
                return op1 / op2;
            case '+':
                return op1 + op2;
            case '-':
                return op1 - op2;
            default:
                throw new IllegalArgumentException("Operador no válido: " + operador);
        }
    }

    private void validarExpresion(String expresion, String nombre) {
        if (expresion == null || expresion.trim().isEmpty()) {
            throw new IllegalArgumentException(nombre + " no puede ser nula o vacía");
        }
    }

    private void validarOperandosSuficientes(Deque<Integer> pila, char operador) {
        if (pila.size() < 2) {
            throw new IllegalArgumentException(
                    "Expresión posfija inválida: faltan operandos para el operador " + operador
            );
        }
    }

    private void validarOperando(TipoToken tokenAnterior, char simbolo) {
        if (tokenAnterior == TipoToken.OPERANDO || tokenAnterior == TipoToken.PARENTESIS_DER) {
            throw new IllegalArgumentException("Falta un operador antes del operando: " + simbolo);
        }
    }

    private void validarOperador(TipoToken tokenAnterior, char operador) {
        if (tokenAnterior == TipoToken.NINGUNO
                || tokenAnterior == TipoToken.OPERADOR
                || tokenAnterior == TipoToken.PARENTESIS_IZQ) {
            throw new IllegalArgumentException("Operador mal ubicado: " + operador);
        }
    }

    private void validarParentesisIzquierdo(TipoToken tokenAnterior) {
        if (tokenAnterior == TipoToken.OPERANDO || tokenAnterior == TipoToken.PARENTESIS_DER) {
            throw new IllegalArgumentException("Falta operador antes del paréntesis izquierdo");
        }
    }

    private void validarParentesisDerecho(TipoToken tokenAnterior) {
        if (tokenAnterior == TipoToken.NINGUNO
                || tokenAnterior == TipoToken.OPERADOR
                || tokenAnterior == TipoToken.PARENTESIS_IZQ) {
            throw new IllegalArgumentException("Paréntesis derecho mal ubicado");
        }
    }

    private void validarFinalExpresion(TipoToken tokenAnterior) {
        if (tokenAnterior == TipoToken.OPERADOR || tokenAnterior == TipoToken.PARENTESIS_IZQ) {
            throw new IllegalArgumentException("La expresión infija termina de forma inválida");
        }
    }

    private void vaciarHastaParentesisIzquierdo(Deque<Character> pila, StringBuilder posfija) {
        while (!pila.isEmpty() && !esParentesisIzquierdo(pila.peek())) {
            posfija.append(pila.pop());
        }

        if (pila.isEmpty()) {
            throw new IllegalArgumentException("Paréntesis derecho sin paréntesis izquierdo");
        }

        pila.pop();
    }

    private void vaciarOperadoresRestantes(Deque<Character> pila, StringBuilder posfija) {
        while (!pila.isEmpty()) {
            char operador = pila.pop();

            if (esParentesisIzquierdo(operador)) {
                throw new IllegalArgumentException("Paréntesis izquierdo sin cerrar");
            }

            posfija.append(operador);
        }
    }

    private void procesarOperador(char operador, Deque<Character> pila, StringBuilder posfija) {
        while (!pila.isEmpty()
                && esOperador(pila.peek())
                && debeDesapilarOperador(operador, pila.peek())) {
            posfija.append(pila.pop());
        }

        pila.push(operador);
    }

    private boolean debeDesapilarOperador(char operadorActual, char operadorEnPila) {
        if (esAsociativoDerecha(operadorActual)) {
            return prioridad(operadorActual) < prioridad(operadorEnPila);
        }

        return prioridad(operadorActual) <= prioridad(operadorEnPila);
    }

    private boolean esAsociativoDerecha(char operador) {
        return operador == '^';
    }

    private TipoToken obtenerTipoToken(char simbolo) {
        if (esOperando(simbolo)) {
            return TipoToken.OPERANDO;
        }

        if (esParentesisIzquierdo(simbolo)) {
            return TipoToken.PARENTESIS_IZQ;
        }

        if (esParentesisDerecho(simbolo)) {
            return TipoToken.PARENTESIS_DER;
        }

        if (esOperador(simbolo)) {
            return TipoToken.OPERADOR;
        }

        return TipoToken.DESCONOCIDO;
    }

    private boolean esParentesisDerecho(char simbolo) {
        return simbolo == ')';
    }

    private boolean esParentesisIzquierdo(char simbolo) {
        return simbolo == '(';
    }

    private int prioridad(char simbolo) {
        switch (simbolo) {
            case '+':
            case '-':
                return 1;
            case '*':
            case '/':
                return 2;
            case '^':
                return 3;
            default:
                throw new IllegalArgumentException("Operador sin prioridad definida: " + simbolo);
        }
    }

    private boolean esOperador(char simbolo) {
        return OPERADORES.indexOf(simbolo) >= 0;
    }

    private boolean esOperando(char simbolo) {
        return Character.isDigit(simbolo) || Character.isAlphabetic(simbolo);
    }

    private enum TipoToken {
        NINGUNO,
        OPERANDO,
        PARENTESIS_IZQ,
        PARENTESIS_DER,
        OPERADOR,
        DESCONOCIDO
    }
}