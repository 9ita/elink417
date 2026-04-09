package com.eactive.eai.common.session.segmentation;

import com.eactive.eai.common.property.PropManager;
import com.eactive.eai.common.session.SessionManager;
import com.eactive.eai.common.util.Logger;
import org.apache.ignite.internal.GridKernalContext;
import org.apache.ignite.plugin.segmentation.SegmentationResolver;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

public class CustomSegmentationFactory {
    static Logger logger = Logger.getLogger(Logger.LOGGER_DEFAULT);

    public static CustomSegmentationPluginProvider createSegmentationPluginProvider(){
        PropManager pManager = PropManager.getInstance();
        String className = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, "custom_segmentation_processor", "com.eactive.eai.common.session.segmatation.DefaultSegmentationProcessor");
        CustomSegmentationPluginProvider provider = new CustomSegmentationPluginProvider(className);
        return provider;
    }

    public static CustomSegmentationProcessorSupport createSegmentationProcess(String clasName, GridKernalContext ctx)  {
        CustomSegmentationProcessorSupport segmenationProcessor = null;
        try {
            Class cl = Class.forName(clasName);
            Constructor constructor = cl.getConstructor(GridKernalContext.class);
            segmenationProcessor = (CustomSegmentationProcessorSupport)constructor.newInstance(ctx);
        } catch(Exception e) {
            throw new RuntimeException("Cannot create a Segmantation Processor. - "+ clasName);
        }
        return segmenationProcessor;
    }

    public static List<SegmentationResolver> createSegementationResolver(){
        PropManager pManager = PropManager.getInstance();
        String customSegmentationResolver = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, SessionManager.CUSTOM_SEGMENTATION_RESOLVER, "");
        String[] customSegmentationResolvers = customSegmentationResolver.split(",");
        List<SegmentationResolver> segmentationResolvers = new ArrayList<SegmentationResolver>();
        for (String resolver : customSegmentationResolvers) {
            CustomSegmentationResolver segmentationResolver = null;
            try {
                Class cl = Class.forName(resolver);

                if(CustomSegmentationResolverMultiHttp.class.isAssignableFrom(cl)){
                    String url = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, "custom_segmentation_http", "");
                    String[] urls = url.split(",");
                    for (String u : urls) {
                        Constructor constructor = cl.getConstructor(String.class);
                        segmentationResolver = (CustomSegmentationResolver) constructor.newInstance(u);
                        segmentationResolvers.add(segmentationResolver);
                    }
                }else if (CustomSegmentationResolverMultiTcp.class.isAssignableFrom(cl)){
                    String url = pManager.getProperty(SessionManager.SESSION_MANAGER_GROUPNAME, "custom_segmentation_tcp", "");
                    String[] ipports = url.split(",");
                    for(String ipport : ipports){
                        String[] datas = ipport.split(":");
                        String ip = datas[0];
                        int port = 0;
                        port = Integer.parseInt(datas[1]);
                        Constructor constructor = cl.getConstructor(String.class,int.class);
                        segmentationResolver = (CustomSegmentationResolver) constructor.newInstance(ip,port);
                        segmentationResolvers.add(segmentationResolver);
                    }
                }else{
                    segmentationResolver = (CustomSegmentationResolver) cl.newInstance();
                    segmentationResolvers.add(segmentationResolver);
                }

            } catch (Exception e) {
                logger.error("Cannot create a segmentation resolver. - " + resolver,e);
            }
        }
        return segmentationResolvers;

    }

}
