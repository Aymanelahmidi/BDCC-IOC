package net.lahmidi.presentation;

import net.lahmidi.dao.DaoImpl;
import net.lahmidi.metier.MetierImpl;

public class Pres1 {
    public static void main(String[] args) {
        DaoImpl d = new DaoImpl();
        MetierImpl metier = new MetierImpl();
        metier.setDao(d);
        System.out.println("RES = " + metier.calcul());
    }
}
