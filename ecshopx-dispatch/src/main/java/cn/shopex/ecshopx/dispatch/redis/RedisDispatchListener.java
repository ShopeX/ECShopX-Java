/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.dispatch.redis;

import cn.shopex.ecshopx.dispatch.DispatchConsumeOutcome;
import cn.shopex.ecshopx.dispatch.DispatchConsumerRuntime;
import cn.shopex.ecshopx.dispatch.DispatchMessage;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RedisDispatchListener {

    private final StringRedisTemplate redis;
    private final RedisDispatchMessageCodec codec;
    private final DispatchConsumerRuntime runtime;
    private final RedisDispatchDriver driver;
    private final String readyQueuePrefix;
    private final int slowQueueBatchSize;

    @Autowired
    public RedisDispatchListener(
            @Qualifier("dispatchBusStringRedisTemplate") StringRedisTemplate redis,
            RedisDispatchMessageCodec codec,
            DispatchConsumerRuntime runtime,
            RedisDispatchDriver driver,
            @Value("${dispatch.redis.slow.batch-size:20}") int slowQueueBatchSize) {
        this(redis, codec, runtime, driver, "dispatch:", slowQueueBatchSize);
    }

    public RedisDispatchListener(
            StringRedisTemplate redis,
            RedisDispatchMessageCodec codec,
            DispatchConsumerRuntime runtime,
            RedisDispatchDriver driver,
            String readyQueuePrefix) {
        this(redis, codec, runtime, driver, readyQueuePrefix, 20);
    }

    public RedisDispatchListener(
            StringRedisTemplate redis,
            RedisDispatchMessageCodec codec,
            DispatchConsumerRuntime runtime,
            RedisDispatchDriver driver,
            String readyQueuePrefix,
            int slowQueueBatchSize) {
        this.redis = redis;
        this.codec = codec;
        this.runtime = runtime;
        this.driver = driver;
        this.readyQueuePrefix = readyQueuePrefix;
        this.slowQueueBatchSize = slowQueueBatchSize;
    }

    @Scheduled(fixedDelayString = "${dispatch.redis.poll-delay-ms:1000}")
    public void poll() {
        deliverOnce(readyQueuePrefix + "default");
        for (int i = 0; i < slowQueueBatchSize; i++) {
            if (!deliverOnce(readyQueuePrefix + "slow")) {
                break;
            }
        }
        for (int i = 0; i < slowQueueBatchSize; i++) {
            if (!deliverOnce(readyQueuePrefix + "sms")) {
                break;
            }
        }
    }

    private boolean deliverOnce(String queueKey) {
        String payload = redis.opsForList().leftPop(queueKey);
        if (payload == null) {
            return false;
        }
        DispatchMessage message = codec.decode(payload);
        int attempt = message.attempt();
        DispatchConsumeOutcome outcome = runtime.consume(message, attempt);
        if (outcome == DispatchConsumeOutcome.RETRY) {
            Duration nextDelay =
                    message.retryPolicy() == null ? null : message.retryPolicy().nextDelay();
            driver.retry(message.withAttempt(attempt + 1).withDelay(nextDelay));
        } else if (outcome == DispatchConsumeOutcome.FAIL) {
            driver.fail(message);
        }
        return true;
    }
}
