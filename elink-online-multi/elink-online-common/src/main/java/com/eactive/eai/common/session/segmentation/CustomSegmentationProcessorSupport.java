package com.eactive.eai.common.session.segmentation;

import org.apache.ignite.internal.GridKernalContext;
import org.apache.ignite.internal.processors.GridProcessorAdapter;
import org.apache.ignite.internal.processors.segmentation.GridSegmentationProcessor;
import org.apache.ignite.plugin.IgnitePlugin;

public abstract class CustomSegmentationProcessorSupport extends GridProcessorAdapter implements GridSegmentationProcessor , IgnitePlugin {
    public CustomSegmentationProcessorSupport(GridKernalContext ctx) {
        super(ctx);
    }
    @Override
    public abstract boolean isValidSegment() ;
}
