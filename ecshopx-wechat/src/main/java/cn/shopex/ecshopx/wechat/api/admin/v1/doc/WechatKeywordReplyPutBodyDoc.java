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
 * 仅 OpenAPI 文档；更新关键字回复请求体（@FlexibleBody(required=false) Map；body 键优先，否则 query/表单参数）。4 键同新增，差异：
 * rule_name **须已存在**（null/哈希无此字段 → 422「当前更新的规则不存在」，先于其他校验）；其余校验同新增（keywords_rule 数组/JSON 串、reply_type 枚举、reply_content 非空、keyword 真值过滤、reply_mode equal/contain）。
 * 副作用：Redis HSET 覆盖字段 rule_name（4 键 JSON）。
 */
@Schema(name = "WechatKeywordReplyPutBody")
public class WechatKeywordReplyPutBodyDoc {

	@Schema(description = "规则名（**须已存在**；null/不存在 → 422「当前更新的规则不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "欢迎规则")
	public String rule_name;

	@Schema(description = "关键字规则（对象数组或 JSON 数组字符串；元素 {keyword,reply_mode}；keyword PHP 真值才保留）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"keyword\":\"优惠\",\"reply_mode\":\"equal\"}]")
	public Object keywords_rule;

	@Schema(description = "回复类型（必填仅 text/image/news/card）", requiredMode = Schema.RequiredMode.REQUIRED, example = "text")
	public String reply_type;

	@Schema(description = "回复内容（必填 String 化非空非「0」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "回复：优惠活动升级")
	public String reply_content;
}
