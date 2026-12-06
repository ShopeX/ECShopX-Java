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

import cn.shopex.ecshopx.orders.api.admin.v1.doc.OrdersInvoiceUpdateBodyDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新发票申请请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：UserInvoiceController.updateInvoice → readAuthIds（claims company_id/user_id 缺失/非数字 → 422 参数错误）→
 * OrderInvoiceUpdateService.updateInvoiceForFrontMember:83-112 ——
 * **两种分支**：
 * 1) 取消分支：invoice_id 与 invoice_status 均非 null 且 invoice_status=cancel → 跳过常规校验；
 *    行状态已 cancel → 422 发票已取消；非 pending/fail → 422 发票当前状态不能取消；
 * 2) 常规更新分支：validateFrontNormalUpdate（invoice_id/invoice_type/company_title 必填，
 *    invoice_type 仅 enterprise/individual；缺失文案「发票信息更新失败：」+「；」拼接）。
 * invoice_id 非 Long/空白/查无（id+company_id+user_id **本人限定**）→ 422 OrdersBundle/Order.invoice_not_found。
 * 更新白名单：COLS_ORDER 36 列除 id/update_time 外 **34 列均可选更新**（仅出现且非 null 的键生效，与后台一致，
 * 字段语义见 allOf 引用的 OrdersInvoiceUpdateBody）；**常规分支 user_id 被 claims 覆写，取消分支不覆写**。
 * 数字列 user_id/company_id/regionauth_id/try_times/invoice_amount/is_oms/create_time/end_time/close_aftersales_time
 * 非数字 → 422 参数类型错误；其余列 String.valueOf 原样存储（invoice_type/invoice_status 无枚举校验——取消分支除外）。
 */
@Schema(
		name = "OrdersFrontInvoiceUpdateBody",
		allOf = {OrdersInvoiceUpdateBodyDoc.class},
		description = "更新发票申请入参（invoice_id 必填本人限定；常规分支另需 invoice_type/company_title；invoice_status=cancel 走取消分支；34 列部分更新见 OrdersInvoiceUpdateBody）")
public class OrdersFrontInvoiceUpdateBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "发票申请自增 ID（**必填**；空白/非 Long/查无（id+company_id+user_id 本人限定）→ 嵌入 422 OrdersBundle/Order.invoice_not_found；"
					+ "仅作行定位键，不落库）",
			example = "1")
	public Object invoice_id;

	@Schema(
			description = "开票类型（**常规分支必填**：缺失 → 422 发票信息更新失败：发票类型必填；仅 enterprise/individual，其余 → 发票类型不正确；"
					+ "**取消分支（invoice_status=cancel）跳过本校验**；落库原样存储）",
			allowableValues = {"enterprise", "individual"},
			example = "enterprise")
	public Object invoice_type;

	@Schema(
			description = "公司抬头（**常规分支必填**：缺失 → 422 发票信息更新失败：抬头必填；取消分支跳过；落库原样存储；差异日志键）",
			example = "示例科技有限公司")
	public Object company_title;

	@Schema(
			description = "开票状态覆写（可选；=cancel 且 invoice_id 非 null 时走**取消分支**：行状态已 cancel → 422 发票已取消，"
					+ "非 pending/fail → 422 发票当前状态不能取消；其余值原样存储无枚举校验，并同步覆写订单 invoice_status）",
			example = "cancel")
	public Object invoice_status;
}