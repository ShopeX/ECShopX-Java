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

package cn.shopex.ecshopx.wechat.api.open.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；微信开放平台事件推送 XML（`@RequestBody String`，控制器自行解析）。
 *
 * <p>**只处理明文 XML**：含 {@code <Encrypt>} 且无 MsgType 的加密报文 → **直接返回 success 且不处理**
 * （加密模式未实现）。解析失败同样返回 success。
 *
 * <p>**字段取值支持多种标签拼写**（取首个非空）：
 * audit_id/AuditId、status/Status、reason/Reason、is_upgrade/IsUpgrade、poiid/PoiId/poi_id。
 *
 * <p>**只有 MsgType=event 才会分发**；其余 MsgType 一律 success 忽略。
 */
@Schema(
		name = "WechatOpenCallbackEventXml",
		description = "微信事件推送 XML 元素（明文；加密报文被忽略）")
public class WechatOpenCallbackEventXmlDoc {

	@Schema(description = "消息类型（**只有 event 会被处理**，大小写不敏感）", example = "event")
	public String MsgType;

	@Schema(
			description = "事件名（大小写不敏感）",
			example = "subscribe",
			allowableValues = {
				"subscribe", "unsubscribe", "add_store_audit_info", "modify_store_audit_info"
			})
	public String Event;

	@Schema(description = "发送方 openid（关注/取关事件的 openId 来源）", example = "oUpF8uMuAJO_M2pxb1Q9zNjWeS6o")
	public String FromUserName;

	@Schema(description = "门店审核单 ID（别名 AuditId）", example = "123456")
	public String audit_id;

	@Schema(description = "审核状态（别名 Status；**空串在投递时转为 null**）", example = "2")
	public String status;

	@Schema(description = "审核原因（别名 Reason）", example = "资质不清晰")
	public String reason;

	@Schema(description = "是否升级（别名 IsUpgrade；**空串投递时转 null**；仅 add_store_audit_info 使用）", example = "0")
	public String is_upgrade;

	@Schema(description = "门店 poiid（别名 PoiId / poi_id；仅 add_store_audit_info 使用）", example = "poi-001")
	public String poiid;

	@Schema(
			description = "加密串（**存在且无 MsgType 时整个报文被忽略**；存在时改用 msg_signature 四参数验签）",
			example = "encrypted-base64")
	public String Encrypt;
}