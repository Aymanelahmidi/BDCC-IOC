package net.lahmidi.presentation;

import net.lahmidi.framework.AnnotationApplicationContext;
import net.lahmidi.metier.IMetier;

public class PresMyFrameworkAnnotation {
    public static void main(String[] args) throws Exception {
        AnnotationApplicationContext context = new AnnotationApplicationContext("net.lahmidi");
        IMetier metier = context.getBean(IMetier.class);
        System.out.println("RES= " + metier.calcul());
    }
}
