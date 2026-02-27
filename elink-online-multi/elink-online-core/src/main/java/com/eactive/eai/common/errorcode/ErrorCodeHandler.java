package com.eactive.eai.common.errorcode;

public class ErrorCodeHandler {

	private ErrorCodeHandler() {
	}

	public static String getMessage(String code) {
		return ErrorCodeManager.getInstance().getMessage(code);
	}

	public static String getMessage(String code, String[] args) {
		String msg = ErrorCodeManager.getInstance().getMessage(code);
		return makeMessage(msg, args);
	}

	private static String makeMessage(String msg, String[] args) {
		String keyword = null;
		String head = null;
		String tail = null;
		int idx = -1;
		
		for (int i = 0; i < args.length; i++) {
			keyword = "{" + (i + 1) + "}";
			idx = msg.indexOf(keyword);
			if (idx == -1) {
				continue;
			}

			head = msg.substring(0, idx);
			tail = msg.substring(idx + keyword.length());
			msg = head + args[i] + tail;
		}

		return msg;
	}
}
