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

package cn.shopex.ecshopx.thirdparty.api.thirdapi.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；达摩消息订阅回调请求体（{@code @FlexibleBody(required=false) Map}）。
 *
 * <p>**合并规则**：JSON Content-Type 下 **body 覆盖同名 query/form**；非 JSON 只用 body
 * （body 为空时回落参数表）。**路径 companyId 是租户权威来源**，body 内同名字段会被覆盖。
 *
 * <p>**topic 解析顺序**：topic → Topic → msg_type → MsgType（取首个非 null，trim）。
 * **event 解析顺序**：event → Event → msg_event → MsgEvent → msg_Event。
 *
 * <p>**归一化**：三个 sync_card_template_* 大小写不敏感；
 * **topic=card + event=cardTemplateModify/cardTemplateDelete** 会被归一为对应 sync_* 主题；
 * **topic=card + event=cardTemplateCreate 不在归一化范围**，会走 noop。
 *
 * <p>**内层卡字段提取顺序**：content（Map 或 JSON 字符串）→ postdata（Map）→
 * 「合并结果中剔除信封键后的其余键」。content 为非法 JSON 字符串 → 嵌入 422。
 */
@Schema(
		name = "ThirdPartyDmMessageNotifyBody",
		description = "达摩消息回调信封（topic/event + content/postdata；卡字段也可平铺）")
public class ThirdPartyDmMessageNotifyBodyDoc {

	@Schema(
			description = "消息主题（**解析优先级最高**；非卡模板同步主题 → data 仅 {status:true,noop:true}）",
			example = "sync_card_template_create",
			allowableValues = {
				"sync_card_template_create", "sync_card_template_modify", "sync_card_template_delete", "card"
			})
	public String topic;

	@Schema(description = "主题别名（topic 为 null 时使用）", example = "sync_card_template_modify")
	public String Topic;

	@Schema(description = "主题别名（topic/Topic 均为 null 时使用）", example = "sync_card_template_create")
	public String msg_type;

	@Schema(description = "主题别名（最后回落）", example = "sync_card_template_delete")
	public String MsgType;

	@Schema(
			description = "事件名（**topic=card 时用于归一化**：cardTemplateModify / cardTemplateDelete）",
			example = "cardTemplateModify",
			allowableValues = {"cardTemplateModify", "cardTemplateDelete"})
	public String event;

	@Schema(description = "事件别名（event 为 null 时使用）", example = "cardTemplateDelete")
	public String Event;

	@Schema(description = "事件别名", example = "cardTemplateModify")
	public String msg_event;

	@Schema(description = "事件别名", example = "cardTemplateModify")
	public String MsgEvent;

	@Schema(description = "事件别名（最后回落）", example = "cardTemplateModify")
	public String msg_Event;

	@Schema(
			description = "内层卡数据（**对象或 JSON 字符串**；非法 JSON 字符串 → 嵌入 422"
					+ "「content is not valid JSON object: ...」）",
			example = "{\"card_id\":88,\"title\":\"门店满减券\",\"coupon_type\":\"cash\"}")
	public Object content;

	@Schema(description = "内层卡数据备选（**仅当 content 缺失/为空时使用，且必须是对象**）", example = "{\"card_id\":88}")
	public Map<String, Object> postdata;

	@Schema(
			description = "授权方 appid（**优先于 Authorizer-Appid 头**；缺失回落头，再缺为空串）",
			example = "wx1234567890abcdef")
	public String authorizer_appid;

	@Schema(description = "签名（**当前仅作为信封键被剔除，服务侧签名校验为占位实现，不实际校验**）", example = "sig-001")
	public String sign;

	@Schema(description = "微信式签名（信封键，当前不校验）", example = "msg-sig-001")
	public String msg_signature;

	@Schema(description = "时间戳（信封键，当前不校验）", example = "1765123200")
	public String timestamp;

	@Schema(description = "随机串（信封键，当前不校验）", example = "nonce-001")
	public String nonce;

	@Schema(description = "消息 ID（信封键，透传但不参与卡字段）", example = "msg-001")
	public String msg_id;
}