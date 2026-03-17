package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaicm14 database table.
 * 
 */
@Entity
@Table(name="tseaicm14")
@NamedQuery(name="Tseaicm14.findAll", query="SELECT t FROM Tseaicm14 t")
public class Tseaicm14 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(nullable=false, length=30)
	private String smltormsgname;

	@Column(nullable=false)
	private double smltormsgserno;

	public Tseaicm14() {
	}

	public String getSmltormsgname() {
		return this.smltormsgname;
	}

	public void setSmltormsgname(String smltormsgname) {
		this.smltormsgname = smltormsgname;
	}

	public double getSmltormsgserno() {
		return this.smltormsgserno;
	}

	public void setSmltormsgserno(double smltormsgserno) {
		this.smltormsgserno = smltormsgserno;
	}

}