package com.eactive.eai.common.session.segmentation;

import org.apache.ignite.IgniteCheckedException;
import org.apache.ignite.internal.GridKernalContext;
import org.apache.ignite.plugin.segmentation.SegmentationResolver;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class DefaultSegmentationProcessor extends CustomSegmentationProcessorSupport {
    private ExecutorService executor = null;
    private LinkedBlockingQueue<Runnable> runnerQueue = null;

    public DefaultSegmentationProcessor(GridKernalContext ctx) {
        super(ctx);
        if(!ctx.config().isAllSegmentationResolversPassRequired()){
            int totalResolvers = ctx.config().getSegmentationResolvers().length;
            runnerQueue = new LinkedBlockingQueue<Runnable>(totalResolvers);
            executor = new ThreadPoolExecutor(totalResolvers,totalResolvers,10000L,TimeUnit.MILLISECONDS,runnerQueue);
        }
    }
    @Override
    public boolean isValidSegment() {
        SegmentationResolver[] resolvers = ctx.config().getSegmentationResolvers();
        int totalResolvers = resolvers.length;

        if (ctx.config().isAllSegmentationResolversPassRequired()){
            int successCount = 0;
            //순차처리
            for (SegmentationResolver r : resolvers) {
                boolean isValid = false;
                try {
                    if (r.isValidSegment()) {
                        successCount++;
                        isValid = true;
                    }
                } catch (IgniteCheckedException e) {
                    //throw new RuntimeException(e);
                }
                if (!isValid) {
                    return false; // 하나라도 실패하면 바로 세그먼트 실패 처리
                }
            }
        }else{
            //멀티처리
            CountDownLatch latch = new CountDownLatch(totalResolvers);
            AtomicInteger successCount = new AtomicInteger();
            for (SegmentationResolver r : resolvers) {
                executor.submit(() ->{
                    try {
                        if (r.isValidSegment()) {
                            successCount.getAndIncrement();
                        }
                    } catch (IgniteCheckedException e) {
                        //throw new RuntimeException(e);
                    } finally {
                        latch.countDown();
                    }
                });
            }

            try {
                boolean await = latch.await(15, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                return false;
            }
            if (!ctx.config().isAllSegmentationResolversPassRequired()) {
                int requiredSuccess = (totalResolvers / 2) + 1; // 과반수 (Majority Rule)
                return successCount.get() >= requiredSuccess;
            }
        }
        return true;
    }
}
