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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信模版详情 DB 命中行（恒 9 键，键序 company_id/sms_type/tmpl_type/content/is_open/tmpl_name/send_time_desc/created/sign）。
 * 类型证据 SmsTemplate 域。is_open 为 DB 字符串原样（可能 true/false/其他历史值）。
 */
@Schema(name = "PromotionsSmsTemplateDetailRow")
public class PromotionsSmsTemplateDetailRowDoc {

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "短信类型（notice/fan-out 等，DB 原样）", example = "notice")
	public String sms_type;

	@Schema(description = "模板分类（trade/vcode/promotions/registration/member 等）", example = "trade")
	public String tmpl_type;

	@Schema(description = "模板内容（{{中文标签}} 占位）", example = "您于{{支付时间}}成功支付{{支付金额}}元。")
	public String content;

	@Schema(description = "开关（**DB 字符串原样**：true/false/其他历史值）", example = "true")
	public String is_open;

	@Schema(description = "模板名", example = "trade_pay_success")
	public String tmpl_name;

	@Schema(description = "发送时机描述（DB JSON 解析对象；空白/非法 → null；键见 PromotionsSmsTemplateDetailSendTimeDesc）")
	public PromotionsSmsTemplateDetailSendTimeDescDoc send_time_desc;

	@Schema(description = "创建时间（Unix 秒，可 null）", example = "1764806400")
	public Integer created;

	@Schema(description = "短信签名（sms_idiograph.idiograph；未设置 → null）", example = "示例商城")
	public String sign;
}
