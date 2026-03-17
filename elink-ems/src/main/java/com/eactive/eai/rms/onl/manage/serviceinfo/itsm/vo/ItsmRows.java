package com.eactive.eai.rms.onl.manage.serviceinfo.itsm.vo;

import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "interfaces")
@XmlAccessorType(XmlAccessType.FIELD)
public class ItsmRows {

	@XmlElement(name = "interface")
	private List<ItsmRow> itsmRows = null;
	
	public ItsmRows() {
		itsmRows = new ArrayList<ItsmRow>();
	}
	
	public void add(ItsmRow itsmRow) {
		itsmRows.add(itsmRow);
	}

	public List<ItsmRow> getItsmRows() {
		return itsmRows;
	}

	public void setItsmRows(List<ItsmRow> itsmRows) {
		this.itsmRows = itsmRows;
	}
	
}
