package com.eactive.eai.common.lifecycle;

import java.io.Serializable;

import lombok.Data;

@Data
public class LifecycleVO implements Serializable, Comparable<LifecycleVO> {

	private static final long serialVersionUID = 1L;

	private String lifecycleClass;

	private int loadSequence;

	private String lifeCyclUseDstcd;

	public LifecycleVO() {
		this("", -1);
	}

	public LifecycleVO(String lifecycleClass, int loadSequence) {
		this.lifecycleClass = lifecycleClass;
		this.loadSequence = loadSequence;
	}

	public LifecycleVO(String lifecycleClass, int loadSequence, String lifeCyclUseDstcd) {
		this.lifecycleClass = lifecycleClass;
		this.loadSequence = loadSequence;
		this.lifeCyclUseDstcd = lifeCyclUseDstcd;
	}

	public int compareTo(LifecycleVO obj) {
		if (!(obj instanceof LifecycleVO)) {
			return -1;
		}
		LifecycleVO l = obj;
		return this.getLoadSequence() - l.getLoadSequence();
	}

}
