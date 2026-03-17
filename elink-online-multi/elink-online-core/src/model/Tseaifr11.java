package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr11 database table.
 * 
 */
@Entity
@Table(name="tseaifr11")
@NamedQuery(name="Tseaifr11.findAll", query="SELECT t FROM Tseaifr11 t")
public class Tseaifr11 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaifr11PK id;

	@Column(length=50)
	private String adptrbzwkgroupname;

	@Column(length=20)
	private String eaisevrinstncname;

	@Column(length=30)
	private String eaisvcname;

	private Integer threshold;

	private Integer thresholdpersecond;

	@Column(length=12)
	private String thresholdtimeunit;

	public Tseaifr11() {
	}

	public Tseaifr11PK getId() {
		return this.id;
	}

	public void setId(Tseaifr11PK id) {
		this.id = id;
	}

	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}

	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}

	public String getEaisevrinstncname() {
		return this.eaisevrinstncname;
	}

	public void setEaisevrinstncname(String eaisevrinstncname) {
		this.eaisevrinstncname = eaisevrinstncname;
	}

	public String getEaisvcname() {
		return this.eaisvcname;
	}

	public void setEaisvcname(String eaisvcname) {
		this.eaisvcname = eaisvcname;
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

}