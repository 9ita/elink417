package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaifr08 database table.
 * 
 */
@Entity
@Table(name="tseaifr08")
@NamedQuery(name="Tseaifr08.findAll", query="SELECT t FROM Tseaifr08 t")
public class Tseaifr08 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Column(length=10)
	private String codename;

	@Column(length=40)
	private String nodename;

	@Column(length=40)
	private String queuename;

	public Tseaifr08() {
	}

	public String getCodename() {
		return this.codename;
	}

	public void setCodename(String codename) {
		this.codename = codename;
	}

	public String getNodename() {
		return this.nodename;
	}

	public void setNodename(String nodename) {
		this.nodename = nodename;
	}

	public String getQueuename() {
		return this.queuename;
	}

	public void setQueuename(String queuename) {
		this.queuename = queuename;
	}

}