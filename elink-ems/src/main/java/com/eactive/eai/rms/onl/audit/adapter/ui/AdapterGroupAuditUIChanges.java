package com.eactive.eai.rms.onl.audit.adapter.ui;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
@JsonPropertyOrder({ "adapterGroups", "adapters", "adapterPropGroups", "adapterProps" })
public class AdapterGroupAuditUIChanges {
	List<AdapterGroupAuditUI> adapterGroups;
	List<AdapterAuditUI> adapters;
	List<AdapterPropGroupAuditUI> adapterPropGroups;
	List<AdapterPropAuditUI> adapterProps;
}
