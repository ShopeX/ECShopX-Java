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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；详情 detail 元素（23 基础键〔9 ID 键 parity 字符串化〕+ orderItem/supplier_name 恒写入 + refund_info 条件键〔单明细且有退款单〕）。
 */
@Schema(name = "AftersalesFrontInfoDetailRow")
public class AftersalesFrontInfoDetailRowDoc {

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String detail_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String company_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String distributor_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String user_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String aftersales_bn;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String order_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String sub_order_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String goods_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String item_id;

	@Schema(description = "货品编码", nullable = true)
	public String item_bn;

	@Schema(description = "货品名称", nullable = true)
	public String item_name;

	@Schema(description = "订单商品类型（缺省 normal）", example = "normal")
	public String order_item_type;

	@Schema(description = "货品图片", nullable = true)
	public String item_pic;

	@Schema(description = "申请数量", example = "1")
	public Integer num;

	@Schema(description = "应退金额（分）", example = "100")
	public Integer refund_fee;

	@Schema(description = "应退积分", example = "0")
	public Integer refund_point;

	@Schema(description = "售后类型", example = "REFUND_GOODS")
	public String aftersales_type;

	@Schema(description = "处理进度", example = "0")
	public Integer progress;

	@Schema(description = "售后状态", example = "0")
	public Integer aftersales_status;

	@Schema(description = "创建时间秒", example = "1767225600")
	public Integer create_time;

	@Schema(description = "更新时间秒", nullable = true)
	public Integer update_time;

	@Schema(description = "自动拒绝时间（**字符串**，缺省 \"0\"）", example = "0")
	public String auto_refuse_time;

	@Schema(description = "已退数量", example = "0")
	public Integer refunded_num;

	@Schema(description = "订单行（orderItem；item_id 匹配订单行 → 66 键对象见 AftersalesFrontInfoOrderItem；无匹配 → null）", nullable = true)
	public Object orderItem;

	@Schema(description = "供应商名（匹配订单行且 supplier_id>0 → {operator_id,supplier_name} 对象或空 map→\"\"；无 supplier → \"\"；无匹配 → \"\"）", example = "")
	public Object supplier_name;

	@Schema(description = "退款摘要（**条件键：detail 恰 1 行且退款单存在**；{refunded_fee,refund_point} 2 键，refund_point 取 refundedPoint）", example = "{\"refunded_fee\":100,\"refund_point\":0}")
	public Object refund_info;
}
