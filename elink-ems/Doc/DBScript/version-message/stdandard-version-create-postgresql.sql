DROP TABLE tseaihs13;

CREATE TABLE tseaihs13 (
	columnname varchar(50) NOT NULL,
	columndesc varchar(400) NULL,
	columnlength numeric(10) NULL DEFAULT 0,
	iskey varchar(1) NULL,
	keyseq numeric(10) NULL DEFAULT 0,
	isinterface varchar(1) NULL,
	comboname varchar(40) NULL,
	combodepth numeric(10) NULL DEFAULT 0,
	columndefault varchar(200) NULL,
	orderseq numeric(10) NULL DEFAULT 0,
	CONSTRAINT tseaihs13_pkey PRIMARY KEY (columnname)
);


DROP TABLE tseaihs14;
	
CREATE TABLE tseaihs14 (
	bzwksvckeyname varchar(200) NOT NULL,
	modfimgtstusdstcd char (1) NULL,
	eailastamndyms varchar(17) NULL,
	CONSTRAINT tseaihs14_pk PRIMARY KEY (bzwksvckeyname)
);

DROP TABLE tseaihs15;

CREATE TABLE tseaihs15 (
	bzwksvckeyname varchar(200) NOT NULL,
	columnname varchar(50) NOT NULL,
	columnvalue varchar(200) NULL,
	CONSTRAINT tseaihs15_pkey PRIMARY KEY (bzwksvckeyname, columnname)
);

-- menuid, parentmenuid 는 사이트에 맞게 조정이 필요
INSERT INTO tseairm01
(menuid, parentmenuid, sortorder, menuname, menuurl, menuimage, displayyn, useyn, apppath, appcode)
VALUES('0503017', '0503000', 8, '서브 표준메시지 관리', '/monitoring/onl/admin/service/subMessageMan.view', NULL, 'Y', 'Y', NULL, 'ONL');
INSERT INTO tseairm01
(menuid, parentmenuid, sortorder, menuname, menuurl, menuimage, displayyn, useyn, apppath, appcode)
VALUES('0501022', '0501000', 8, '서브 표준 Default값 관리', '/monitoring/onl/admin/service/subDefaultMan.view', NULL, 'Y', 'Y', NULL, 'ONL');
