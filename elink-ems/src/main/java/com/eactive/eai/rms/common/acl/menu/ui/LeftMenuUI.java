package com.eactive.eai.rms.common.acl.menu.ui;

import java.util.List;

import lombok.Data;

@Data

public class LeftMenuUI {

	private String lv3MenuId;
	private String menuName;
	private List<MenuUI> menuList;

}
