package com.eactive.eai.custom.message;

import com.eactive.eai.common.util.Logger;
import com.eactive.eai.message.DefaultStandardItem;
import com.eactive.eai.message.StandardMessage;
import com.eactive.eai.message.filter.MessageFilter;
import com.eactive.eai.message.service.DefaultStandardMessageCoordinator;

@SuppressWarnings("serial")
public class FlatMessageFilterWooriOFEP implements MessageFilter {
//	private static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

	@Override
	public StandardMessage doFilter(StandardMessage message) {
		DefaultStandardItem.setMessageLengthFields(message);
		return message;
	}

//	public static void setMessageLengthFields(StandardMessage message) {
//		// 전체 길이 설정
//		int totalSize = 0;
//		try {
//			totalSize = message.getBytesDataLength();
//			message.setLlData(String.valueOf(totalSize));
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//
//		// DATA 부 길이 설정
//		int dataSize = 0;
//		try {
//			dataSize = message.getBizDataBytes().length;
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//		DefaultStandardMessageCoordinator.setItemValue(message, "STD_Message.DATA.DAT_LEN", String.valueOf(dataSize));
//
//		// MSG 부 길이 설정
//		int msgSize = 371;
//		try {
//			msgSize = message.getBytesDataLengthForPath("STD_Message.MSG");
//		} catch (Exception e) {
//			logger.error(e.getMessage());
//		}
//		DefaultStandardMessageCoordinator.setItemValue(message, "STD_Message.MSG.DAT_LEN",
//				String.valueOf(msgSize - 10));
//	}
}
