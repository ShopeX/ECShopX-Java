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
 * 仅 OpenAPI 文档；关键字回复列表行（恒 6 键）。rule_name=哈希字段名（空白回退 JSON rule_name）；
 * keywords_rule=元素对象数组（非 List/非对象元素 → 剔除，已证键 keyword/reply_mode）；
 * reply_content 经 MessageReplySettingContentService 转换：text/image 字符串；voice/news {content,media_id}（调微信素材）；其他类型（含写入侧允许的 card）→ []；
 * isopen/is_new **恒 false**。
 */
@Schema(name = "WechatKeywordReplyListRow")
public class WechatKeywordReplyListRowDoc {

	@Schema(description = "规则名（哈希字段名优先）", example = "欢迎规则")
	public String rule_name;

	@Schema(description = "关键字规则数组（元素透传，已证键 keyword/reply_mode）")
	public java.util.List<WechatKeywordReplyRuleItemDoc> keywords_rule;

	@Schema(description = "回复类型（写入允许 text/image/news/card）", example = "text")
	public String reply_type;

	@Schema(description = "回复内容（text/image 字符串；voice/news {content,media_id}；card 等其他 → []）", example = "回复：优惠活动进行中")
	public Object reply_content;

	@Schema(description = "是否开启（**恒 false**）", example = "false")
	public Boolean isopen;

	@Schema(description = "是否新规则（**恒 false**）", example = "false")
	public Boolean is_new;
}
