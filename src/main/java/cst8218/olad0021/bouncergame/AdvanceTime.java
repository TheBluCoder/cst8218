/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/J2EE/EJB40/SingletonEjbClass.java to edit this template
 */
package cst8218.olad0021.bouncergame;


import cst8218.olad0021.bouncergame.ejb.BouncerFacade;
import cst8218.olad0021.bouncergame.entity.Bouncer;
import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.util.List;
//import jakarta.ejb.LocalBean;

/**
 *
 * @author olade
 */
@Singleton
@Startup
//@LocalBean
public class AdvanceTime {

    // Add business logic below. (Right-click in editor and choose
    // "Insert Code > Add Business Method")
    @EJB BouncerFacade bouncerFacade ;
    
    @Schedule(hour = "*", minute = "*", second = "*", persistent = false)
    public void simulateTimeStep() {
    //update all the Bouncers and save changes to the database
        List<Bouncer> bouncers = bouncerFacade.findAll();
        for (Bouncer bouncer : bouncers) {
            bouncer.timeStep();
            bouncerFacade.edit(bouncer);
        }
    }
}
