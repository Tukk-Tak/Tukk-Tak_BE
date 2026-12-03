package com.ohgiraffer.tukk_tak.tukk_tak.global.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor(
            @Value("${app.async.core-pool-size}") int corePoolSize,
            @Value("${app.async.max-pool-size}") int maxPoolSize,
            @Value("${app.async.queue-capacity}") int queueCapacity,
            @Value("${app.async.thread-name-prefix}") String threadNamePrefix
    ) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix(threadNamePrefix);
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        return executor;
    }

    // 댓글 SSE 전송 전용 - 오래 걸리는 AI 작업 뒤에 밀리지 않게 분리
    @Bean(name = "commentSseExecutor")
    public Executor commentSseExecutor(
            @Value("${app.async.comment-sse.pool-size}") int poolSize,
            @Value("${app.async.comment-sse.queue-capacity}") int queueCapacity
    ) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(poolSize);
        executor.setMaxPoolSize(poolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("comment-sse-");
        // 대기열이 가득 차면 신호는 버림 - 댓글은 저장돼 있어 다음 조회 때 반영됨
        executor.setRejectedExecutionHandler((task, pool) ->
                log.warn("댓글 SSE 대기열이 가득 차 신호를 버렸어요."));
        return executor;
    }
}
