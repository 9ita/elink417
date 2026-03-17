package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr09 database table.
 * 
 */
@Entity
@Table(name="tseaifr09")
@NamedQuery(name="Tseaifr09.findAll", query="SELECT t FROM Tseaifr09 t")
public class Tseaifr09 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr09PK id;

	private Integer threshold;

	private Integer thresholdpersecond;

	@Column(length=12)
	private String thresholdtimeunit;

	@Column(length=1)
	private String useyn;

	public Tseaifr09() {
	}

	public Tseaifr09PK getId() {
		return this.id;
	}

	public void setId(Tseaifr09PK id) {
		this.id = id;
	}

	public Integer getThreshold() {
		return this.threshold;
	}

	public void setThreshold(Integer threshold) {
		this.threshold = threshold;
	}

	public Integer getThresholdpersecond() {
		return this.thresholdpersecond;
	}

	public void setThresholdpersecond(Integer thresholdpersecond) {
		this.thresholdpersecond = thresholdpersecond;
	}

	public String getThresholdtimeunit() {
		return this.thresholdtimeunit;
	}

	public void setThresholdtimeunit(String thresholdtimeunit) {
		this.thresholdtimeunit = thresholdtimeunit;
	}

	public String getUseyn() {
		return this.useyn;
	}

	public void setUseyn(String useyn) {
		this.useyn = useyn;
	}

}