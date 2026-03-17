DROP TABLE tseailg41;
DROP TABLE tseailg42;
DROP TABLE tseailg43;
DROP TABLE tseailg44;
DROP TABLE tseailg45;
DROP TABLE tseailg46;
DROP TABLE tseailg47;

CREATE TABLE tseailg41 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg41_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg42 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg42_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg43 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg43_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg44 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg44_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg45 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg45_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg46 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,	
	headerdata varchar(4000) NULL,	
	CONSTRAINT tseailg46_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);

CREATE TABLE tseailg47 (
	eaisvcserno varchar(300) NOT NULL,
	logprcssserno varchar(3) NOT NULL,
	layoutname varchar(200) NULL,
	headerdata 	varchar(4000) NULL,	
	CONSTRAINT tseailg47_pkey PRIMARY KEY (eaisvcserno, logprcssserno)
);