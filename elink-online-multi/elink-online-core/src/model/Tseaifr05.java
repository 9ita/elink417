package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr05 database table.
 * 
 */
@Entity
@Table(name="tseaifr05")
@NamedQuery(name="Tseaifr05.findAll", query="SELECT t FROM Tseaifr05 t")
public class Tseaifr05 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=200)
	private String lifecyclclsname;

	@Column(length=1)
	private String lifecyclusedstcd;

	private Integer lodinseq;

	public Tseaifr05() {
	}

	public String getLifecyclclsname() {
		return this.lifecyclclsname;
	}

	public void setLifecyclclsname(String lifecyclclsname) {
		this.lifecyclclsname = lifecyclclsname;
	}

	public String getLifecyclusedstcd() {
		return this.lifecyclusedstcd;
	}

	public void setLifecyclusedstcd(String lifecyclusedstcd) {
		this.lifecyclusedstcd = lifecyclusedstcd;
	}

	public Integer getLodinseq() {
		return this.lodinseq;
	}

	public void setLodinseq(Integer lodinseq) {
		this.lodinseq = lodinseq;
	}

}