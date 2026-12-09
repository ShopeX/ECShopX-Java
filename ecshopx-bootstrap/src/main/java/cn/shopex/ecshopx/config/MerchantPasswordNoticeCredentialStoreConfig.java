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

import cn.shopex.ecshopx.common.dispatch.MerchantPasswordNoticeCredentialStore;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class MerchantPasswordNoticeCredentialStoreConfig {

	@Bean
	public MerchantPasswordNoticeCredentialStore merchantPasswordNoticeCredentialStore(
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate redis,
			@Value("${merchant.password-notice.credential-ttl:PT10M}") Duration ttl) {
		return new RedisMerchantPasswordNoticeCredentialStore(redis, ttl);
	}
}
