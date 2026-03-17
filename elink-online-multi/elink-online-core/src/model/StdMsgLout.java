package model;

import java.io.Serializable;
import jakarta.persistence.*;
import java.sql.Timestamp;


/**
 * The persistent class for the std_msg_lout database table.
 * 
 */
@Entity
@Table(name="std_msg_lout")
@NamedQuery(name="StdMsgLout.findAll", query="SELECT s FROM StdMsgLout s")
public class StdMsgLout implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@Column(name="layout_name", unique=true, nullable=false, length=500)
	private String layoutName;

	@Column(name="create_datetime", nullable=false)
	private Timestamp createDatetime;

	@Column(name="layout_desc", length=1000)
	private String layoutDesc;

	@Column(name="update_datetime", nullable=false)
	private Timestamp updateDatetime;

	@Column(name="writer_name", nullable=false, length=1000)
	private String writerName;

	public StdMsgLout() {
	}

	public String getLayoutName() {
		return this.layoutName;
	}

	public void setLayoutName(String layoutName) {
		this.layoutName = layoutName;
	}

	public Timestamp getCreateDatetime() {
		return this.createDatetime;
	}

	public void setCreateDatetime(Timestamp createDatetime) {
		this.createDatetime = createDatetime;
	}

	public String getLayoutDesc() {
		return this.layoutDesc;
	}

	public void setLayoutDesc(String layoutDesc) {
		this.layoutDesc = layoutDesc;
	}

	public Timestamp getUpdateDatetime() {
		return this.updateDatetime;
	}

	public void setUpdateDatetime(Timestamp updateDatetime) {
		this.updateDatetime = updateDatetime;
	}

	public String getWriterName() {
		return this.writerName;
	}

	public void setWriterName(String writerName) {
		this.writerName = writerName;
	}

}