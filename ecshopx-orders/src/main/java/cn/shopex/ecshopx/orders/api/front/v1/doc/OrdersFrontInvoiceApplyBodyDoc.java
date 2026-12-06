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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 申请发票请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：UserInvoiceController.createInvoice → UserInvoiceCreateService.createInvoice / validateRequest →
 * UserInvoiceCreateTxService.createInvoiceOrder / createUserInvoice / buildInvoiceHeader。
 * **两种模式**：order_id 非空白 → 单订单模式（invoice_item 入参被忽略，发票行取订单全部净额>0 商品行）；
 * order_id 缺失/空白 → 多订单模式（invoice_item 必填，元素 {order_id,id}，按租户 invoice_limit 分单（order，默认）
 * 或合单（item，order_id 逗号拼接））。
 * 读取 13 用户键（见字段）；invoice_item 元素读 order_id/id 两键。
 * user_id/company_id 取自 JWT claims（缺失/非数字 → 422 参数错误）；invoice_source=user/invoice_method=online
 * 强制覆写（invoice_method 可被租户开票配置覆盖）——均非入参。
 * 校验失败 ResourceException → DINGO 嵌入 422（HTTP 仍 200），文案前缀「开票申请有误：」。
 */
@Schema(
		name = "OrdersFrontInvoiceApplyBody",
		description = "申请发票入参（invoice_type/company_title 必填；email 与 mobile 至少其一；enterprise 加 company_tax_number；无 order_id 时 invoice_item 必填）")
public class OrdersFrontInvoiceApplyBodyDoc {

	@Schema(
			description = "订单号（可选；非空白 → 单订单模式：Redis 防重锁 create_invoice_order_times:{order_id}（10s，重复 → 422 您有发票申请正在处理，请稍后再试）、"
					+ "订单须本人（非 Long/查无/非本人 → **嵌入 500** 订单号为{N}的订单不存在）、已有 success/pending/fail/inProgress 申请 → 422 您有发票申请正在处理；"
					+ "缺失/空白 → 多订单模式，invoice_item 必填）",
			example = "202612070001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "开票类型（**必填**；空白 → 422 开票申请有误：开票类型不能为空；仅 enterprise/individual，其余 → 开票类型无效）",
			allowableValues = {"enterprise", "individual"},
			example = "enterprise")
	public Object invoice_type;

	@Schema(description = "发票票种代码（可选；原样字符串写入 invoice_type_code）", example = "82")
	public Object invoice_type_code;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票抬头（**必填**；空白 → 422 开票申请有误：发票抬头不能为空）",
			example = "示例科技有限公司")
	public Object company_title;

	@Schema(
			description = "企业税号（invoice_type=enterprise 时**必填**；空白 → 422 开票申请有误：企业税号不能为空；individual 可省，空白存 null）",
			example = "91330100MA27X88888")
	public Object company_tax_number;

	@Schema(description = "注册地址（可选；空白存 null）", example = "杭州市西湖区示例路 1 号")
	public Object company_address;

	@Schema(description = "注册电话（可选；空白存 null）", example = "0571-88888888")
	public Object company_telephone;

	@Schema(description = "开户银行（可选；空白存 null）", example = "示例银行杭州分行")
	public Object bank_name;

	@Schema(description = "银行账号（可选；空白存 null）", example = "6222020000000000000")
	public Object bank_account;

	@Schema(
			description = "电子邮箱（与 mobile **至少填一**；都空白 → 422 开票申请有误：请填写电子邮箱或手机号；电子发票寄送地址）",
			example = "user@example.com")
	public Object email;

	@Schema(description = "手机号（与 email 至少填一）", example = "13800000000")
	public Object mobile;

	@Schema(description = "备注（可选；空白存 null）", example = "请尽快开具")
	public Object remark;

	@ArraySchema(
			schema = @Schema(implementation = OrdersFrontInvoiceApplyItemSelDoc.class),
			arraySchema = @Schema(
					description = "开票商品选择（**无 order_id 时必填**；JSON 数组或 JSON 数组字符串（form 通道）；"
							+ "null/空白字符串/解析失败/空数组 → 422 订单商品信息不能为空（validateRequest 阶段文案为 开票申请有误：请选择需要开票的商品）；"
							+ "元素仅读 order_id（按订单分组，非 Long/查无/非本人 → 422 订单号为{N}的订单不存在）与 "
							+ "id（订单商品行 ID，过滤行；该订单全部元素缺 id → 取该订单全部净额>0 行）；"
							+ "单订单模式（order_id 非空白）本键被忽略；全部订单无有效行 → 422 订单商品信息不能为空"))
	public List<OrdersFrontInvoiceApplyItemSelDoc> invoice_item;

	/** invoice_item 元素。证据：UserInvoiceCreateTxService.createUserInvoice / wantedLineIdsForOrder。 */
	@Schema(name = "OrdersFrontInvoiceApplyItemSel", description = "开票商品选择元素（仅读 order_id/id 两键）")
	public static class OrdersFrontInvoiceApplyItemSelDoc {

		@Schema(description = "订单号（分组键；同订单元素归并；非 Long/查无/非本人 → 422 订单号为{N}的订单不存在）", example = "202612070001")
		public Object order_id;

		@Schema(description = "订单商品行 ID（可选；过滤开票行；该订单全部元素缺 id → 该订单全部净额>0 行）", example = "1")
		public Object id;
	}
}