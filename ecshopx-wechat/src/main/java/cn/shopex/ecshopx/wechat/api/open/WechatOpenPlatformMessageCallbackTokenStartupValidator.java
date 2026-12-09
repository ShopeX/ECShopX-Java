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

package cn.shopex.ecshopx.wechat.api.open;

import java.util.Arrays;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * ECX-11665：生产 profile 下开放平台消息回调 token 必须配置，否则拒绝启动。
 */
@Component
public class WechatOpenPlatformMessageCallbackTokenStartupValidator implements ApplicationRunner {

	private final Environment environment;
	private final String callbackVerifyToken;

	public WechatOpenPlatformMessageCallbackTokenStartupValidator(
			Environment environment,
			@Value("${ecshopx.wechat.open-platform-message.callback-token:}") String callbackVerifyToken) {
		this.environment = environment;
		this.callbackVerifyToken = callbackVerifyToken == null ? "" : callbackVerifyToken.trim();
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!isProductionProfile()) {
			return;
		}
		if (!StringUtils.hasText(callbackVerifyToken)) {
			throw new IllegalStateException(
					"ecshopx.wechat.open-platform-message.callback-token must be set in production");
		}
	}

	boolean isProductionProfile() {
		return Arrays.stream(environment.getActiveProfiles())
				.map(p -> p == null ? "" : p.trim().toLowerCase(Locale.ROOT))
				.anyMatch(p -> "prod".equals(p) || "production".equals(p));
	}
}
