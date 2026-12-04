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
 * 仅 OpenAPI 文档；售后单详情 data（主表 35 键〔10 ID 键 parity 字符串化 null→"0"；evidence_pic 数组化；sendback/sendconfirm 对象或 []〕+ 恒 7 附加键 + supplier_info 条件键）。
 * 守卫：本租户 + user_id≠0 时按 user_id 过滤；无行/多行 → 422 没有售后信息。只读无副作用。
 */
@Schema(name = "AftersalesFrontInfoData")
public class AftersalesFrontInfoDataDoc {

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String aftersales_bn;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String order_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String company_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String user_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String salesman_id;

	@Schema(description = "DB 原值（可 null）")
	public String item_bn;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String shop_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String distributor_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer supplier_id;

	@Schema(description = "DB 原值（可 null）")
	public String aftersales_type;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer aftersales_status;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer progress;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer refund_fee;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer refund_point;

	@Schema(description = "DB 原值（可 null）")
	public String reason;

	@Schema(description = "DB 原值（可 null）")
	public String description;

	@Schema(description = "图片凭证（**解析为字符串数组**；非 JSON 数组/空白 → []）", nullable = true)
	public Object evidence_pic;

	@Schema(description = "DB 原值（可 null）")
	public String refuse_reason;

	@Schema(description = "DB 原值（可 null）")
	public String memo;

	@Schema(description = "消费者退货物流（**JSON 对象解析**；空/\"0\"/非对象 → []）", nullable = true)
	public Object sendback_data;

	@Schema(description = "商家重发物流（同上：对象或 []）", nullable = true)
	public Object sendconfirm_data;

	@Schema(description = "DB 原值（可 null）")
	public String third_data;

	@Schema(description = "回寄地址（三形态：null/空/\"0\" 且有默认地址 → 5 键默认地址对象；无默认 → 原串或空串；有值 → JSON 对象解析，失败 → {}）", nullable = true)
	public Object aftersales_address;

	@Schema(description = "DB 原值（实体缺省 \"\"）")
	public String distributor_remark;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer create_time;

	@Schema(description = "DB 原值（可 null）", nullable = true)
	public Integer update_time;

	@Schema(description = "DB 原值（可 null）")
	public String contact;

	@Schema(description = "DB 原值（可 null）")
	public String mobile;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String merchant_id;

	@Schema(description = "DB 原值（实体缺省 false）")
	public Boolean is_partial_cancel;

	@Schema(description = "DB 原值（实体缺省 \"logistics\"）")
	public String return_type;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String return_distributor_id;

	@Schema(description = "ID（parity 字符串化；null → \"0\"）")
	public String self_delivery_operator_id;

	@Schema(description = "DB 原值（实体缺省 0）")
	public Integer freight;

	@Schema(description = "DB 原值（实体缺省 \"cash\"）")
	public String freight_type;

	@Schema(description = "导购员（salesman_id≠0 命中 → {salesperson_id,name,mobile,number,shop_name} 5 键；否则 []；命中失败 {}）", nullable = true)
	public Object salesman;

	@Schema(description = "退款单（恒写入；无 → {}；有 → 33 键见 AftersalesFrontInfoRefund）", nullable = true)
	public Object refund_info;

	@Schema(description = "售后明细数组（恒写入；见 AftersalesFrontInfoDetailRow）")
	public java.util.List<AftersalesFrontInfoDetailRowDoc> detail;

	@Schema(description = "订单信息（恒写入；order_id≤0/无行 → {}；有 → 122 键见 AftersalesFrontInfoOrderInfo）", nullable = true)
	public Object order_info;

	@Schema(description = "展示信息（恒写入：buttons/progress_msg/status_msg/order_info/create_date）")
	public AftersalesFrontInfoAppInfoDoc app_info;

	@Schema(description = "供应商信息（**条件键：supplier_id≠0 才出现**；operators 25 列含 password 明文；无行 → {}）", nullable = true)
	public Object supplier_info;

	@Schema(description = "门店信息（恒写入；distributor_id≤0/无行 → {}；有 → 71 键见 AftersalesFrontInfoDistributorInfo）", nullable = true)
	public Object distributor_info;

	@Schema(description = "聚水潭开关（恒写入；setting.is_open===true）", example = "false")
	public Boolean is_jushuitan;
}
