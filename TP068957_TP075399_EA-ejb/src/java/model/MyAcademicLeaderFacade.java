/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 *
 * @author Charlotte Goh
 */
@Stateless
public class MyAcademicLeaderFacade extends AbstractFacade<MyAcademicLeader> {

    @PersistenceContext(unitName = "TP068957_TP075399_EA-ejbPU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public MyAcademicLeaderFacade() {
        super(MyAcademicLeader.class);
    }
    
}
