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
public class UgcWxContentTextCheckService {

	private static final Logger log = LoggerFactory.getLogger(UgcWxContentTextCheckService.class);

	private final UgcWxContentCheckAccessTokenService accessTokenService;
	private final ObjectMapper objectMapper;
	private final RestTemplate restTemplate = new RestTemplate();

	public UgcWxContentTextCheckService(
			UgcWxContentCheckAccessTokenService accessTokenService, ObjectMapper objectMapper) {
		this.accessTokenService = accessTokenService;
		this.objectMapper = objectMapper;
	}

	/**
	 * Text security check outcome for downstream logic: {@code 0} pending or needs review,
	 * {@code 1} pass, {@code 4} risky or violation.
	 */
	public int checkTextStatus(long companyId, String text, String openId) {
		String enableRaw = accessTokenService.resolveSetting(companyId, "contentCheck_enable");
		if (!UgcWxContentCheckAccessTokenService.isFeatureEnabled(enableRaw)) {
			return 0;
		}
		try {
			String accessToken = accessTokenService.getAccessToken(companyId);
			if (!StringUtils.hasText(accessToken)) {
				log.debug("msgCheck-文本审查结果-access_token获取失败");
				return 0;
			}
			String baseUrl = accessTokenService.resolveSetting(companyId, "contentCheck_url").trim();
			if (!StringUtils.hasText(baseUrl)) {
				log.debug("msgCheck-文本审查结果-contentCheck_url 为空");
				return 0;
			}
			baseUrl = UgcWxContentCheckBaseUriGuard.normalizeAndRequire(baseUrl);
			String url = baseUrl + "/wxa/msg_sec_check?access_token=" + accessToken;

			Map<String, Object> body = new HashMap<>();
			body.put("openid", openId == null ? "" : openId);
			body.put("scene", 2);
			body.put("version", 2);
			body.put("content", text == null ? "" : text);
			String json = objectMapper.writeValueAsString(body);
			log.debug("msgCheck-文本审查: open_id:{} 提交字节长度:{}", openId, json.getBytes(StandardCharsets.UTF_8).length);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			String res = restTemplate.postForObject(url, new HttpEntity<>(json, headers), String.class);
			JsonNode root = objectMapper.readTree(res != null ? res : "{}");
			String suggest;
			if (root.path("errcode").asInt(-1) == 0 && root.has("result")) {
				suggest = root.path("result").path("suggest").asText("review");
			} else {
				log.debug("msgCheck-文本审查结果-接口返回失败: {}", res);
				suggest = "review";
			}
			if ("pass".equals(suggest)) {
				return 1;
			}
			if ("risky".equals(suggest)) {
				return 4;
			}
			return 0;
		} catch (Exception e) {
			log.debug("msgCheck-文本审查结果-报错了{}", e.getMessage());
			return 0;
		}
	}
}
