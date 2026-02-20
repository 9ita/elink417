package com.eactive.eai.common.util; 

import java.beans.PropertyDescriptor;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.lang.reflect.Method;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.io.input.ClassLoaderObjectInputStream;

import com.eactive.eai.common.errorcode.ErrorCodeHandler;
import com.eactive.eai.common.exception.ExceptionUtil;

/** 
 * 1. 기능 : Object를 처리하는 Utility Class
 * 2. 처리 개요 : 
 * *     - 
 * 3. 주의사항 
 *
 * @author  : 
 * @version : v 1.0.0
 * @see : org.apache.commons.beanutils.BeanUtils
 * @since   : 
 *  : 
 */
public class ObjectUtil 
{ 
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);
    
    /** 
     * 1. 기능 : Object를 Copy하는 Method 
     * 2. 처리 개요 : 
     *     - Object를 Copy하는 Method 
     * 3. 주의사항 
     *
     * @param input Object
     * @return Object
     * @exception
     **/
    public static Object deepCopy(Object input) throws IOException {
        byte[] buff = marshall(input);
        return unmarshall(buff);
    }
    
    /** 
     * 1. 기능 : Object를 byte[]로 marshall 
     * 2. 처리 개요 : 
     *     - Object를 byte[]로 marshall 
     * 3. 주의사항 
     *
     * @param input Object
     * @return byte[]
     * @exception
     **/
    public static byte[] marshall(Object input) throws IOException {
        if(! (input instanceof Serializable) ) {
            //throw new IOException("ObjectUtil] Marshall Error. Invalid Object Type. - "+input);   
            throw new IOException("RECEAICUL010");
        }
        
        ByteArrayOutputStream bos = null;
        ObjectOutputStream oos = null;
        try {
            bos = new ByteArrayOutputStream();
            oos = new ObjectOutputStream(bos);
            oos.writeObject((Serializable)input);
            return bos.toByteArray();
        } catch(IOException e) {
            //throw new IOException("ObjectUtil] Marshall Error. - "+e.getMessage());
            //throw new IOException("RECEAICUL011");
            throw new IOException(ExceptionUtil.getErrorCode(e,"RECEAICUL011"));
        } finally {
            try { if(oos!=null) oos.close(); } catch(Exception e) {}
            try { if(bos!=null) bos.close(); } catch(Exception e) {}
        }
    }
    
/** 
     * 1. 기능 : byte[]를 Object로 unmarshall 
     * 2. 처리 개요 : 
     *     - byte[]를 Object로 unmarshall 
     * 3. 주의사항 
     *
     * @param input byte[]
     * @return Object
     * @exception
     **/
    public static Object unmarshall(byte[] input) throws IOException {
        ByteArrayInputStream bis = null;
        ObjectInputStream ois = null;
        try {
            bis = new ByteArrayInputStream(input);            
            /* 20210727
             * ObjectInputStream의 기본 class loader는 Spring Loaded의 classloader에서 로딩한 클래스 목록이 없어 다음과 같은 오류 발생
             * java.lang.ClassNotFoundException: com.eactive.eai.common.message.ServiceMessage
             * Windows일 경우에만 ClassLoaderObjectInputStream 사용하도록 함
             * TODO isWindows의 경우 로컬 개발이라는 명확한 설정인자가 될 수 없음
             * 추후 로컬 개발이라는 명확한 인자로 변경 요망(tomcat으로 변경)
             */
//            if (Env.isWindows()){
            if (ContainerUtil.get() == ContainerUtil.TOMCAT){
            	ois = new ClassLoaderObjectInputStream(ObjectUtil.class.getClassLoader(), bis);
            }else{
            	ois = new ObjectInputStream(bis);
            }
            return ois.readObject();
        } catch(Exception e) {
            //throw new IOException("ObjectUtil] Unmarshall Error. - "+e.getMessage());
            //throw new IOException("RECEAICUL012");
        	logger.error("unmarshall error", e);
//        	e.printStackTrace();
            throw new IOException(ExceptionUtil.getErrorCode(e,"RECEAICUL012"));
        } finally {
            try { if(ois!=null) ois.close(); } catch(Exception e) {}
            try { if(bis!=null) bis.close(); } catch(Exception e) {}
        }   
    }
    
    /** 
     * 1. 기능 : ValueObject형태의 Object의 어트리뷰트(변수)의 값을 추출 
     * 2. 처리 개요 : 
     *     - ValueObject형태의 Object의 어트리뷰트(변수)의 값을 추출
     * 3. 주의사항 
     *
     * @param valueObject
     * @param varName 변수명
     * @return Object
     * @exception
     **/
    public static Object getProperty(Object valueObject, String varName) {
        try {
            return BeanUtils.getProperty(valueObject, varName);
        } catch(Exception e) {
            String msg = ErrorCodeHandler.getMessage("RWCEAICUL013", new String[]{varName, e.getMessage()});
            if (logger.isWarn()) logger.warn(ExceptionUtil.make("RWCEAICUL013", msg));
            return null;
        }
    }
} 
