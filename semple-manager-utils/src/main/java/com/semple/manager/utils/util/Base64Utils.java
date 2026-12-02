package com.semple.manager.utils.util;

import org.apache.commons.codec.binary.Base64;

import java.io.UnsupportedEncodingException;

public class Base64Utils {
	private Base64Utils() {
	}

	public static String encode(byte[] bt) throws UnsupportedEncodingException {
		if (bt == null) {
			return null;
		} else {
			Base64 base64 = new Base64();
			bt = base64.encode(bt);
			String str = new String(bt, "UTF-8");
			return str;
		}
	}

	public static String encode(String s) throws UnsupportedEncodingException {
		return s == null ? null : encode(s.getBytes("UTF-8"));
	}

	public static byte[] decode(String str) throws UnsupportedEncodingException {
		if (str == null) {
			return null;
		} else {
			byte[] bt = str.getBytes("UTF-8");

			try {
				Base64 base64 = new Base64();
				bt = base64.decode(bt);
				return bt;
			} catch (Exception var3) {
				return null;
			}
		}
	}
}
