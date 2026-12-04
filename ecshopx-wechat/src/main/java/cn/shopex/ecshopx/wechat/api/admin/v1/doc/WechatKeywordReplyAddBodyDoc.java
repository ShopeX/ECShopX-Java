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
 * 仅 OpenAPI 文档；新增关键字回复请求体（@FlexibleBody(required=false) Map；body 键优先，否则 query/表单参数）。
 * rule_name：必填非空且非「0」（否则 422「请填写必填参数」）；同名已存在 → 422「当前规则已存在，请换一个规则名称」。
 * keywords_rule：**对象数组或 JSON 数组字符串**（null/空白/非法/非数组/元素非对象 → 422「请填写必填参数」）；
 * 元素 keyword PHP 真值才保留（无 keyword 元素剔除；全剔除 → 422「请填写关键字」）；保留元素 reply_mode 仅 equal/contain（否则 422「关键字匹配模式只支持equal或者contain」）。
 * reply_type：String 化后仅 text/image/news/card（否则「请填写必填参数」）；reply_content：String 化非空且非「0」。
 * 副作用：Redis HSET autoreply:{sha1(appid+keyword_autoreply_info)} 字段 rule_name（4 键 JSON）。
 */
@Schema(name = "WechatKeywordReplyAddBody")
public class WechatKeywordReplyAddBodyDoc {

	@Schema(description = "规则名（必填非空非「0」；重复 → 422「当前规则已存在，请换一个规则名称」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "欢迎规则")
	public String rule_name;

	@Schema(description = "关键字规则（对象数组或 JSON 数组字符串；元素 {keyword,reply_mode}；keyword PHP 真值才保留）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"keyword\":\"优惠\",\"reply_mode\":\"contain\"}]")
	public Object keywords_rule;

	@Schema(description = "回复类型（必填仅 text/image/news/card）", requiredMode = Schema.RequiredMode.REQUIRED, example = "text")
	public String reply_type;

	@Schema(description = "回复内容（必填 String 化非空非「0」；text 文本 / image、news 素材 media_id / card 卡券 id）", requiredMode = Schema.RequiredMode.REQUIRED, example = "回复：优惠活动进行中")
	public String reply_content;
}
