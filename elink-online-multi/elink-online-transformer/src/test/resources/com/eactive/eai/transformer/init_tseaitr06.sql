INSERT INTO tseaitr06 (loutptrnname,loutptrndesc,msgloutcretnclsname) VALUES
	 ('BYTES','BYTE ASCII 전문 타입','com.eactive.eai.transformer.message.generator.BytesMessageGenerator'),
	 ('COMBYTES','HEADER만 정의한 BYTE ASCII 전문 타입','com.eactive.eai.transformer.message.generator.CommonBytesMessageGenerator'),
	 ('COMEBCDIC','HEADER만 정의한 BYTE EBCDIC 전문 타입','com.eactive.eai.transformer.message.generator.CommonEbcdicMessageGenerator'),
	 ('EBCDIC','BYTE EBCDIC 전문 타입','com.eactive.eai.transformer.message.generator.EbcdicMessageGenerator'),
	 ('FULLBYTES','BYPASSS용 ASCII 전문 타입','com.eactive.eai.transformer.message.generator.FullBytesMessageGenerator'),
	 ('JSON','표준 JSON 메시지','com.eactive.eai.transformer.message.generator.JSONMessageGenerator'),
	 ('MVBYTES','모니터링 파싱용 가변 BYTE ASCII 전문 타입','com.eactive.eai.transformer.message.generator.MonitoringVBytesMessageGenerator'),
	 ('MVEBCDIC','모니터링 파싱용 가변 BYTE EBCDIC 전문 타입','com.eactive.eai.transformer.message.generator.MonitoringVEbcdicMessageGenerator'),
	 ('ODDBYTES','인터넷뱅킹 금결원 응답전문 GRID의 건수가 0일 경우에도 실제 GRID는 1건이 설정','com.eactive.eai.transformer.message.generator.OddBytesMessageGenerator'),
	 ('VBYTES','가변 BYTE ASCII 전문 타입','com.eactive.eai.transformer.message.generator.VariableBytesMessageGenerator'),
	 ('VEBCDIC','가변 BYTE EBCDIC 전문 타입','com.eactive.eai.transformer.message.generator.VariableEbcdicMessageGenerator'),
	 ('VFIELD','가변 필드 지원','com.eactive.eai.transformer.message.generator.VariableFieldMessageGenerator'),
	 ('XML','XML 데이터','com.eactive.eai.transformer.message.generator.XMLMessageGenerator');
