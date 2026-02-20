package com.eactive.eai.message;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageLayoutItem;
import com.eactive.eai.env.ElinkConfig;
import com.eactive.eai.message.manager.StandardMessageManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.lang.reflect.Constructor;

public class StandardItemFactory {
    private static String className  = null;

    static{
        if ( className == null ) {
            className = StandardMessageManager.getInstance().getDefaultStandardItem();
        }
    }

    public static StandardItem createStandardItem(Object... args){
        try {
            // 클래스 로드
            Class<?> clazz = Class.forName(className);

            // 모든 생성자 가져오기
            Constructor<?>[] constructors = clazz.getConstructors();

            for (Constructor<?> constructor : constructors) {
                Class<?>[] paramTypes = constructor.getParameterTypes();

                // 매개변수 개수 비교
                if (paramTypes.length == args.length) {
                    boolean match = true;

                    // 각 매개변수 타입과 전달된 값 비교
                    for (int i = 0; i < paramTypes.length; i++) {
                        if (args[i] == null) {
                            // null은 타입 검사를 건너뜀
                            continue;
                        }else {
                            Class paramClass = null;
                            if (args[i] instanceof Integer) {
                                paramClass = int.class;
                            } else {
                                paramClass = args[i].getClass();
                            }
                            if (!paramTypes[i].isAssignableFrom(paramClass)) {
                                match = false;
                                break;
                            }
                        }
                    }

                    // 적합한 생성자 발견 시 객체 생성
                    if (match) {
                        return (StandardItem) constructor.newInstance(args);
                    }
                }
            }
            throw new NoSuchMethodException("No matching constructor found");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
//    public static void main(String[] args) throws Exception{
//        createStandardItem("HEADER",1,3,1,1,0,1,"","","","표준전문헤더부");
//    }
//    //arg 11
//    public static StandardItem createStandardItem(String name, int level, int type, int size, int fieldType, int length,
//                                                  int dataType, String refPath, String refValue, String value, String desc){
//        Class<?>[] paramTypes = {String.class, int.class, int.class, int.class, int.class, int.class, int.class, String.class, String.class, String.class, String.class};
//        return createStandardItem(paramTypes,name, level, type, size, fieldType, length, dataType, refPath, refValue, value, desc);
//    }
//    //8
//    public static StandardItem createStandardItem(String name, int level, int type, int size, int length, int dataType, String value, String desc){
//        Class<?>[] paramTypes = {String.class, int.class, int.class, int.class, int.class, int.class, int.class, String.class, String.class, String.class, String.class};
//        return createStandardItem(paramTypes, name, level, type, size, 0, length, dataType, null, null, value, desc);
//    }
//    //7
//    public static StandardItem createStandardItem(String name, int level, int type, int size, int length, int dataType, String value){
//        Class<?>[] paramTypes = {String.class, int.class, int.class, int.class, int.class, int.class, int.class, String.class, String.class, String.class, String.class};
//        return createStandardItem(paramTypes, name, level, type, size, 0, length, dataType, null, null, value, null);
//    }
//    //7
//    public static StandardItem createStandardItem(String name, int level, int type, int length, int dataType, String value, String desc){
//        Class<?>[] paramTypes = {String.class, int.class, int.class, int.class, int.class, int.class, int.class, String.class, String.class, String.class, String.class};
//        return createStandardItem(paramTypes, name, level, type, 1, 0, length, dataType, null, null, value, desc);
//    }
//
//    //arg 6
//    public static StandardItem createStandardItem(String name, int level, int type, int length, int dataType, String value){
//        Class<?>[] paramTypes = {String.class, int.class, int.class, int.class, int.class, int.class, int.class, String.class, String.class, String.class, String.class};
//        return createStandardItem(paramTypes,name, level, type, 1, 0, length, dataType, null, null, value, null);
//    }
//    public static StandardItem createStandardItem(String[] values) throws Exception{
//        Class<?>[] paramTypes = {String[].class};
//        return createStandardItem(paramTypes,values);
//    }
//    public static StandardItem createStandardItem(StandardMessageLayoutItem entityItem) throws Exception{
//        Class<?>[] paramTypes = {StandardMessageLayoutItem.class};
//        return createStandardItem(paramTypes,entityItem);
//    }
//
//    private static StandardItem createStandardItem(Class<?>[] parameterTypes,Object... args){
//        try {
//            // 클래스 로드
//            Class<?> clazz = Class.forName(className);
//
//            // 적합한 생성자 가져오기
//            Constructor<?> constructor = clazz.getConstructor(parameterTypes);
//
//            // 생성자 호출로 객체 생성
//            return (StandardItem) constructor.newInstance(args);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        }
//    }
}
