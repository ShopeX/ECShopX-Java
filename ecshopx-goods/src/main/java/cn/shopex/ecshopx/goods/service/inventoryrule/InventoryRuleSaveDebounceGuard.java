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

package cn.shopex.ecshopx.goods.service.inventoryrule;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/** 覆盖规则保存防抖：同公司短窗口内相同 payload 拒绝重复提交。 */
@Component
public class InventoryRuleSaveDebounceGuard {

	private static final String KEY_PREFIX = "ecshopx:inventory_rule:override:save:";

	private static final Duration DEBOUNCE_TTL = Duration.ofSeconds(3);

	private final StringRedisTemplate redisTemplate;

	private final MessageSource messageSource;

	public InventoryRuleSaveDebounceGuard(
			@Qualifier("sharedStringRedisTemplate") StringRedisTemplate redisTemplate,
			MessageSource messageSource) {
		this.redisTemplate = redisTemplate;
		this.messageSource = messageSource;
	}

	public void assertDebounced(long companyId, Long ruleId, Map<String, Object> body) {
		String fingerprint = fingerprint(body);
		String key = KEY_PREFIX + companyId + ":" + (ruleId != null ? ruleId : "new") + ":" + fingerprint;
		Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, "1", DEBOUNCE_TTL);
		if (Boolean.FALSE.equals(acquired)) {
			Locale locale = LocaleContextHolder.getLocale();
			throw new BadRequestException(
					InventoryRuleErrorMessages.message(
							messageSource, InventoryRuleErrorCodes.SAVE_DEBOUNCED, locale));
		}
	}

	private static String fingerprint(Map<String, Object> body) {
		List<String> parts = new ArrayList<>();
		parts.add("d:" + sortedLongs(body.get("distributor_ids")));
		parts.add("g:" + sortedLongs(body.get("goods_ids")));
		parts.add("n:" + norm(body.get("name")));
		parts.add("a:" + norm(body.get("is_all_items")));
		parts.add("os:" + norm(body.get("online_store_enabled")));
		parts.add("ow:" + norm(body.get("online_warehouse_enabled")));
		parts.add("op:" + norm(body.get("online_priority")));
		parts.add("fw:" + norm(body.get("offline_warehouse_enabled")));
		parts.add("cv:" + norm(body.get("config_version")));
		parts.add("rid:" + norm(body.get("rule_id")));
		return sha256(String.join("|", parts));
	}

	private static String sortedLongs(Object raw) {
		TreeSet<Long> ids = new TreeSet<>();
		if (raw instanceof List<?> list) {
			for (Object v : list) {
				Long id = positiveLong(v);
				if (id != null) {
					ids.add(id);
				}
			}
		}
		StringBuilder sb = new StringBuilder();
		for (Long id : ids) {
			if (!sb.isEmpty()) {
				sb.append(',');
			}
			sb.append(id);
		}
		return sb.toString();
	}

	private static String norm(Object raw) {
		return raw == null ? "" : raw.toString().trim();
	}

	private static Long positiveLong(Object raw) {
		if (raw instanceof Number n) {
			long v = n.longValue();
			return v > 0 ? v : null;
		}
		if (raw == null) {
			return null;
		}
		try {
			long v = Long.parseLong(raw.toString().trim());
			return v > 0 ? v : null;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private static String sha256(String input) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(digest);
		} catch (Exception e) {
			return Integer.toHexString(input.hashCode());
		}
	}
}