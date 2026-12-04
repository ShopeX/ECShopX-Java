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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；隐私指引设置 owner_setting 对象形态（也可为等价 JSON 字符串；空白 → 空对象提交微信）。
 * store_expire_timestamp：falsy（缺席/null/false/0/空串）→ 原样提交；整数>0 → 秒级时间戳原样；字符串 → yyyy-MM-dd（系统时区当日零点秒）/ ISO Instant / 正整数串；
 * 整数≤0 → 422「store_expire_timestamp 无效」；小数/true/数组/对象/无法解析串 → 422「store_expire_timestamp 格式无效」。
 * 其余键微信定义，原样透传给微信 OPEN_SET_PRIVACY_SETTING。
 */
@Schema(name = "WechatWxaPrivacySetOwnerSetting")
public class WechatWxaPrivacySetOwnerSettingDoc {

	@Schema(description = "存储期限（yyyy-MM-dd / ISO Instant / 正整数秒；falsy 原样；非法 → 422）", example = "2026-12-31")
	public Object store_expire_timestamp;
}
