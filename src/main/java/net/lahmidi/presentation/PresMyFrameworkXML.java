package net.lahmidi.presentation;

import net.lahmidi.framework.XmlApplicationContext;
import net.lahmidi.metier.IMetier;

public class PresMyFrameworkXML {
    public static void main(String[] args) throws Exception {
        XmlApplicationContext context = new XmlApplicationContext("myconfig.xml");
        IMetier metier = context.getBean(IMetier.class);
        System.out.println("RES= " + metier.calcul());
    }
}
