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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后退款审核请求体（{@code AftersalesRefundConfirmService.refundCheck} 实际消费的 8 键）。
 * JSON body 与 query/form 双通道合并（body 优先）。company_id/operator 身份取自 JWT。
 */
@Schema(name = "AftersalesRefundCheckBody", description = "退款审核入参（8 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesRefundCheckBodyDoc {

	@Schema(
			description =
					"售后单号（必填；缺失/空/\"0\" 报「售后单号不能为空」）。单值或批量：数组、或 \"[\" 开头的 JSON 数组字符串"
							+ "（批量逐单执行，任一单失败即整体报错，已处理单不回滚）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "202311270000001")
	public Object aftersales_bn;

	@Schema(
			description =
					"审核结论（必填；缺失/null 报「审核退款不能为空」）。false/0/\"0\"/空串为拒绝，其余为同意；"
							+ "拒绝须携带 refunds_memo 或 refund_memo（否则「拒绝退款原因不能为空」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public Object check_refund;

	@Schema(
			description =
					"实退金额（分，可选；缺省/空/\"0\" 时回填库内应退金额。超应退报「实退金额必须小于等于应退金额」；仅同意时写入退款单）",
			example = "100")
	public Object refund_fee;

	@Schema(
			description =
					"实退积分（可选；缺省/空/\"0\" 时回填库内应退积分。超应退报「实退积分必须小于等于应退积分」；仅同意时写入退款单）",
			example = "0")
	public Object refund_point;

	@Schema(
			description = "退运费（分，可选；仅同意时写入退款单 freight，非 0 时 return_freight=1）",
			example = "0")
	public Object freight;

	@Schema(description = "退款备注（优先键；拒绝时作为拒绝原因写入售后单 refuse_reason）", example = "商品已损坏，拒绝退款")
	public String refunds_memo;

	@Schema(description = "退款备注（别名键；refunds_memo 缺失/空时生效，语义相同）", example = "商品已损坏，拒绝退款")
	public String refund_memo;

	@Schema(description = "操作会员 id（可选；仅拒绝时写入订单处理日志 operator_id，缺省 0）", example = "5")
	public Object user_id;
}