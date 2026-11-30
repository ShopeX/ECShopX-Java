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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发票选项显示状态查询成功信封，对应
 * {@code ApiResult.ok(InvoiceSettingRedisService.getInvoiceSetting(companyId))}：
 * Redis InvoiceSetting:{companyId} 非空 JSON 对象透传；无值/非对象/空对象/读取或解析异常一律 data=[]。
 * 固定键归纳自写入方：本控制器 POST 整 map 透传（invoice_status 触发写）；
 * orders {@code OrderInvoiceSettingService.RULE_KEY_ORDER} 11 键白名单写入同一 Redis key。
 */
@Schema(name = "CompanysInvoiceSettingGetSuccessEnvelope")
public class CompanysInvoiceSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发票选项（11 键上限透传；未设置/异常时整个 data 为 []）")
	public CompanysInvoiceSettingGetDataDoc data;

	/** 字段证据：{@code OrderInvoiceSettingService.RULE_KEY_ORDER}（写入同一 Redis key 的 11 键白名单）与各 validateField 枚举。 */
	@Schema(name = "CompanysInvoiceSettingGetData")
	public static class CompanysInvoiceSettingGetDataDoc {

		@Schema(description = "是否启用开票功能（写入枚举 \"1\"/\"0\"；本控制器 POST 以其非 null 判定写分支）", example = "1")
		public Object invoice_status;

		@Schema(description = "开票维度（item 按商品 / order 按订单，忽略大小写写入）", example = "order")
		public Object invoice_limit;

		@Schema(description = "开票渠道（offline 线下 / online 线上）", example = "online")
		public Object invoice_method;

		@Schema(description = "运费是否开票（\"1\"/\"2\"）", example = "1")
		public Object freight_invoice;

		@Schema(description = "运费开票行名称（可空，缺省展示「运费」）", nullable = true, example = "运费")
		public Object freight_name;

		@Schema(description = "开票申请方式（1/2）", example = "1")
		public Object apply_type;

		@Schema(description = "可开票期限（天；写入侧归一为非负整数）", example = "30")
		public Object invoice_open_term;

		@Schema(description = "专用发票展示（1/2）", example = "1")
		public Object special_invoice;

		@Schema(description = "申请开票节点（1/2）", example = "1")
		public Object apply_node;

		@Schema(description = "开票方类型（1/2）", example = "1")
		public Object invoice_seller_type;

		@Schema(description = "运费税率（0..100 数值）", example = "6")
		public Object freight_tax_rate;
	}
}