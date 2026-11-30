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
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建售后申请请求体（{@code AftersalesController.buildApplyParams} 实际消费的 12 键）。
 * JSON body 与 query/form 双通道合并（body 优先）；distributor_id 例外：服务只读 query/form 通道。
 * company_id/operator 身份取自 JWT，不接受入参。
 */
@Schema(name = "AftersalesApplyBody", description = "创建售后申请入参（12 键；query/form 与 JSON body 等价合并，body 优先）")
public class AftersalesApplyBodyDoc {

	@Schema(
			description = "订单 id（必填正整数；非法/缺失报「订单号必填,必须为整数」；查无报「订单号为{id}的订单不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1001")
	public Object order_id;

	@Schema(
			description =
					"售后类型（必填）：ONLY_REFUND 仅退款 / REFUND_GOODS 退货退款 / EXCHANGING_GOODS 换货；"
							+ "缺失报「售后类型必选」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "ONLY_REFUND")
	public String aftersales_type;

	@Schema(
			description =
					"售后明细（必填非空；也接受 JSON 数组字符串，非法字符串报「售后明细商品ID必填」；"
							+ "空报「请提交审核售后的商品」）。按数量拆单：num=N 生成 N 张数量 1 的售后单",
			requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(implementation = AftersalesApplyDetailLineDoc.class),
			arraySchema = @Schema(description = "明细行数组（id=订单商品行 id，num=正整数）"))
	public List<AftersalesApplyDetailLineDoc> detail;

	@Schema(description = "售后原因（必填；缺失报「售后原因必选」/「售后理由必选」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "不想要了")
	public String reason;

	@Schema(
			description = "退款金额（必填非空，兼容入参；缺失报「退款金额必填」。实际退款额由服务端按明细重算，本值不参与计算）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1.00")
	public Object refund_fee;

	@Schema(
			description = "退还积分（必填非空，兼容入参；缺失报「退还积分必填」。实际退积分由服务端按明细重算）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "0")
	public Object refund_point;

	@Schema(description = "问题描述（可选）", example = "拍错了")
	public String description;

	@Schema(
			description = "凭证图（可选；数组或字符串原样入库，缺省 []）",
			example = "[\"https://img.example.com/evidence/1.jpg\"]")
	public Object evidence_pic;

	@Schema(
			description =
					"是否到店退货（REFUND_GOODS 时必填，否则报「请选择是否到店退货」；true/\"true\"/\"1\" 为真）。"
							+ "为真时 return_type 置 offline",
			example = "false")
	public Object goods_returned;

	@Schema(
			description =
					"退运费（分，可选，非法数字按 0）。仅 REFUND_GOODS/EXCHANGING_GOODS 且 >0 时校验："
							+ "须整单最后一笔售后（否则「部分退不支持退运费」）、订单已付运费（cash「订单未付运费」/point「订单未付积分运费」）、"
							+ "不超剩余（「申请退款运费不能超出支付运费」/「申请退款积分运费不能超出支付积分运费」）",
			example = "0")
	public Object freight;

	@Schema(description = "导购 id（可选；非法数字按 0）", example = "0")
	public Object salesman_id;

	@Schema(
			description = "店铺 id（可选；仅 query/form 通道生效，JSON body 中本键被忽略；非法数字按 0，缺省 0=平台自营）",
			example = "0")
	public Object distributor_id;
}