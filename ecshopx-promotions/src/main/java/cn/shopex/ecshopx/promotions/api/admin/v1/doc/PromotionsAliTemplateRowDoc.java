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
import java.util.List;

/**
 * 仅 OpenAPI 文档；阿里小程序通知模版行（AliTemplateListService.getAliTemplateList:50-65，**恒 10 键**）。
 * 静态场景元数据 AliTemplateSceneDefinitions（8 场景）+ Redis 开通态（template_id/send_time）。
 */
@Schema(name = "PromotionsAliTemplateRow", description = "通知模版行（恒 10 键）")
public class PromotionsAliTemplateRowDoc {

	@Schema(description = "已开通的模版 ID（Redis；未开通空串）", example = "")
	public String template_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "通知渠道（恒 alipay）", example = "alipay")
	public String notice_type;

	@Schema(description = "模版分类（会员提醒 / 交易提醒）", example = "交易提醒")
	public String tmpl_type;

	@Schema(description = "模版标题（静态场景定义）", example = "订单支付成功通知")
	public String title;

	@Schema(description = "场景键（=list 对象键名）", example = "paymentSucc")
	public String scenes_name;

	@Schema(description = "场景说明（静态）", example = "订单支付成功通知")
	public String scene_desc;

	@Schema(description = "模版字段定义数组（元素恒 3 键 column/title/keyword）")
	public List<PromotionsAliTemplateContentLineDoc> content;

	@Schema(description = "是否已开通（template_id 非空白 → true）", example = "false")
	public Boolean is_open;

	@Schema(description = "发送时机说明（多数场景仅 title；payOrdersRemind 为 title/time_list/value/end_title 4 键，Redis send_time>0 覆盖 value）")
	public PromotionsAliTemplateSendTimeDescDoc send_time_desc;

	@Schema(name = "PromotionsAliTemplateContentLine", description = "模版字段定义（恒 3 键）")
	public static class PromotionsAliTemplateContentLineDoc {

		@Schema(description = "字段键（如 order_id/pay_money/item_name）", example = "order_id")
		public String column;

		@Schema(description = "字段显示名", example = "订单号")
		public String title;

		@Schema(description = "字段类型（character_string/amount/thing/date）", example = "character_string")
		public String keyword;
	}

	@Schema(name = "PromotionsAliTemplateSendTimeDesc")
	public static class PromotionsAliTemplateSendTimeDescDoc {

		@Schema(description = "触发时机说明（恒在）", example = "订单支付后触发")
		public String title;

		@Schema(description = "【仅 payOrdersRemind】可选延迟分钟列表", example = "[5,10,15,20,30,60,120,180]")
		public List<Integer> time_list;

		@Schema(description = "【仅 payOrdersRemind】当前延迟分钟（缺省 10；Redis send_time>0 时覆盖）", example = "10")
		public Integer value;

		@Schema(description = "【仅 payOrdersRemind】计时起点说明", example = "未付款触发")
		public String end_title;
	}
}