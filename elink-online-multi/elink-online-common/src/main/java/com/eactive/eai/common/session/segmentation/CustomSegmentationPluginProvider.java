package com.eactive.eai.common.session.segmentation;

import org.apache.ignite.IgniteCheckedException;
import org.apache.ignite.cluster.ClusterNode;
import org.apache.ignite.internal.IgniteEx;
import org.apache.ignite.internal.processors.segmentation.GridSegmentationProcessor;
import org.apache.ignite.plugin.*;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.UUID;

public class CustomSegmentationPluginProvider implements PluginProvider<PluginConfiguration> {

    private CustomSegmentationProcessorSupport plugin;
    private String className;

    public CustomSegmentationPluginProvider(String className) {
        this.className = className;
    }


    @Override
    public String name() {
        //the name of the plugin
        return className;
    }

    @Override
    public String version() {
        return "1.0";
    }

    @Override
    public String copyright() {
        return "eactive";
    }

    @Override
    public IgnitePlugin plugin() {
        return (IgnitePlugin)plugin;
    }


    @Override
    public void initExtensions(PluginContext ctx, ExtensionRegistry registry)
            throws IgniteCheckedException {
        IgniteEx ignite = (IgniteEx)ctx.grid();
//        plugin = new ElinkSegmentationProcessor(ignite.context());
        plugin = CustomSegmentationFactory.createSegmentationProcess(className,ignite.context());
    }

    @Override
    public <T> @Nullable T createComponent(PluginContext ctx, Class<T> cls) {
        // 요청된 클래스가 GridSegmentationProcessor인지 확인
        if (GridSegmentationProcessor.class.equals(cls)) {
            // 커스텀 GridSegmentationProcessor의 인스턴스를 반환하여 기본 구현을 대체합니다.
            IgniteEx ignite = (IgniteEx)ctx.grid();
//            return (T) new ElinkSegmentationProcessor(ignite.context());
            return (T) CustomSegmentationFactory.createSegmentationProcess(className,ignite.context());
        }
        return null; // 다른 컴포넌트는 기본 구현 사용
    }

    @Override
    public CachePluginProvider createCacheProvider(CachePluginContext ctx) {
        return null;
    }

    @Override
    public void start(PluginContext ctx) throws IgniteCheckedException {

    }

    @Override
    public void stop(boolean cancel) throws IgniteCheckedException {

    }

    @Override
    public void onIgniteStart() throws IgniteCheckedException {
        //start the plugin when Ignite is started
        plugin.start();
    }

    @Override
    public void onIgniteStop(boolean cancel) {
        //stop the plugin
        try {
            plugin.stop(false);
        } catch (IgniteCheckedException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public @Nullable Serializable provideDiscoveryData(UUID nodeId) {
        return null;
    }

    @Override
    public void receiveDiscoveryData(UUID nodeId, Serializable data) {

    }

    @Override
    public void validateNewNode(ClusterNode node) throws PluginValidationException {

    }
}
