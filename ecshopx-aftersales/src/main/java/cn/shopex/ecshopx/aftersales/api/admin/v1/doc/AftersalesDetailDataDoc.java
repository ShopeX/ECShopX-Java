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
 * 仅 OpenAPI 文档；售后详情 data（{@code AftersalesAdminDetailService.buildFullDetailFromMainRow}：
 * aftersalesToSnakeMap 35 键 + salesman/refund_info/detail/order_info/app_info/distributor_info/is_jushuitan
 * 7 固定派生键 + 条件键 supplier_info（supplier_id>0 才输出）= 42 固定 + 1 条件；
 * PhpParityApplier 将主行 10 个 id 键转字符串（null→"0"））。
 * 与列表差异：refund_fee 保持分、update_time 保持 Unix 秒、无 DataPass 脱敏、evidence_pic 为数组。
 */
@Schema(name = "AftersalesDetailData", description = "售后详情（42 固定键 + 条件 supplier_info）")
public class AftersalesDetailDataDoc {

	// ── aftersalesToSnakeMap 35 键（PhpParityApplier 后）──

	@Schema(description = "售后单号（字符串化）", example = "202311270000001")
	public String aftersales_bn;

	@Schema(description = "订单 id（字符串化）", example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串化）", example = "1")
	public String company_id;

	@Schema(description = "会员 id（字符串化）", example = "5")
	public String user_id;

	@Schema(description = "导购 id（字符串化）", example = "0")
	public String salesman_id;

	@Schema(description = "商品货号（库值原样，不做列表的明细覆盖）", nullable = true, example = "BN001")
	public String item_bn;

	@Schema(description = "门店 id（字符串化）", example = "0")
	public String shop_id;

	@Schema(description = "店铺 id（字符串化；0=平台自营）", example = "0")
	public String distributor_id;

	@Schema(description = "供应商 id（operator_id）", nullable = true, example = "0")
	public Integer supplier_id;

	@Schema(description = "售后类型：ONLY_REFUND 仅退款 / REFUND_GOODS 退货退款 / EXCHANGING_GOODS 换货", example = "ONLY_REFUND")
	public String aftersales_type;

	@Schema(description = "售后状态：0 待处理/1 处理中/2 已处理/3 已驳回/4 已关闭", example = "0")
	public Integer aftersales_status;

	@Schema(description = "进度（0/1/2/3/4/5/6/7/8/9，语义见 app_info.progress_msg）", example = "0")
	public Integer progress;

	@Schema(description = "申请退款金额（分，原样；不做列表的分→元转换）", nullable = true, example = "100")
	public Integer refund_fee;

	@Schema(description = "申请退积分", nullable = true, example = "0")
	public Integer refund_point;

	@Schema(description = "申请原因", nullable = true, example = "不想要了")
	public String reason;

	@Schema(description = "问题描述", nullable = true)
	public String description;

	@ArraySchema(
			schema = @Schema(type = "string"),
			arraySchema = @Schema(description = "凭证图数组（库值 JSON 数组解析为字符串列表；空/非数组恒 []）"))
	public List<String> evidence_pic;

	@Schema(description = "驳回原因", nullable = true)
	public String refuse_reason;

	@Schema(description = "商家备注", nullable = true)
	public String memo;

	@Schema(
			description =
					"回寄物流信息（库值 JSON 对象解析；空/\"0\"/非法为 []。已知键：corp_code 物流公司编码、logi_no 运单号、"
							+ "receiver_address、receiver_mobile，由寄回接口写入；历史数据可能含其他键）",
			example = "{\"corp_code\":\"SF\",\"logi_no\":\"SF1234567890\",\"receiver_address\":\"\",\"receiver_mobile\":\"\"}")
	public Object sendback_data;

	@Schema(
			description = "商家重新发货物流信息（库值 JSON 对象解析；空/\"0\"/非法为 []；当前代码无写入方，通常 []）",
			example = "[]")
	public Object sendconfirm_data;

	@Schema(description = "百胜等第三方返回数据（字符串原样）", nullable = true)
	public String third_data;

	@Schema(
			description =
					"退货地址（三形态）：库值空/\"0\"时→店铺默认地址 5 键对象"
							+ " {aftersales_address_id,aftersales_address,aftersales_contact,aftersales_mobile,is_default}"
							+ "（无默认地址时空串）；库值非空时→JSON 对象解析（审核通过时写入 4 键"
							+ " {aftersales_address_id,aftersales_contact,aftersales_mobile,aftersales_address}；解析失败 {}）",
			example = "{\"aftersales_address_id\":1,\"aftersales_address\":\"北京市东城区示例路1号\","
					+ "\"aftersales_contact\":\"张三\",\"aftersales_mobile\":\"13800138000\",\"is_default\":1}")
	public Object aftersales_address;

	@Schema(description = "店铺备注", nullable = true, example = "")
	public String distributor_remark;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒原样；不做列表的格式化）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "联系人", nullable = true, example = "张三")
	public String contact;

	@Schema(description = "联系手机号（详情无 DataPass 脱敏）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "商户 id（字符串化）", example = "0")
	public String merchant_id;

	@Schema(description = "是否部分取消", nullable = true, example = "false")
	public Boolean is_partial_cancel;

	@Schema(description = "退货方式：logistics 物流 / offline 到店", nullable = true, example = "logistics")
	public String return_type;

	@Schema(description = "退货目标店铺 id（字符串化）", example = "0")
	public String return_distributor_id;

	@Schema(description = "自配送员 operator_id（字符串化）", example = "0")
	public String self_delivery_operator_id;

	@Schema(description = "运费（分）", nullable = true, example = "0")
	public Integer freight;

	@Schema(description = "运费类型", nullable = true, example = "cash")
	public String freight_type;

	// ── 派生键 ──

	@Schema(
			description =
					"导购信息（salesman_id≤0 时空数组 []；>0 时为 5 键对象（见 AftersalesDetailSalesperson），查无 {}）",
			example = "[]")
	public Object salesman;

	@Schema(description = "退款单信息（33 键，见 AftersalesDetailRefundInfo；无退款记录为 {}）")
	public AftersalesDetailRefundInfoDoc refund_info;

	@ArraySchema(
			schema = @Schema(implementation = AftersalesDetailDetailDoc.class),
			arraySchema = @Schema(description = "售后明细数组（25 键 + 条件 refund_info）；无明细为 []"))
	public List<AftersalesDetailDetailDoc> detail;

	@Schema(description = "订单头信息（PHP 对齐后 123 键，见 AftersalesDetailOrderInfo；查无订单为 {}）")
	public AftersalesDetailOrderInfoDoc order_info;

	@Schema(description = "APP 展示信息（详情形态：无 mark 按钮、progress=0 文案无类型后缀）")
	public AftersalesDetailAppInfoDoc app_info;

	@Schema(
			description = "供应商操作员信息（条件键：supplier_id>0 才输出；operators 25 列原样，见 AftersalesDetailSupplierInfo；查无 {}）")
	public AftersalesDetailSupplierInfoDoc supplier_info;

	@Schema(description = "店铺信息（PHP 对齐后 71 键，见 AftersalesDetailDistributorInfo；自营/查无为 {}）")
	public AftersalesDetailDistributorInfoDoc distributor_info;

	@Schema(description = "是否开启聚水潭 ERP（Redis JushuitanSetting.is_open；未配置 false）", example = "false")
	public Boolean is_jushuitan;
}