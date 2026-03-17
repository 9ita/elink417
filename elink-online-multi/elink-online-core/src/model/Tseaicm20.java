package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.math.BigDecimal;


/**
 * The persistent class for the tseaicm20 database table.
 * 
 */
@Entity
@Table(name="tseaicm20")
@NamedQuery(name="Tseaicm20.findAll", query="SELECT t FROM Tseaicm20 t")
public class Tseaicm20 implements Serializable {
	private static final long serialVersionUID = 1L;

	@EmbeddedId
	private Tseaicm20PK id;

	@Column(length=200)
	private String codename;

	@Column(name="codename_en", length=200)
	private String codenameEn;

	@Column(length=8)
	private String createby;

	@Column(length=14)
	private String createon;

	@Column(length=50)
	private String ext1;

	@Column(length=50)
	private String ext2;

	@Column(length=50)
	private String ext3;

	@Column(length=50)
	private String ext4;

	@Column(length=50)
	private String ext5;

	@Column(length=50)
	private String parentcode;

	@Column(length=50)
	private String parentcodegroup;

	@Column(precision=10)
	private BigDecimal seq;

	@Column(length=8)
	private String updateby;

	@Column(length=14)
	private String updateon;

	@Column(length=1)
	private String useyn;

	public Tseaicm20() {
	}

	public Tseaicm20PK getId() {
		return this.id;
	}

	public void setId(Tseaicm20PK id) {
		this.id = id;
	}

	public String getCodename() {
		return this.codename;
	}

	public void setCodename(String codename) {
		this.codename = codename;
	}

	public String getCodenameEn() {
		return this.codenameEn;
	}

	public void setCodenameEn(String codenameEn) {
		this.codenameEn = codenameEn;
	}

	public String getCreateby() {
		return this.createby;
	}

	public void setCreateby(String createby) {
		this.createby = createby;
	}

	public String getCreateon() {
		return this.createon;
	}

	public void setCreateon(String createon) {
		this.createon = createon;
	}

	public String getExt1() {
		return this.ext1;
	}

	public void setExt1(String ext1) {
		this.ext1 = ext1;
	}

	public String getExt2() {
		return this.ext2;
	}

	public void setExt2(String ext2) {
		this.ext2 = ext2;
	}

	public String getExt3() {
		return this.ext3;
	}

	public void setExt3(String ext3) {
		this.ext3 = ext3;
	}

	public String getExt4() {
		return this.ext4;
	}

	public void setExt4(String ext4) {
		this.ext4 = ext4;
	}

	public String getExt5() {
		return this.ext5;
	}

	public void setExt5(String ext5) {
		this.ext5 = ext5;
	}

	public String getParentcode() {
		return this.parentcode;
	}

	public void setParentcode(String parentcode) {
		this.parentcode = parentcode;
	}

	public String getParentcodegroup() {
		return this.parentcodegroup;
	}

	public void setParentcodegroup(String parentcodegroup) {
		this.parentcodegroup = parentcodegroup;
	}

	public BigDecimal getSeq() {
		return this.seq;
	}

	public void setSeq(BigDecimal seq) {
		this.seq = seq;
	}

	public String getUpdateby() {
		return this.updateby;
	}

	public void setUpdateby(String updateby) {
		this.updateby = updateby;
	}

	public String getUpdateon() {
		return this.updateon;
	}

	public void setUpdateon(String updateon) {
		this.updateon = updateon;
	}

	public String getUseyn() {
		return this.useyn;
	}

	public void setUseyn(String useyn) {
		this.useyn = useyn;
	}

}