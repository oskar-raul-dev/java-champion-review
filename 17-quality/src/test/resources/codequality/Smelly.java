package smelly;

import java.math.BigDecimal;
import java.util.*;

// Código con olores a propósito: CodequalityTest lo pasa por las cuatro herramientas. No se compila con el módulo.
class smelly_prices {

    private int unused;

    // Nunca escribas new BigDecimal(0.1) en código de dinero
    public BigDecimal tax() {
        return new BigDecimal(0.16);
    }

    public BigDecimal fromVariable(double amount) {
        return new BigDecimal(amount);
    }

    public boolean same(Integer a, Integer b) {
        return a == b;
    }

    public boolean isEmpty(List<String> items) {
        if (items.size() == 0) return true; else return false;
    }

    public void pause() {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public int length(String text) {
        if (text == null) {
            System.out.println("sin texto");
        }
        return text.length();
    }
}
