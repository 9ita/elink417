package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaidr02 database table.
 * 
 */
@Entity
@Table(name="tseaidr02")
@NamedQuery(name="Tseaidr02.findAll", query="SELECT t FROM Tseaidr02 t")
public class Tseaidr02 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaidr02PK id;

	@Column(length=200)
	private String rmarkitemctnt;

	@Column(precision=10)
	private BigDecimal wholprcssnoitm;

	public Tseaidr02() {
	}

	public Tseaidr02PK getId() {
		return this.id;
	}

	public void setId(Tseaidr02PK id) {
		this.id = id;
	}

	public String getRmarkitemctnt() {
		return this.rmarkitemctnt;
	}

	public void setRmarkitemctnt(String rmarkitemctnt) {
		this.rmarkitemctnt = rmarkitemctnt;
	}

	public BigDecimal getWholprcssnoitm() {
		return this.wholprcssnoitm;
	}

	public void setWholprcssnoitm(BigDecimal wholprcssnoitm) {
		this.wholprcssnoitm = wholprcssnoitm;
	}

}