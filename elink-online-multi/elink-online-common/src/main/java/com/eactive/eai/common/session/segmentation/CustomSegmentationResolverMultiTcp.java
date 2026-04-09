package com.eactive.eai.common.session.segmentation;

public abstract class CustomSegmentationResolverMultiTcp extends CustomSegmentationResolver {

    protected final String ip;
    protected final int port;

    protected CustomSegmentationResolverMultiTcp(String ip, int port) {
        this.ip = ip;
        this.port = port;
    }
}
