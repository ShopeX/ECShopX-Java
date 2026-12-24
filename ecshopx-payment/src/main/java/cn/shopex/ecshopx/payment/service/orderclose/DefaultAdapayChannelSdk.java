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

package cn.shopex.ecshopx.payment.service.orderclose;

import com.huifu.adapay.Adapay;
import com.huifu.adapay.model.MerConfig;
import com.huifu.adapay.model.Payment;
import java.util.Map;
import org.springframework.util.StringUtils;

final class DefaultAdapayChannelSdk implements AdapayChannelSdk {

	@Override
	public void configure(Map<String, Object> cfg, String merKey, boolean prodMode) throws Exception {
		String liveKey = str(cfg.get("live_api_key"));
		String testKey = str(cfg.get("test_api_key"));
		String rsaPrivate = str(cfg.get("rsa_private_key"));
		if (!StringUtils.hasText(rsaPrivate) || (!StringUtils.hasText(liveKey) && !StringUtils.hasText(testKey))) {
			throw new IllegalStateException("missing adapay config");
		}
		Adapay.prodMode = prodMode;
		MerConfig mc = new MerConfig();
		mc.setApiKey(prodMode ? firstNonBlank(liveKey, testKey) : firstNonBlank(testKey, liveKey));
		mc.setApiMockKey(testKey);
		mc.setRSAPrivateKey(rsaPrivate);
		Adapay.addMerConfig(mc, merKey);
	}

	@Override
	public Map<String, Object> query(String paymentId, String merKey) throws Exception {
		return Payment.query(paymentId, merKey);
	}

	@Override
	public Map<String, Object> close(Map<String, Object> closeParams, String merKey) throws Exception {
		return Payment.close(closeParams, merKey);
	}

	@Override
	public Map<String, Object> queryList(Map<String, Object> queryParams, String merKey) throws Exception {
		return Payment.queryList(queryParams, merKey);
	}

	private static String str(Object o) {
		return o == null ? "" : o.toString().trim();
	}

	private static String firstNonBlank(String a, String b) {
		if (StringUtils.hasText(a)) {
			return a;
		}
		return b == null ? "" : b;
	}
}
