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

package cn.shopex.ecshopx.config;

import cn.shopex.ecshopx.dispatch.outbox.DispatchOutboxRelay;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DispatchOutboxRelayScheduler {

    private final DispatchOutboxRelay relay;

    public DispatchOutboxRelayScheduler(DispatchOutboxRelay relay) {
        this.relay = relay;
    }

    @Scheduled(fixedDelayString = "${dispatch.outbox.poll-delay-ms:1000}")
    public void poll() {
        relay.poll();
    }
}
