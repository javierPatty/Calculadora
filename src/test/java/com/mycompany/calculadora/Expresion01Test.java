/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package com.mycompany.calculadora;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Gateway
 */
public class Expresion01Test {
    
    public Expresion01Test() {
    }

    @Test
    public void testEvaluaPosfija() {
        System.out.println("evaluaPosfija");
        String posfija = "23+";
        Expresion01 instance = new Expresion01();
        int expResult = 5;
        int result = instance.evaluaPosfija(posfija);
        assertEquals(expResult, result);
        //fail("The test case is a prototype.");
    }

    @Test
    public void testInfija2posfija() {
        System.out.println("infija2posfija");
        String infija = "A+B";
        Expresion01 instance = new Expresion01();
        String expResult = "AB+";
        String result = instance.infija2posfija(infija);
        assertEquals(expResult, result);
        //fail("The test case is a prototype.");
    }
    
}
