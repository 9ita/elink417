package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaihs05 database table.
 * 
 */
@Entity
@Table(name="tseaihs05")
@NamedQuery(name="Tseaihs05.findAll", query="SELECT t FROM Tseaihs05 t")
public class Tseaihs05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaihs05PK id;

	@Column(length=200)
	private String columnvalue;

	public Tseaihs05() {
	}

	public Tseaihs05PK getId() {
		return this.id;
	}

	public void setId(Tseaihs05PK id) {
		this.id = id;
	}

	public String getColumnvalue() {
		return this.columnvalue;
	}

	public void setColumnvalue(String columnvalue) {
		this.columnvalue = columnvalue;
	}

}