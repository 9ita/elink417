INSERT INTO std_msg_lout
(layout_name, layout_desc, writer_name, create_datetime, update_datetime)
VALUES('HANA_POC_SAMPLE', '하나은행 POC 기준샘플', 'admin', '2022-11-30 12:56:49.000', '2023-08-09 17:17:55.951');
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 1, 'msg_len', 'msg_len', '       ', 1, '         ', 2, '199', 1, 1, 6, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 2, 'global_id', 'global_id', '       ', 1, '         ', 2, 'GIDNO00000000001111', 1, 1, 29, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 3, 'service_id', 'service_id', '       ', 1, '         ', 2, 'ELINKSVC01', 1, 1, 10, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 4, 'service_cmt', 'service_cmt', '       ', 1, '         ', 2, 'ELINK TEST Service', 1, 1, 100, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 5, 'service_tn', 'service_tn', '       ', 1, '         ', 2, 'S', 1, 1, 1, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 6, 'Session_id', 'Session_id', '       ', 1, '         ', 2, 'SESSIONID001', 1, 1, 100, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 7, 'encrypt_yn', 'encrypt_yn', '       ', 1, '         ', 2, 'NO', 1, 1, 2, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 8, 'http_url', 'http_url', '       ', 1, '         ', 2, NULL, 1, 1, 100, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 9, 'screen_id', 'screen_id', '       ', 1, '         ', 2, 'SCREEN0000001', 1, 1, 13, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 10, 'scr_no', 'scr_no', '       ', 1, '         ', 2, '0000000000', 1, 1, 30, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 11, 'scr_dsc', 'scr_dsc', '       ', 1, '         ', 2, NULL, 1, 1, 100, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 12, 'usr_id', 'usr_id', '       ', 1, '         ', 2, 'USER000001', 1, 1, 10, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 13, 'ip_addr', 'ip_addr', '       ', 1, '         ', 2, NULL, 1, 1, 47, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 14, 'ip_mac', 'ip_mac', '       ', 1, '         ', 2, NULL, 1, 1, 12, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 15, 'com_code', 'com_code', '       ', 1, '         ', 2, 'EACT', 1, 1, 4, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 16, 'head_code', 'head_code', '       ', 1, '         ', 2, 'EACT001', 1, 1, 7, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 17, 'dept_cd', 'dept_cd', '       ', 1, '         ', 2, 'ELINK01', 1, 1, 7, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 18, 'conn_tp', 'conn_tp', '       ', 1, '         ', 2, 'CH', 1, 1, 2, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 19, 'Inter_chn', 'Inter_chn', '       ', 1, '         ', 2, 'EA', 1, 1, 2, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 20, 'recv_tm', 'recv_tm', '       ', 1, '         ', 2, NULL, 1, 1, 17, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 21, 'send_tm', 'send_tm', '       ', 1, '         ', 2, '20221219152000000', 1, 1, 17, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 22, 'return_gubun', 'return_gubun', '       ', 1, '         ', 2, '1', 1, 1, 1, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 23, 'return_value', 'return_value', '       ', 1, '         ', 2, NULL, 1, 1, 1, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 24, 'msg_id', 'msg_id', '       ', 1, '         ', 2, NULL, 1, 1, 7, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 25, 'msg_nm', 'msg_nm', '       ', 1, '         ', 2, NULL, 1, 1, 250, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 26, 'filler', 'filler', '       ', 1, '         ', 2, NULL, 1, 1, 125, 1);
INSERT INTO std_msg_lout_item
(layout_name, item_no, item_name, item_desc, ref_field_path, item_level, ref_value, item_type, default_value, array_size, field_type, data_length, data_type)
VALUES('HANA_POC_SAMPLE', 27, 'bizData', 'bizData', '       ', 1, '         ', 9, NULL, 0, 1, 0, 1);


