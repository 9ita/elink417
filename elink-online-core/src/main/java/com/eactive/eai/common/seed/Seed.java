package com.eactive.eai.common.seed;

import java.nio.charset.Charset;

/**
 * 1.16Byte Server Key를 셋팅한다.
 * 2.샘플을 보고 사용한다.
 *
 */

public class Seed {

	public static void main(String[] args) throws Exception {

		System.out.println( Seed.decrypt("47T1fWZ+PqF2pqseL++jLg=="));
//
////		String planText = "AIORTA00051001001R0000AIORULE01       0000001              0821400646003112000000004721212121061705G30011        0000000000006520507000000000000000000000000010200       1000000000000000000000000000000000000000000000000000000000000000000000000011000000000000000000000010000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000008000000001400000091        90        92        Q         21000000000000000000000004000000000000005000000000000000000000000000004000000000000000000100000000004000000646000000000000000FR00200000000400000000330906REJECT                                            G301                00652                                                                                                                                                                                                                            31742FILTER                                            F200                0102721                                      R001                          0000                          0000                          0000                          0000                          0000                          30840MAIN                                              G300                0061707                  06                  P3501                         P4401                         P4601                         N4501                         P3402                         P4201                         00000235143TEMP                                                                                                                                                                                                                        31955TEMP                                                                                                                                                                                                                        00000000231758TEMP                                                                                                                                                                                                                        30623TEMP                                                                                                                                                                                                                        00004830906BASE00              G301_BASE00                                       N                    000000000000000000000025230906L11210000           G301_L11210000_37                                 N                    000000000000000000000003730906L9Z000007           G301_L9Z000007_42                                 N                    000000000000000000000004230906L9Z000210           G301_L9Z000210_47                                 N                    000000000000000000000004730906CF0342210           G301_CF0342210_26                                 N                    000000000000000000000002630906CF1200610           G301_CF1200610_00                                 N                    000000000000000000000000030906L21210100           G301_L21210100_57                                 N                    000000000000000000000005730906LA0600104           G301_LA0600104_55                                 N                    000000000000000000000005530906LC0000008           G301_LC0000008_00                                 N                    000000000000000000000000030906PE0000026           G301_PE0000026_90                                 N                    000000000000000000000009030906NPF003_D            G301_NPF003_D_46                                  S92                                      0004631742CD002               CD002_A             0000                          N                    000000000000000000000000031742FR002               FR002_A             0000                          N                    000000000000000000000000031742FR003               FR003_A             0000                          N                    000000000000000000000000031742FR004               FR004_A             0000                          N                    000000000000000000000000031742FR005               FR005_A             0000                          N                    000000000000000000000000031742FR006               FR006_A             0000                          N                    000000000000000000000000031742FR007               FR007_A             0000                          N                    000000000000000000000000031742IA004               IA004_R             R001                          N                    000000000000000000000102731742LD002               LD002_A             0000                          N                    000000000000000000000000031742D10210000           D10210000_A         0000                          N                    000000000000000000000000031742D10210600           D10210600_A         0000                          N                    000000000000000000000000031742D20210000           D20210000_A         0000                          N                    000000000000000000000000031742D30210000           D30210000_A         0000                          N                    000000000000000000000000031742P27000100           P27000100_A         0000                          N                    000000000000000000000000031742XZ021               XZ021_A             0000                          N                    000000000000000000000000031742B12000200           B12000200_A         0000                          N                    000000000000000000000000031742B22000200           B22000200_A         0000                          N                    000000000000000000000000031742LE0021201           LE0021201_A         0000                          N                    000000000000000000000000031742L21201300           L21201300_A         0000                          N                    000000000000000000000000031742NLD010              NLD010_A            0000                          N                    000000000000000000000000031742G20220L00           G20220L00_A         0000                          N                    000000000000000000000000030840BASE00              G300_BASE00                                       N                    000000000000000000000026130840NPF003              G300_NPF003_00                                    S91                                      0000030840NPF004              G300_NPF004_00                                    N                    000000000000000000000000030840P13000500           G300_P13000500_32                                 N                    000000000000000000000003230840PH0000043           G300_PH0000043_53   P4601                         N                    000000000000000000000005330840LC0027001           G300_LC0027001_23   P2401                         N                    000000000000000000000002330840NCBTM206A           G300_NCBTM206A_47   P4401                         N                    000000000000000000000004730840L9Z000006           G300_L9Z000006_29   P3402                         N                    000000000000000000000002930840L11210000           G300_L11210000_30                                 N                    000000000000000000000003030840U5Z000015           G300_U5Z000015_10                                 N                    000000000000000000000001030840CF1200610           G300_CF1200610_00   N4501                         N                    000000000000000000000000030840C1Z200031           G300_C1Z200031_77   P3501                         N                    000000000000000000000007730840CF0642229           G300_CF0642229_09                                 N                    000000000000000000000000930840L21210100           G300_L21210100_46   P4201                         N                    000000000000000000000004630840LC0000008           G300_LC0000008_00                                 N                    000000000000000000000000030840KCBC14063           G300_KCBC14063_00                                 N                    0000000000000000000000000";//2Byte이상의 문자 취
//		String planText = "";//2Byte이상의 문자 취
//		String testdata = "01234567890ABCDEFGHIJKLMNOPQRSTUVWXYZ";
////		for(int i=0;i<100;i++){
////			int div =i % 36;
////			char c = testdata.charAt(div);
////			planText += String.valueOf(c);
////			System.out.println("["+planText.getBytes().length+"]["+planText+"]");
////			String encryptText = Seed.encrypt(planText);
////			//System.out.println("["+encryptText.getBytes().length+"]["+encryptText+"]");
////			String decryptText = Seed.decrypt(encryptText);
////			System.out.println("["+decryptText.getBytes().length+"]["+decryptText+"]");
////
////			if (!planText.equals(decryptText)){
////				System.out.println("@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
////			}
////		}
//
//		for(int i=0;i<100;i++){
//			int div =i % 36;
//			char c = testdata.charAt(div);
//			planText += String.valueOf(c);
//			System.out.println("["+planText.getBytes().length+"]["+planText+"]");
//			String encryptText = Seed.encryptForLog(planText);
//			System.out.println("["+encryptText.getBytes().length+"]["+encryptText+"]");
//			String decryptText = Seed.decryptForLog(encryptText);
//			System.out.println("["+decryptText.getBytes().length+"]["+decryptText+"]");
//
//			if (!planText.equals(decryptText)){
//				System.out.println("@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
//			}
//		}
//
	}

	public static String encrypt(String planText) throws Exception {
		SeedCipher seed = new SeedCipher();

		String key = "ABCEaicd1234_+|>\n";// 16Byte Server Key
		// 1.값셋팅
		String text = planText;//2Byte이상의 문자 취

		// 2.암호화
		byte[] encryptSeedBytes = seed.encrypt(text, key.getBytes());

		char[] encryptSeedChars = Base64Coder.encode(encryptSeedBytes);
		String encryptText = new String(encryptSeedChars);

		return encryptText;
	}

	public static String decrypt(String encryptText) throws Exception {
		SeedCipher seed = new SeedCipher();

		String key = "ABCEaicd1234_+|>\n";// 16Byte Server Key

		// 3.복호화
		byte[] encryptBytes = Base64Coder.decode(encryptText);
		byte[] decryptSeedBytes = seed.decrypt(encryptBytes, key.getBytes());
		String decryptText = new String(decryptSeedBytes);

		// DeCrypt 확인
		return decryptText;
	}
	public static String encryptForLog(String planText) throws Exception {
		return encryptForLog( planText, Charset.defaultCharset());
	}
	public static String encryptForLog(String planText, Charset encode) throws Exception {
		SeedCipher seed = new SeedCipher();

		String key = "ABCEaicd1234_+|>\n";// 16Byte Server Key

		// 2.암호화
		byte[] encryptSeedBytes = seed.encryptForLog(planText.getBytes(encode), key.getBytes());

		char[] encryptSeedChars = Base64Coder.encode(encryptSeedBytes);
		return new String(encryptSeedChars);
	}

	public static String decryptForLog(String encryptText) throws Exception {
		return decryptForLog(encryptText, Charset.defaultCharset());
	}
	public static String decryptForLog(String encryptText, Charset encode) throws Exception {
		SeedCipher seed = new SeedCipher();

		String key = "ABCEaicd1234_+|>\n";// 16Byte Server Key

		// 3.복호화
		byte[] encryptBytes = Base64Coder.decode(encryptText);
		byte[] decryptSeedBytes = seed.decryptForLog(encryptBytes, key.getBytes());
		return new String(decryptSeedBytes,encode);

	}
}
