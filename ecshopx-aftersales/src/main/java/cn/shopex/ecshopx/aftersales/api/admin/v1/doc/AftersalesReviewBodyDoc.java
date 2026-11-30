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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后审核请求体（{@code AftersalesReviewService.aftersalesReview} 实际消费的 7 键）。
 * JSON body 与 query/form 双通道合并（body 优先）。company_id/operator 身份取自 JWT（operator_type 固定覆写 admin）。
 */
@Schema(name = "AftersalesReviewBody", description = "售后审核入参（7 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesReviewBodyDoc {

	@Schema(
			description =
					"售后单号（必填；缺失/空/\"0\" 报「售后单号必填」）。单值或批量：数组、或 \"[\" 开头的 JSON 数组字符串"
							+ "（批量逐单执行，任一单失败即整体报错，已处理单不回滚）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "202311270000001")
	public Object aftersales_bn;

	@Schema(
			description =
					"处理结果（必填；缺失/null/空白字符串报「处理结果必选」）。true/非 0 数字/非空非\"0\"字符串为同意，"
							+ "false/0/\"0\" 为拒绝；非布尔的拒绝值须携带 refuse_reason（否则「拒绝原因必填」；布尔 false 不强制）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "true")
	public Object is_approved;

	@Schema(description = "拒绝原因（非布尔拒绝值时必填；写入售后单 refuse_reason 与订单日志/微信模板消息）", example = "商品已损坏，拒绝售后")
	public String refuse_reason;

	@Schema(
			description =
					"实退金额（分，可选；缺省/空/非法数字/≤0 归一为库内应退金额。仅 ONLY_REFUND 同意时校验："
							+ "负数报「请填写退款金额并且大于等于0！」、超应退报「退款金额不能大于应退金额！」）",
			example = "100")
	public Object refund_fee;

	@Schema(
			description =
					"实退积分（可选；缺省/空/\"0\" 归 0 后再回填应退积分。仅 ONLY_REFUND 同意时校验：超应退报「退款积分不能大于应退积分！」）",
			example = "0")
	public Object refund_point;

	@Schema(
			description =
					"退运费（分，可选；缺省/空/\"0\" 归 0 后再回填应退运费。仅 ONLY_REFUND 同意时校验：负数报错、"
							+ "超应退报「退款运费不能大于应退运费！」；非 0 时退款单 return_freight=1）",
			example = "0")
	public Object freight;

	@Schema(
			description =
					"退货地址 id（可选；仅退货/换货类同意时生效：按店铺退货地址详情生成 4 键 JSON 写入 aftersales_address，"
							+ "供消费者回寄）",
			example = "1")
	public Object aftersales_address_id;
}