package com.eactive.eai.transformer;


import org.springframework.context.support.ClassPathXmlApplicationContext;


public class Main {
    @SuppressWarnings("resource")
	static public void main(String[] args) throws Exception {
        new ClassPathXmlApplicationContext(
        	new String[] {
            	"com/eactive/eai/transformer/springconfig-jetty6.xml",
        		"com/eactive/eai/transformer/springconfig-transformer.xml",
        	});
    }
}
