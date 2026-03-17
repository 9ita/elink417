package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaims01 database table.
 * 
 */
@Entity
@Table(name="tseaims01")
@NamedQuery(name="Tseaims01.findAll", query="SELECT t FROM Tseaims01 t")
public class Tseaims01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=12)
	private String msg;

	@Column(length=400)
	private String msgctnt;

	@Column(length=400)
	private String treatmatrctnt;

	public Tseaims01() {
	}

	public String getMsg() {
		return this.msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public String getMsgctnt() {
		return this.msgctnt;
	}

	public void setMsgctnt(String msgctnt) {
		this.msgctnt = msgctnt;
	}

	public String getTreatmatrctnt() {
		return this.treatmatrctnt;
	}

	public void setTreatmatrctnt(String treatmatrctnt) {
		this.treatmatrctnt = treatmatrctnt;
	}

}