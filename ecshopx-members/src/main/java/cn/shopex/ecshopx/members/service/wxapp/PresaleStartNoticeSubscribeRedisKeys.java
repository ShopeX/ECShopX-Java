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

package cn.shopex.ecshopx.members.service.wxapp;

/**
 * Redis hash keys for presale-start subscribe UI state (ECX-11314).
 *
 * <p>Must stay aligned with {@code WxappPresaleStartNoticeSubscribeService} and send-side appid
 * lookup in {@code PresaleStartNoticeWxaTemplateOrchestrator}.
 */
public final class PresaleStartNoticeSubscribeRedisKeys {

	private static final String REDIS_KEY_PREFIX = "presaleStartNoticeSub";

	public static final String SUB_TYPE = "presale";

	private PresaleStartNoticeSubscribeRedisKeys() {}

	public static String hashKey(String source, long companyId, long goodsId) {
		return hashKey(source, companyId, String.valueOf(goodsId));
	}

	public static String hashKey(String source, long companyId, String goodsIdRaw) {
		String cid = String.valueOf(companyId);
		String gid = goodsIdRaw == null ? "" : goodsIdRaw;
		String src = source == null ? "" : source.trim();
		if ("wechat".equals(src)) {
			return REDIS_KEY_PREFIX + ":" + cid + ":" + gid;
		}
		return REDIS_KEY_PREFIX + ":" + src + ":" + cid + ":" + gid;
	}
}
