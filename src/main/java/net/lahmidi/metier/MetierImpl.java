package net.lahmidi.metier;

import net.lahmidi.dao.IDao;

public class MetierImpl implements IMetier{
    private IDao dao; //Couplage faible

    public MetierImpl(IDao dao) {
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
    public void setDao(IDao  dao) {
        this.dao = dao;
    }
}
