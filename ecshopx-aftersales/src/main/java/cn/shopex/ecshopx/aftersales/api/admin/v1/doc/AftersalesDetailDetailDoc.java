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
 * 仅 OpenAPI 文档；售后详情 detail 元素（{@code aftersalesDetailToApiRow} 23 键 +
 * attachDetailForAdmin 追加 orderItem/supplier_name + PhpParityApplier 9 个 id 键转字符串；
 * 条件键 refund_info：明细数=1 且有退款单时追加）。详情不做列表的 is_prescription 装饰。
 */
@Schema(name = "AftersalesDetailDetail", description = "售后明细行（25 键 + 条件 refund_info）")
public class AftersalesDetailDetailDoc {

	@Schema(description = "（字符串化，null→\"0\"）明细 id", example = "1")
	public String detail_id;

	@Schema(description = "（字符串化，null→\"0\"）公司 id", example = "1")
	public String company_id;

	@Schema(description = "（字符串化，null→\"0\"）店铺 id", example = "0")
	public String distributor_id;

	@Schema(description = "（字符串化，null→\"0\"）会员 id", example = "5")
	public String user_id;

	@Schema(description = "（字符串化，null→\"0\"）售后单号", example = "202311270000001")
	public String aftersales_bn;

	@Schema(description = "（字符串化，null→\"0\"）订单 id", example = "1001")
	public String order_id;

	@Schema(description = "（字符串化，null→\"0\"）子订单 id", example = "1")
	public String sub_order_id;

	@Schema(description = "（字符串化，null→\"0\"）货品 id", example = "1")
	public String goods_id;

	@Schema(description = "（字符串化，null→\"0\"）商品 item id", example = "1")
	public String item_id;

	@Schema(description = "商品货号", example = "BN001")
	public String item_bn;

	@Schema(description = "商品名称", example = "示例商品")
	public String item_name;

	@Schema(description = "订单商品类型", example = "normal")
	public String order_item_type;

	@Schema(description = "商品图", nullable = true)
	public String item_pic;

	@Schema(description = "售后数量", example = "1")
	public Integer num;

	@Schema(description = "退款金额（分）", example = "100")
	public Integer refund_fee;

	@Schema(description = "退款积分", example = "0")
	public Integer refund_point;

	@Schema(description = "售后类型：ONLY_REFUND 仅退款 / 其他退货退款", example = "ONLY_REFUND")
	public String aftersales_type;

	@Schema(description = "进度", example = "0")
	public Integer progress;

	@Schema(description = "售后状态", example = "0")
	public Integer aftersales_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer update_time;

	@Schema(description = "自动驳回时间（字符串，缺省 \"0\"）", example = "0")
	public String auto_refuse_time;

	@Schema(description = "已退数量", example = "0")
	public Integer refunded_num;

	@Schema(description = "订单商品行（见 AftersalesDetailOrderItem；无匹配为 null）", nullable = true)
	public AftersalesDetailOrderItemDoc orderItem;

	@Schema(
			description = "供应商信息（同 orderItem.supplier_name：{operator_id,supplier_name} 或空串）",
			example = "{\"operator_id\":2,\"supplier_name\":\"示例供应商\"}")
	public Object supplier_name;

	@Schema(
			description = "退款摘要（条件键：仅本单明细数=1 且存在退款单时出现；{refunded_fee,refund_point}，值取退款单实退金额/实退积分）",
			example = "{\"refunded_fee\":100,\"refund_point\":0}")
	public Object refund_info;
}
