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
 * 仅 OpenAPI 文档；小程序通知模版行（buildListRowFromEntity 恒 13 键；**新建行多 scene_desc → 14 键**）。
 * 类型证据 WxaNoticeTemplate 域。content 解析数组（非法 → []）；send_time_desc 解析对象（非法 → {}）；
 * is_open Boolean；created Long（null → 0）；template_id null → 空串。
 */
@Schema(name = "PromotionsWxaNoticeTemplateRow")
public class PromotionsWxaNoticeTemplateRowDoc {

	@Schema(description = "记录 ID", example = "1")
	public Long id;

	@Schema(description = "小程序模板名（yykweishop 等）", example = "yykweishop")
	public String template_name;

	@Schema(description = "微信模板库编号（场景定义 id，如 1648）", example = "1648")
	public String wxa_template_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "通知类型（wxa）", example = "wxa")
	public String notice_type;

	@Schema(description = "分类（会员提醒/交易提醒 等）", example = "交易提醒")
	public String tmpl_type;

	@Schema(description = "已开通的微信模板 ID（Redis wxopen_template_library 命中；未开通 → 空串）", example = "")
	public String template_id;

	@Schema(description = "场景标题", example = "订单支付成功通知")
	public String title;

	@Schema(description = "场景名（list 的键）", example = "paymentSucc")
	public String scenes_name;

	@Schema(description = "字段定义数组（DB JSON 解析；非法 → []）")
	public java.util.List<PromotionsWxaNoticeTemplateContentItemDoc> content;

	@Schema(description = "是否开通", example = "false")
	public Boolean is_open;

	@Schema(description = "发送时机描述对象（DB JSON 解析；非法 → {}）")
	public PromotionsWxaNoticeTemplateSendTimeDescDoc send_time_desc;

	@Schema(description = "创建时间（Unix 秒；null → 0）", example = "1764892800")
	public Long created;

	@Schema(description = "【条件键：本次请求新建的行】场景描述（DB 已有行无此键）", example = "订单支付成功通知")
	public String scene_desc;
}
