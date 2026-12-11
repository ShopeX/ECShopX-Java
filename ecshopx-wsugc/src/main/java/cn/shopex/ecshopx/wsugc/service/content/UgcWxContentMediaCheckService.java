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

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Service
public class UgcWxContentMediaCheckService {

	private static final Logger log = LoggerFactory.getLogger(UgcWxContentMediaCheckService.class);

	private final UgcWxContentCheckAccessTokenService accessTokenService;
	private final ObjectMapper objectMapper;
	private final RestTemplate restTemplate = new RestTemplate();

	public UgcWxContentMediaCheckService(
			UgcWxContentCheckAccessTokenService accessTokenService, ObjectMapper objectMapper) {
		this.accessTokenService = accessTokenService;
		this.objectMapper = objectMapper;
	}

	public String checkMediaAsyncTraceId(long companyId, String mediaFullUrl, String openId) {
		String enableRaw = accessTokenService.resolveSetting(companyId, "contentCheck_enable");
		if (!UgcWxContentCheckAccessTokenService.isFeatureEnabled(enableRaw)) {
			return "";
		}
		try {
			String accessToken = accessTokenService.getAccessToken(companyId);
			if (!StringUtils.hasText(accessToken)) {
				log.debug("mediaCheck-async-access_token 获取失败");
				return "";
			}
			String baseUrl = accessTokenService.resolveSetting(companyId, "contentCheck_url").trim();
			if (!StringUtils.hasText(baseUrl)) {
				log.debug("mediaCheck-async-contentCheck_url 为空");
				return "";
			}
			baseUrl = UgcWxContentCheckBaseUriGuard.normalizeAndRequire(baseUrl);
			String url = baseUrl + "/wxa/media_check_async?access_token=" + accessToken;

			Map<String, Object> body = new HashMap<>();
			body.put("openid", openId == null ? "" : openId);
			body.put("scene", 2);
			body.put("version", 2);
			body.put("media_url", mediaFullUrl == null ? "" : mediaFullUrl);
			body.put("media_type", "1");
			String json = objectMapper.writeValueAsString(body);
			log.debug(
					"mediaCheck-async: open_id:{} urlLen:{}",
					openId,
					json.getBytes(StandardCharsets.UTF_8).length);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			String res = restTemplate.postForObject(url, new HttpEntity<>(json, headers), String.class);
			JsonNode root = objectMapper.readTree(res != null ? res : "{}");
			if (root.path("errcode").asInt(-1) == 0 && root.hasNonNull("trace_id")) {
				return root.get("trace_id").asText("");
			}
			log.debug("mediaCheck-async-接口返回失败: {}", res);
			return "";
		} catch (Exception e) {
			log.debug("mediaCheck-async-异常: {}", e.getMessage());
			return "";
		}
	}
}
