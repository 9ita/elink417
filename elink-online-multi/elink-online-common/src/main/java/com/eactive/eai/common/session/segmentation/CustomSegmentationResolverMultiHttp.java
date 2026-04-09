package com.eactive.eai.common.session.segmentation;

    public abstract class CustomSegmentationResolverMultiHttp extends CustomSegmentationResolver {
    protected final String url;

    protected CustomSegmentationResolverMultiHttp(String url) {
        this.url = url;
    }

}
