package net.lahmidi.presentation;

import net.lahmidi.metier.IMetier;
import org.springframework.boot.web.context.reactive.AnnotationConfigReactiveWebApplicationContext;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class PresSpringAnnotation {
    public static void main(String[] args) {
        ApplicationContext applicationContext = new AnnotationConfigApplicationContext("net.lahmidi");
        IMetier metier = applicationContext.getBean(IMetier.class);
        System.out.println("RES = "+metier.calcul());
    }
}
