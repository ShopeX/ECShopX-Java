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
 * 仅 OpenAPI 文档；短信模版详情内置默认行（DB 查无但注册表命中，恒 7 键；**无 company_id/created**）。
 * is_open 为注册表 Boolean 元数据（与 DB 行字符串形态不同）。均查无时 data 仅此形态去掉模板键 → {sign}。
 */
@Schema(name = "PromotionsSmsTemplateDetailDefaultRow")
public class PromotionsSmsTemplateDetailDefaultRowDoc {

	@Schema(description = "默认模板内容", example = "您于{{支付时间}}成功支付{{支付金额}}元。")
	public String content;

	@Schema(description = "模板分类", example = "trade")
	public String tmpl_type;

	@Schema(description = "短信类型", example = "notice")
	public String sms_type;

	@Schema(description = "模板名", example = "trade_pay_success")
	public String tmpl_name;

	@Schema(description = "发送时机描述（注册表 Map：tmpl_title/title[/variables]）")
	public PromotionsSmsTemplateDetailSendTimeDescDoc send_time_desc;

	@Schema(description = "默认开关（**Boolean**，注册表元数据；插入 DB 时以请求为准）", example = "false")
	public Boolean is_open;

	@Schema(description = "短信签名（sms_idiograph.idiograph；未设置 → null）", example = "示例商城")
	public String sign;
}
