package net.lahmidi.metier;

import net.lahmidi.dao.IDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component("metier")
@net.lahmidi.framework.annotations.Component("metier")
public class MetierImpl implements IMetier{
    private IDao dao; //Couplage faible

    @Autowired
    public MetierImpl(@Qualifier("d") IDao dao) {
        this.dao = dao;
    }

    public MetierImpl() {
    }


    @Override
    public double calcul() {
        double t= dao.getData();
        double res = t * 12 * Math.PI/2 * Math.cos(t);
        return res;
    }
    /*
    * Pour Injecter dans l'attribut dao
    * un objet d'une classe qui implémente l'interface IDO
     */
    @net.lahmidi.framework.annotations.Autowired
    public void setDao(IDao  dao) {
        this.dao = dao;
    }
}
