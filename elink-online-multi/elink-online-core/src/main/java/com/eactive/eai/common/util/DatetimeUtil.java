package com.eactive.eai.common.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalField;
import java.time.temporal.WeekFields;
import java.util.Date;
import java.util.Locale;


/**
 * 1. 기능 : Date, Time 관련 Utility Method 정의
 * 2. 처리 개요 :
 *
 * 3. 주의사항
 *
 * @author  :
 * @version : v 1.0.0
 * @see :
 * @since   :
 */
public final class DatetimeUtil {


	private static final DateTimeFormatter	SDF_YYMMDDHHMMSS                   = DateTimeFormatter.ofPattern( "yyMMddHHmmss");
//	private static final DateTimeFormatter	SDF_YYYY                           = DateTimeFormatter.ofPattern( "yyyy");
//	private static final DateTimeFormatter	SDF_YYYYMM                         = DateTimeFormatter.ofPattern( "yyyyMM");
	private static final DateTimeFormatter	SDF_YYYYMMDD                       = DateTimeFormatter.ofPattern( "yyyyMMdd");
//	private static final DateTimeFormatter	SDF_YYYYMMDD_DASH                  = DateTimeFormatter.ofPattern( "yyyy-MM-dd");
//	private static final DateTimeFormatter	SDF_YYYYMMDD_SLASH                 = DateTimeFormatter.ofPattern( "yyyy/MM/dd");
//	private static final DateTimeFormatter	SDF_YYYYMMDD_DOT                   = DateTimeFormatter.ofPattern( "yyyy.MM.dd");
//	private static final DateTimeFormatter	SDF_YYYYMMDDHHMM                   = DateTimeFormatter.ofPattern( "yyyyMMddHHmm");
	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMSS                 = DateTimeFormatter.ofPattern( "yyyyMMddHHmmss");
//	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMM_DASH_DOT         = DateTimeFormatter.ofPattern( "yyyy-MM-dd hh:mm a");
//	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMSS_NO_MARK         = DateTimeFormatter.ofPattern( "yyyyMMddHHmmss");
//	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMSSM_DASH_DOT       = DateTimeFormatter.ofPattern( "yyyy-MM-dd hh:mm:ss a");
	private static final DateTimeFormatter	SDF_YYYYMMDDHHMMSSM_DASH           = DateTimeFormatter.ofPattern( "yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter  SDF_YYYYMMDDHHMMSSMS_NO_MARK       = DateTimeFormatter.ofPattern( "yyyyMMddHHmmssSSS" );
    private static final DateTimeFormatter  SDF_HHMMSS_NO_MARK                 = DateTimeFormatter.ofPattern( "HHmmss" );
//    private static final DateTimeFormatter  SDF_HHMMSSMS_CEMI_COL              = DateTimeFormatter.ofPattern( "HH:mm:ss.SSS" );
    private static final DateTimeFormatter  SDF_YYYYMMDDHHMMSSMS_DASH_CEMI_COL = DateTimeFormatter.ofPattern( "yyyy-MM-dd HH:mm:ss.SSS" );
    private static final DateTimeFormatter  SDF_YYYYMMDDHHMMSSSS_NO_MARK       = DateTimeFormatter.ofPattern( "yyyyMMddHHmmssSSS" );
    private static final DateTimeFormatter  SDF_HHMMSSSS_NO_MARK               = DateTimeFormatter.ofPattern( "HHmmssSSS" );




    /**
     * Private 생성자
     * Instance를 생성하지 못함
     */
    private DatetimeUtil()
    {

    }
	private static ZonedDateTime get(){
		return ZonedDateTime.now();
	}

	private static ZonedDateTime get(long time){
		Instant instant = Instant.ofEpochMilli(time);
    	return ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
	}
	private static ZonedDateTime get(Date date){
		return ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
	}
	/**
	* 1. 기능 : 현재시간을 yyyyMMddHHmmssSS 형태로 변환
	* 2. 처리 개요 :
	*    - currentmilisec 를 입력받아 yyyyMMddHHmmssSS 형태로 변환한다.
	* 3. 주의사항
	*
	* @param    timeLong 현재시간 Long
	* @return String
	* @exception
	**/

    public static String getCurrentTime(long timeLong)
    {
        return SDF_YYYYMMDDHHMMSSMS_NO_MARK.format(get(timeLong));
    }


	/**
	* 1. 기능 : 현재시간 스트링을 YYYYMMDDHHMMSSsss 형식으로 1/1000초까지 얻을 수 있는 Method
	* 2. 처리 개요 :
	*    - 현재시간을 yyyyMMddHHmmssSS 형태로 변환한다.
	* 3. 주의사항
	*
	* @return  1/1000까지 표시한 현재 시간 스트링(예: 20040920162110999)
	* @exception
	**/

    public static java.lang.String getCurrentTimeMillis() { //  1/1000 sec.
        return (SDF_YYYYMMDDHHMMSSMS_NO_MARK).format(get());
    }


	/**
	* 1. 기능 : 현재날짜 스트링을 YYYYMMDD 형식으로 얻는 Method
	* 2. 처리 개요 :
	*    - 현재시간을 yyyyMMddHHmmssSS 형태로 변환한다.
	* 3. 주의사항
	*
	* @return 년월만 표시한 현재 날짜 스트링(예: 20040920)
	* @exception
	**/
    public static java.lang.String getCurrentDate() {
        return (SDF_YYYYMMDD).format(get());
    }

	/**
	* 1. 기능 : 현재시간을 시분초 형식의 스트링으로 얻는 Method
	* 2. 처리 개요 :
	*    - 현재시간을 yyyyMMddHHmmssSS 형태로 변환한다.
	* 3. 주의사항
	*
	* @return 시분초만 표시한 현재 시간 스트링(예: 162027)
	* @exception
	**/
    public static java.lang.String getCurrentTime() {
        return (SDF_HHMMSS_NO_MARK).format(get());
    }

	/**
	* 1. 기능 : 현재 날짜시간 스트링을 년월일시분초로 가져오는 Method
	* 2. 처리 개요 :
	*    - 현재 날짜시간 스트링을 년월일시분초로 가져오는 Method
	* 3. 주의사항
	*
	*	@return 년월일시분초 시간 스트링(예: 20040921194425)
	* @exception
	**/
    public static java.lang.String getCurrentDateTime() {
        return (SDF_YYYYMMDDHHMMSS).format(get());
    }

	/**
	* 1. 기능 : 형식화된 Date 문자열 리턴하는 메서드
	* 2. 처리 개요 :
	*    - format은 "YYYYMMDD" 등 자바에서 지원하는 date format을 사용.format의 길이만큼 잘라서 리턴함.
	* 3. 주의사항
	*
	* @param format "YYYY-MM-DD HH:mm:ss.SSS", SSS는 밀리세컨드 단위
    * @param day 변환 대상 일자
    * @return 형식화된 date 문자열
	* @exception
	**/
    public static String getFormattedDate( String format, java.util.Date day )
    {
        if ( day == null || format == null )
            return "";
        DateTimeFormatter formatter  = DateTimeFormatter.ofPattern(format);

        String result = formatter.format(get(day));
        if ( result.length() > format.length() )
            result = result.substring( 0, format.length() );
        return  result;
    }
    public static String getFormattedDate( String format )
    {
    	if ( format == null )
    		return "";
    	DateTimeFormatter formatter  = DateTimeFormatter.ofPattern(format);

    	String result = formatter.format(get());
    	if ( result.length() > format.length() )
    		result = result.substring( 0, format.length() );
    	return  result;
    }

	/**
	* 1. 기능 : 현재 요일을 숫자로 리턴하는 Method
	* 2. 처리 개요 :
	*    - 현재 요일을 숫자로 리턴하는 Method
	* 3. 주의사항
	*    Calander dayofweek
	*    일(1),월(2),화(3),수(4),목(5),금(6),토(7)
	*
	*
	* @return 현재 요일 숫자
	* @exception
	**/
    public static int getDayOfWeekNum() {
    	TemporalField filedISO = WeekFields.of(Locale.KOREA).dayOfWeek();
    	return get().getDayOfWeek().get(filedISO);
    }
    public static int getDayOfWeekNumYesterday() {
    	TemporalField filedISO = WeekFields.of(Locale.KOREA).dayOfWeek();
    	return get().minusDays(1).getDayOfWeek().get(filedISO);
    }

	/**
	* 1. 기능 : 현재 요일을 숫자로 리턴하는 Method
	* 2. 처리 개요 :
	*    - 현재 요일을 숫자로 리턴하는 Method
	* 3. 주의사항
	*
	* @return 현재 요일 숫자
	* @exception
	**/
    public static int getDayOfWeekNum(long time) {
    	ZonedDateTime zdt =  get(time);
    	TemporalField filedISO = WeekFields.of(Locale.KOREA).dayOfWeek();
    	return zdt.getDayOfWeek().get(filedISO);
    }

	public static String getCurrentTime12()
    {
		return SDF_YYMMDDHHMMSS.format(get());
    }

    public static String getDate8()
    {
    	return SDF_YYYYMMDD.format(get());
    }

	public static String getTime6()
    {
		return SDF_HHMMSS_NO_MARK.format(get());
    }
	public static String getTime8()
	{
		return SDF_HHMMSSSS_NO_MARK.format(get()).substring(0,8);
	}
    public static String getDate(int ai_day) {
    	return SDF_YYYYMMDD.format(get().plusDays(ai_day));
    }
    public static String getTimeStampString() {
    	return SDF_YYYYMMDDHHMMSSM_DASH.format(get());
    }
	public static boolean isDateValue(String srcValue) {
		try {
			SDF_YYYYMMDD.parse(srcValue);
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	public static boolean isTimeValue(String srcValue) {
		try {
			SDF_HHMMSS_NO_MARK.parse(srcValue);
		} catch (Exception e) {
			return false;
		}
		return true;
	}

	public static long getLongTime(String yyyyMMddHHmmssSSS){
		LocalDateTime zdt = LocalDateTime.parse(yyyyMMddHHmmssSSS, SDF_YYYYMMDDHHMMSSMS_NO_MARK);
		return zdt.toInstant(OffsetDateTime.now().getOffset()).toEpochMilli();
	}
	public static long getLongTimeFormat(String format, String dateString ){
		LocalDateTime zdt = LocalDateTime.parse(dateString, DateTimeFormatter.ofPattern( format));
		return zdt.toInstant(OffsetDateTime.now().getOffset()).toEpochMilli();
	}
//    private static long getTimeMiliDiff(String inptMsgWritYms, long logTime) {
//
//		long milisecsDiff = 0;
//		String dateStr = "";
//
//		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
//
//		try {
//			if(inptMsgWritYms!= null && inptMsgWritYms.length() >= 17) {
//				dateStr = inptMsgWritYms.substring(0,17);
//			}
//			else {
//				return 0;
//			}
//
//    		LocalDateTime zdt = LocalDateTime.parse(dateStr,fmt);
//    		long time = zdt.toInstant(OffsetDateTime.now().getOffset()).toEpochMilli();
//
//			milisecsDiff = (logTime - time);
//		}
//		catch(Exception e) {
//			return 0;
//		}
//
//		return milisecsDiff;
//	}
	public static String getDate(String startDate, int days) throws Exception {

		DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
		ZonedDateTime zdt = LocalDate.parse(startDate, fmt).plusDays(days).atStartOfDay(ZoneId.systemDefault());
		return fmt.format(zdt);
	}

	public static String getCurrentTimeDash(long timeLong){
		Instant instant = Instant.ofEpochMilli(timeLong);
    	ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
		return SDF_YYYYMMDDHHMMSSM_DASH.format(zdt);
	}

	public static String getCurrentTimeMs(long timeLong){
		Instant instant = Instant.ofEpochMilli(timeLong);
    	ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
		return SDF_YYYYMMDDHHMMSSMS_DASH_CEMI_COL.format(zdt);
	}

	public static String getCurrentTimeMsNoMark(long timeLong){
		Instant instant = Instant.ofEpochMilli(timeLong);
		ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, ZoneId.systemDefault());
		return SDF_YYYYMMDDHHMMSSSS_NO_MARK.format(zdt);
	}

	//	   public static void main(String args[]) throws Exception {
//	   test(String args[]);
//}

//private static void test(String args[]) throws Exception {
//
//
//    	System.out.println("getCurrentTime = "      + getCurrentTime(new Date().getTime()));
//    	System.out.println("getCurrentTimeMillis = "+ getCurrentTimeMillis());
//    	System.out.println("getCurrentDate = "      + getCurrentDate());
//    	System.out.println("getCurrentTime = "      + getCurrentTime());
//    	System.out.println("getCurrentDateTime = "  + getCurrentDateTime());
//    	System.out.println("getDayOfWeekNum = "     + getDayOfWeekNum());
//    	System.out.println("getDayOfWeekNum = "     + getDayOfWeekNum(new Date().getTime()));
//    	System.out.println("getFormattedDate = "    + getFormattedDate("yyyyMMddHHmmssSSS",new Date()));
//
////    	System.out.println("일="+getDayOfWeekNum("yyyyMMdd","20190602"));
////    	System.out.println("월="+getDayOfWeekNum("yyyyMMdd","20190603"));
////    	System.out.println("화="+getDayOfWeekNum("yyyyMMdd","20190604"));
////    	System.out.println("수="+getDayOfWeekNum("yyyyMMdd","20190605"));
////    	System.out.println("목="+getDayOfWeekNum("yyyyMMdd","20190606"));
////    	System.out.println("금="+getDayOfWeekNum("yyyyMMdd","20190607"));
////    	System.out.println("토="+getDayOfWeekNum("yyyyMMdd","20190608"));
//
//
//
//
//		System.out.println(getCurrentTime12());
//		System.out.println(getDate8());
//		System.out.println(getTime6());
//		System.out.println(getDate(1));
//		System.out.println(getTimeStampString());
//		System.out.println("isDateValue = " + isDateValue("20190602"));
//		System.out.println("isDateValue = " + isDateValue("20191302"));
//		System.out.println("isTimeValue = " + isTimeValue("121230"));
//		System.out.println("isTimeValue = " + isTimeValue("126130"));
//
//		Date date = new Date();
//		System.out.println("getLongTime="+getLongTime(getFormattedDate("yyyyMMddHHmmssSSS",date)));
//		System.out.println("getLongTime="+date.getTime());
//
//		System.out.println(getFormattedDate("yyyyMMdd",date));
//		System.out.println(getFormattedDate("HHmmss",date));
//    }

}