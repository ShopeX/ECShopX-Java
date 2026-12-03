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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；订单详情售后主单行（**40 键**）。
 * 证据：AdminNormalOrderDetailService.aftersalesMainToApiRow:378-443（38 标量键，类型见 Aftersales 域；
 * self_delivery_operator_mobile/name 恒空串、user_delete 恒 false 为代码字面量）
 * + distributor_info（getDistributorInfoSimple toApiRow 73 键原样；distributor_id≤0/查无 → {name:"平台自营"} 单键兜底）
 * + detail（aftersalesDetailToApiRow:445-471，23 键，按 aftersales_bn+company+user 查询）。
 * 仅 checkaftersales=true（本端点）且 aftersales_bn 非 null 的主单进入列表；create_time 升序。
 */
@Schema(name = "OrdersOrderDetailAftersalesRow", description = "售后主单行（40 键）")
public class OrdersOrderDetailAftersalesRowDoc {

	@Schema(description = "售后单号", example = "202311010001001")
	public Long aftersales_bn;

	@Schema(description = "订单号", example = "202311010001")
	public Long order_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "导购员 ID", example = "0")
	public Long salesman_id;

	@Schema(description = "商品编码（可 null）", example = "BN001")
	public String item_bn;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "分销商 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "供应商 ID", example = "0")
	public Integer supplier_id;

	@Schema(description = "售后类型（refund/return 等，见域注释）", example = "refund")
	public String aftersales_type;

	@Schema(description = "售后状态：0 待审核 / 1 待退货 / 2 待收货 / 3 拒绝 / 4 完成 / 5 关闭 等", example = "0")
	public Integer aftersales_status;

	@Schema(description = "进度", example = "0")
	public Integer progress;

	@Schema(description = "退款金额（分）", example = "0")
	public Integer refund_fee;

	@Schema(description = "退款积分", example = "0")
	public Integer refund_point;

	@Schema(description = "申请原因（可 null）", example = "")
	public String reason;

	@Schema(description = "问题描述（可 null）", example = "")
	public String description;

	@Schema(description = "凭证图片（可 null）", example = "")
	public String evidence_pic;

	@Schema(description = "拒绝原因（可 null）", example = "")
	public String refuse_reason;

	@Schema(description = "商家备注（可 null）", example = "")
	public String memo;

	@Schema(description = "退货物流数据（可 null）", example = "")
	public String sendback_data;

	@Schema(description = "发货确认数据（可 null）", example = "")
	public String sendconfirm_data;

	@Schema(description = "第三方数据（可 null）", example = "")
	public String third_data;

	@Schema(description = "售后地址（可 null）", example = "")
	public String aftersales_address;

	@Schema(description = "店铺备注", example = "")
	public String distributor_remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer update_time;

	@Schema(description = "联系人（可 null）", example = "")
	public String contact;

	@Schema(description = "联系手机号（可 null）", example = "")
	public String mobile;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "是否部分取消", example = "false")
	public Boolean is_partial_cancel;

	@Schema(description = "退货方式（缺省 logistics）", example = "logistics")
	public String return_type;

	@Schema(description = "退货店铺 ID", example = "0")
	public Long return_distributor_id;

	@Schema(description = "自配送员 ID", example = "0")
	public Long self_delivery_operator_id;

	@Schema(description = "自配送员手机号（**代码字面量恒空串**）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员姓名（**代码字面量恒空串**）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "退运费（分）", example = "0")
	public Integer freight;

	@Schema(description = "运费类型（缺省 cash）", example = "cash")
	public String freight_type;

	@Schema(description = "会员是否注销（**代码字面量恒 false**）", example = "false")
	public Boolean user_delete;

	@Schema(
			description = "店铺信息（distributor_id>0 → getDistributorInfoSimple toApiRow 73 键原样〔无 formatted 覆盖/parity 变换，"
					+ "键集见 OrdersOrderDetailDistributorInfo 去除 store_name/store_address/phone/selfDeliveryRule，"
					+ "company_id/review_status 为原始 Long/Boolean〕；≤0/查无 → 单键 {name:\"平台自营\"}）",
			example = "{\"name\":\"平台自营\"}")
	public Object distributor_info;

	@Schema(description = "售后明细行数组（23 键；按 aftersales_bn+company+user 查询；无 → []）")
	public List<OrdersOrderDetailAftersalesDetailRowDoc> detail;

	/** 售后明细行。证据：aftersalesDetailToApiRow:445-471；类型见 AftersalesDetail 域。 */
	@Schema(name = "OrdersOrderDetailAftersalesDetailRow")
	public static class OrdersOrderDetailAftersalesDetailRowDoc {

		@Schema(description = "明细 ID", example = "1")
		public Long detail_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "分销商 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "用户 ID", example = "1")
		public Long user_id;

		@Schema(description = "售后单号", example = "202311010001001")
		public Long aftersales_bn;

		@Schema(description = "订单号（**字符串**）", example = "202311010001")
		public String order_id;

		@Schema(description = "子订单（商品行）ID", example = "1")
		public Long sub_order_id;

		@Schema(description = "产品 ID", example = "1")
		public Long goods_id;

		@Schema(description = "商品 ID", example = "1")
		public Long item_id;

		@Schema(description = "商品编码（可 null）", example = "BN001")
		public String item_bn;

		@Schema(description = "商品名称（可 null）", example = "示例商品")
		public String item_name;

		@Schema(description = "商品类型（缺省 normal）", example = "normal")
		public String order_item_type;

		@Schema(description = "商品图片（可 null）", example = "")
		public String item_pic;

		@Schema(description = "申请数量", example = "1")
		public Integer num;

		@Schema(description = "退款金额（分）", example = "0")
		public Integer refund_fee;

		@Schema(description = "退款积分", example = "0")
		public Integer refund_point;

		@Schema(description = "售后类型", example = "refund")
		public String aftersales_type;

		@Schema(description = "进度", example = "0")
		public Integer progress;

		@Schema(description = "售后状态", example = "0")
		public Integer aftersales_status;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer create_time;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer update_time;

		@Schema(description = "自动拒绝时间（字符串，缺省 \"0\"）", example = "0")
		public String auto_refuse_time;

		@Schema(description = "已退数量", example = "0")
		public Integer refunded_num;
	}
}
