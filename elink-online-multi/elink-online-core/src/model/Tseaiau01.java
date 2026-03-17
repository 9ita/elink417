package model;

import java.io.Serializable;
import jakarta.persistence.*;


/**
 * The persistent class for the tseaiau01 database table.
 * 
 */
@Entity
@Table(name="tseaiau01")
@NamedQuery(name="Tseaiau01.findAll", query="SELECT t FROM Tseaiau01 t")
public class Tseaiau01 implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(unique=true, nullable=false, length=256)
	private String clientid;

	@Column(length=11)
	private String accesstokenvalidityseconds;

	@Column(length=256)
	private String allowedips;

	@Column(length=256)
	private String authorities;

	@Column(length=256)
	private String autoapprove;

	@Column(length=40)
	private String clientname;

	@Column(length=512)
	private String clientsecret;

	@Column(length=256)
	private String granttypes;

	@Column(length=8)
	private String modifiedby;

	@Column(length=14)
	private String modifiedon;

	@Column(length=256)
	private String redirecturi;

	@Column(length=11)
	private String refreshtokenvalidityseconds;

	@Column(length=4000)
	private String resourceids;

	@Column(length=1024)
	private String scope;

	@Column(length=4000)
	private String securitykey;

	public Tseaiau01() {
	}

	public String getClientid() {
		return this.clientid;
	}

	public void setClientid(String clientid) {
		this.clientid = clientid;
	}

	public String getAccesstokenvalidityseconds() {
		return this.accesstokenvalidityseconds;
	}

	public void setAccesstokenvalidityseconds(String accesstokenvalidityseconds) {
		this.accesstokenvalidityseconds = accesstokenvalidityseconds;
	}

	public String getAllowedips() {
		return this.allowedips;
	}

	public void setAllowedips(String allowedips) {
		this.allowedips = allowedips;
	}

	public String getAuthorities() {
		return this.authorities;
	}

	public void setAuthorities(String authorities) {
		this.authorities = authorities;
	}

	public String getAutoapprove() {
		return this.autoapprove;
	}

	public void setAutoapprove(String autoapprove) {
		this.autoapprove = autoapprove;
	}

	public String getClientname() {
		return this.clientname;
	}

	public void setClientname(String clientname) {
		this.clientname = clientname;
	}

	public String getClientsecret() {
		return this.clientsecret;
	}

	public void setClientsecret(String clientsecret) {
		this.clientsecret = clientsecret;
	}

	public String getGranttypes() {
		return this.granttypes;
	}

	public void setGranttypes(String granttypes) {
		this.granttypes = granttypes;
	}

	public String getModifiedby() {
		return this.modifiedby;
	}

	public void setModifiedby(String modifiedby) {
		this.modifiedby = modifiedby;
	}

	public String getModifiedon() {
		return this.modifiedon;
	}

	public void setModifiedon(String modifiedon) {
		this.modifiedon = modifiedon;
	}

	public String getRedirecturi() {
		return this.redirecturi;
	}

	public void setRedirecturi(String redirecturi) {
		this.redirecturi = redirecturi;
	}

	public String getRefreshtokenvalidityseconds() {
		return this.refreshtokenvalidityseconds;
	}

	public void setRefreshtokenvalidityseconds(String refreshtokenvalidityseconds) {
		this.refreshtokenvalidityseconds = refreshtokenvalidityseconds;
	}

	public String getResourceids() {
		return this.resourceids;
	}

	public void setResourceids(String resourceids) {
		this.resourceids = resourceids;
	}

	public String getScope() {
		return this.scope;
	}

	public void setScope(String scope) {
		this.scope = scope;
	}

	public String getSecuritykey() {
		return this.securitykey;
	}

	public void setSecuritykey(String securitykey) {
		this.securitykey = securitykey;
	}

}