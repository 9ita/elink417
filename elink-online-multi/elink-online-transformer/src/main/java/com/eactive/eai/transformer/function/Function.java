package com.eactive.eai.transformer.function;


public interface Function {
    public static final int TYPE_BUILTIN = 2300;
    public static final int TYPE_PRIMITIVE = 2301;
    public static final int TYPE_GENERIC = 2302;
    public static final int TYPE_CONVERT = 2303;
    public static final int TYPE_USERDEFINED = 2304;

    public Object execute(Object[] parameters) throws ExecutionException;
}
