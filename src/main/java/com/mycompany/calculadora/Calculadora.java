package com.mycompany.calculadora;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Calculadora {

    private static final Logger LOGGER = Logger.getLogger(Calculadora.class.getName());

    public static void main(String[] args) {
        Expresion01 expresion = new Expresion01();

        String posfija = expresion.infija2posfija("-2");
        int resultado = expresion.evaluaPosfija(posfija);

        LOGGER.log(Level.INFO, "Expresión posfija: {0}", posfija);
        LOGGER.log(Level.INFO, "Resultado: {0}", resultado);
    }
}