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
 * 仅 OpenAPI 文档；售后列表行（基础 35 键 DB 原样 + enrich 恒 5 键：self_delivery_operator_mobile/name、user_delete、detail、distributor_info）。
 * aftersales_address 条件形态：字符串原样或默认地址 5 键对象；detail 元素 is_prescription 条件键。
 */
@Schema(name = "AftersalesFrontListRow")
public class AftersalesFrontListRowDoc {

	@Schema(description = "售后单号", example = "202601010001", nullable = true)
	public Long aftersales_bn;

	@Schema(description = "订单号", example = "202601010001", nullable = true)
	public Long order_id;

	@Schema(description = "公司 id", example = "1", nullable = true)
	public Long company_id;

	@Schema(description = "用户 id", example = "1001", nullable = true)
	public Long user_id;

	@Schema(description = "导购员 id（缺省 0）")
	public Long salesman_id;

	@Schema(description = "商品编码", nullable = true)
	public String item_bn;

	@Schema(description = "门店 id（缺省 0）")
	public Long shop_id;

	@Schema(description = "分销商/门店 id（缺省 0）")
	public Long distributor_id;

	@Schema(description = "供应商 id（缺省 0）")
	public Integer supplier_id;

	@Schema(description = "售后类型（REFUND_GOODS/EXCHANGING_GOODS 等 DB 原值）", example = "REFUND_GOODS", nullable = true)
	public String aftersales_type;

	@Schema(description = "售后状态（int）", example = "0")
	public Integer aftersales_status;

	@Schema(description = "处理进度（int）", example = "0")
	public Integer progress;

	@Schema(description = "应退总金额（分）", example = "100", nullable = true)
	public Integer refund_fee;

	@Schema(description = "应退总积分", example = "0", nullable = true)
	public Integer refund_point;

	@Schema(description = "申请原因", example = "不想要了", nullable = true)
	public String reason;

	@Schema(description = "申请描述", nullable = true)
	public String description;

	@Schema(description = "图片凭证（simple_array 序列化字符串原样）", nullable = true)
	public String evidence_pic;

	@Schema(description = "拒绝原因", nullable = true)
	public String refuse_reason;

	@Schema(description = "售后备注", nullable = true)
	public String memo;

	@Schema(description = "消费者退货物流（json_array 字符串原样透传）", nullable = true)
	public String sendback_data;

	@Schema(description = "商家重发物流（json_array 字符串原样）", nullable = true)
	public String sendconfirm_data;

	@Schema(description = "第三方返回数据（字符串原样）", nullable = true)
	public String third_data;

	@Schema(description = "回寄地址（json_array 字符串原样；**null/空/\"0\" 且 distributor_id>0 有默认地址时替换为 5 键对象** {aftersales_address_id,aftersales_address,aftersales_contact,aftersales_mobile,is_default}）", nullable = true)
	public Object aftersales_address;

	@Schema(description = "店务端商家备注")
	public String distributor_remark;

	@Schema(description = "创建时间秒", example = "1767225600", nullable = true)
	public Integer create_time;

	@Schema(description = "更新时间秒", nullable = true)
	public Integer update_time;

	@Schema(description = "联系人", nullable = true)
	public String contact;

	@Schema(description = "手机号（DB 原值，可能密文）", nullable = true)
	public String mobile;

	@Schema(description = "商户 id（缺省 0）")
	public Long merchant_id;

	@Schema(description = "是否部分取消退款（Boolean）")
	public Boolean is_partial_cancel;

	@Schema(description = "退货方式 logistics/offline（缺省 logistics）", example = "logistics")
	public String return_type;

	@Schema(description = "退货门店 id（缺省 0）")
	public Long return_distributor_id;

	@Schema(description = "自配送员 id（缺省 0）")
	public Long self_delivery_operator_id;

	@Schema(description = "退款运费（缺省 0）")
	public Integer freight;

	@Schema(description = "运费类型 cash/point（缺省 cash）", example = "cash")
	public String freight_type;

	@Schema(description = "自配送员手机号（enrich 恒写入；无匹配 → 空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员用户名（enrich 恒写入；无匹配 → 空串）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "会员是否已注销（members_delete_record 命中；恒写入）", example = "false")
	public Boolean user_delete;

	@Schema(description = "售后明细数组（恒写入；见 AftersalesFrontListDetailRow）")
	public java.util.List<AftersalesFrontListDetailRowDoc> detail;

	@Schema(description = "门店信息（恒写入）：distributor_id>0 命中 → 4 键 brief（id/company_id 字符串；本例形态）；=0 → 平台自营占位行 73 键（见 AftersalesFrontDistributorSelfInfo）；未命中 → {}", example = "{\"distributor_id\": \"10\", \"company_id\": \"1\", \"logo\": \"\", \"name\": \"示例门店\"}", nullable = true)
	public Object distributor_info;
}
