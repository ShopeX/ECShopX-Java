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

package cn.shopex.ecshopx.wsugc.service.content;

import cn.shopex.ecshopx.wsugc.domain.Setting;
import cn.shopex.ecshopx.wsugc.mapper.SettingMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

/**
 * ECX-11669：UGC 内容安全共用微信 access_token 获取；日志仅记录安全字段，不含 secret / token / 完整带凭据 URL。
 */
@Service
public class UgcWxContentCheckAccessTokenService {

	private static final Logger log = LoggerFactory.getLogger(UgcWxContentCheckAccessTokenService.class);

	private final SettingMapper settingMapper;
	private final StringRedisTemplate redis;
	private final ObjectMapper objectMapper;
	private final RestTemplate restTemplate;

	@Autowired
	public UgcWxContentCheckAccessTokenService(
			SettingMapper settingMapper,
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate redis,
			ObjectMapper objectMapper) {
		this(settingMapper, redis, objectMapper, new RestTemplate());
	}

	UgcWxContentCheckAccessTokenService(
			SettingMapper settingMapper,
			StringRedisTemplate redis,
			ObjectMapper objectMapper,
			RestTemplate restTemplate) {
		this.settingMapper = settingMapper;
		this.redis = redis;
		this.objectMapper = objectMapper;
		this.restTemplate = restTemplate;
	}

	public String getAccessToken(long companyId) {
		String cachedToken = resolveSetting(companyId, "wx.access_token");
		String expRaw = resolveSetting(companyId, "wx.expires_time");
		long now = System.currentTimeMillis() / 1000L;
		long exp = 0L;
		if (StringUtils.hasText(expRaw)) {
			try {
				exp = Long.parseLong(expRaw.trim());
			} catch (NumberFormatException ignored) {
				exp = 0L;
			}
		}
		if (StringUtils.hasText(cachedToken) && exp > now) {
			return cachedToken.trim();
		}

		String appid = resolveSetting(companyId, "contentCheck_appid").trim();
		String secret = resolveSetting(companyId, "contentCheck_appsecret").trim();
		String baseUrl = resolveSetting(companyId, "contentCheck_url").trim();
		if (!StringUtils.hasText(appid) || !StringUtils.hasText(secret) || !StringUtils.hasText(baseUrl)) {
			return "";
		}
		baseUrl = UgcWxContentCheckBaseUriGuard.normalizeAndRequire(baseUrl);
		String tokenUrl =
				baseUrl + "/cgi-bin/token?grant_type=client_credential&appid=" + appid + "&secret=" + secret;
		log.debug(
				"contentCheck-token request companyId={} target={}/cgi-bin/token appid={}",
				companyId,
				baseUrl,
				appid);
		try {
			String res = restTemplate.getForObject(tokenUrl, String.class);
			JsonNode root = objectMapper.readTree(res != null ? res : "{}");
			if (!root.has("access_token")) {
				int errcode = root.path("errcode").asInt(-1);
				log.debug("contentCheck-token missing access_token companyId={} errcode={}", companyId, errcode);
				return "";
			}
			String token = root.get("access_token").asText("");
			int expiresIn = root.path("expires_in").asInt(0);
			long expiresAt = expiresIn > 0 ? now + expiresIn - 60 : now;
			redis.opsForHash().put("ugc_setting:" + companyId, "wx.access_token", token);
			redis.opsForHash().put("ugc_setting:" + companyId, "wx.expires_time", String.valueOf(expiresAt));
			log.debug("contentCheck-token ok companyId={} expiresIn={}", companyId, expiresIn);
			return token;
		} catch (Exception e) {
			log.debug("contentCheck-token request failed companyId={} message={}", companyId, e.getMessage());
			return "";
		}
	}

	public String resolveSetting(long companyId, String keyname) {
		String redisKey = "ugc_setting:" + companyId;
		Object h = redis.opsForHash().get(redisKey, keyname);
		if (h != null) {
			String s = String.valueOf(h);
			if (isFeatureEnabled(s)) {
				return s;
			}
		}
		Setting row =
				settingMapper.selectOne(
						new LambdaQueryWrapper<Setting>()
								.eq(Setting::getCompanyId, companyId)
								.eq(Setting::getKeyname, keyname)
								.last("LIMIT 1"));
		return row != null && row.getValue() != null ? row.getValue() : "";
	}

	public static boolean isFeatureEnabled(String raw) {
		if (raw == null) {
			return false;
		}
		String t = raw.trim();
		if (t.isEmpty()) {
			return false;
		}
		if ("0".equals(t)) {
			return false;
		}
		return !"false".equalsIgnoreCase(t);
	}
}
