/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8218.olad0021.bouncergame.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.io.Serializable;

/**
 *
 * @author olade
 */
@Entity
public class Bouncer implements Serializable {

    private static final long serialVersionUID = 1L;

    /* ===== Constants ===== */

    @Transient
    public static final double INITIAL_SIZE = 10.0;

    @Transient
    public static final double GRAVITY_ACCEL = 1.0;

    @Transient
    public static final double DECAY_RATE = 1.0;

    @Transient
    public static final double FRAME_WIDTH = 500.0;

    @Transient
    public static final double FRAME_HEIGHT = 500.0;

    @Transient
    public static final double MAX_SPEED = 10.0;


    /* ===== Entity Fields ===== */

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "SIZE", nullable = false)
    private Double size = INITIAL_SIZE;

    @Column(name = "X_COORDINATE", nullable = false)
    @DecimalMin("0.0")
    @DecimalMax("500.0")
    private Double xPosition;

    @Column(name = "Y_COORDINATE", nullable = false)
    @DecimalMin("0.0")
    @DecimalMax("500.0")
    private Double yPosition;

    @Column(name = "Y_SPEED", nullable = false)
    @DecimalMin("-10.0")
    @DecimalMax("10.0")
    private Double ySpeed;

    /* ===== Getters / Setters ===== */


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Bouncer)) {
            return false;
        }
        Bouncer other = (Bouncer) object;
        if ((this.id == null && other.id != null) || (this.id != null && !this.id.equals(other.id))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "cst8218.olad0021.bouncergame.entity.Bouncer[ id=" + id + " ]";
    }
    
    
     public void setSize(Double size) {
        this.size = size;
    }

    public void setxPosition(Double xPosition) {
        this.xPosition = xPosition;
    }

    public void setyPosition(Double yPosition) {
        this.yPosition = yPosition;
    }

    public void setySpeed(Double ySpeed ) {
        this.ySpeed = ySpeed;
    }

    public Double getSize() {
        return size;
    }

    public Double getxPosition() {
        return xPosition;
    }

    public Double getyPosition() {
        return yPosition;
    }

    public Double getySpeed() {
        return ySpeed;
    }

    public void timeStep() {
        // A bouncer resting on the bottom wall does not accelerate or move.
        if (yPosition == FRAME_HEIGHT && ySpeed == 0.0) {
            return;
        }

        // Gravity increases downward speed once per frame.
        ySpeed += GRAVITY_ACCEL;

        // Keep the speed within the valid assignment range.
        if (ySpeed > MAX_SPEED) {
            ySpeed = MAX_SPEED;
        } else if (ySpeed < -MAX_SPEED) {
            ySpeed = -MAX_SPEED;
        }

        // Apply the current speed to advance the vertical position.
        yPosition += ySpeed;

        // A collision with the top wall reverses direction and reduces speed.
        if (yPosition <= 0.0) {
            yPosition = 0.0;
            if (ySpeed != 0.0) {
                ySpeed = bounceFromTop();
            }
        }

        // A collision with the bottom wall reverses direction and reduces speed.
        if (yPosition >= FRAME_HEIGHT) {
            yPosition = FRAME_HEIGHT;
            if (ySpeed != 0.0) {
                ySpeed = bounceFromBottom();
            }
        }
    }

    private double bounceFromTop() {
        return Math.max(0.0, Math.abs(ySpeed) - DECAY_RATE);
    }

    private double bounceFromBottom() {
        return -Math.max(0.0, Math.abs(ySpeed) - DECAY_RATE);
    }
    
}
