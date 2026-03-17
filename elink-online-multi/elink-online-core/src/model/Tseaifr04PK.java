package model;

import java.io.Serializable;
import jakarta.persistence.*;

/**
 * The primary key class for the tseaifr04 database table.
 * 
 */
@Embeddable
public class Tseaifr04PK implements Serializable {
	//default serial version id, required for serializable classes.
	private static final long serialVersionUID = 1L;

	@Column(unique=true, nullable=false, length=50)
	private String adptrbzwkgroupname;

	@Column(unique=true, nullable=false, length=3)
	private String msgdstcd;

	@Column(unique=true, nullable=false, length=1)
	private String iodstcd;

	@Column(unique=true, nullable=false)
	private Integer groupinorno;

	@Column(unique=true, nullable=false)
	private Integer fldprcssno;

	public Tseaifr04PK() {
	}
	public String getAdptrbzwkgroupname() {
		return this.adptrbzwkgroupname;
	}
	public void setAdptrbzwkgroupname(String adptrbzwkgroupname) {
		this.adptrbzwkgroupname = adptrbzwkgroupname;
	}
	public String getMsgdstcd() {
		return this.msgdstcd;
	}
	public void setMsgdstcd(String msgdstcd) {
		this.msgdstcd = msgdstcd;
	}
	public String getIodstcd() {
		return this.iodstcd;
	}
	public void setIodstcd(String iodstcd) {
		this.iodstcd = iodstcd;
	}
	public Integer getGroupinorno() {
		return this.groupinorno;
	}
	public void setGroupinorno(Integer groupinorno) {
		this.groupinorno = groupinorno;
	}
	public Integer getFldprcssno() {
		return this.fldprcssno;
	}
	public void setFldprcssno(Integer fldprcssno) {
		this.fldprcssno = fldprcssno;
	}

	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof Tseaifr04PK)) {
			return false;
		}
		Tseaifr04PK castOther = (Tseaifr04PK)other;
		return 
			this.adptrbzwkgroupname.equals(castOther.adptrbzwkgroupname)
			&& this.msgdstcd.equals(castOther.msgdstcd)
			&& this.iodstcd.equals(castOther.iodstcd)
			&& this.groupinorno.equals(castOther.groupinorno)
			&& this.fldprcssno.equals(castOther.fldprcssno);
	}

	public int hashCode() {
		final int prime = 31;
		int hash = 17;
		hash = hash * prime + this.adptrbzwkgroupname.hashCode();
		hash = hash * prime + this.msgdstcd.hashCode();
		hash = hash * prime + this.iodstcd.hashCode();
		hash = hash * prime + this.groupinorno.hashCode();
		hash = hash * prime + this.fldprcssno.hashCode();
		
		return hash;
	}
}