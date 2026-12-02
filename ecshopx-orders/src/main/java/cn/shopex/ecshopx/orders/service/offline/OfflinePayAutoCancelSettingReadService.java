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

package cn.shopex.ecshopx.orders.service.offline;

import cn.shopex.ecshopx.payment.support.PaymentConfigJsonSupport;
import cn.shopex.ecshopx.payment.support.PaymentSettingRedisKeys;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/** 读取线下转账支付配置 Redis（{@code auto_cancel_time} 单位为小时）。 */
@Service
public class OfflinePayAutoCancelSettingReadService {

	private static final String DEFAULT_LANG = "zh-CN";

	private final StringRedisTemplate companysRedisTemplate;

	private final ObjectMapper objectMapper;

	public OfflinePayAutoCancelSettingReadService(
			@Qualifier("companysRedisTemplate") StringRedisTemplate companysRedisTemplate,
			ObjectMapper objectMapper) {
		this.companysRedisTemplate = companysRedisTemplate;
		this.objectMapper = objectMapper;
	}

	public Map<String, Object> readSetting(long companyId) {
		return readSetting(companyId, DEFAULT_LANG);
	}

	public Map<String, Object> readSetting(long companyId, String lang) {
		String raw =
				companysRedisTemplate
						.opsForValue()
						.get(PaymentSettingRedisKeys.offlinePaySettingKey(companyId, lang));
		Map<String, Object> parsed = PaymentConfigJsonSupport.parseObjectMap(objectMapper, raw);
		return parsed == null ? Collections.emptyMap() : parsed;
	}
}