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
 * 仅 OpenAPI 文档；售后列表行（{@code aftersalesToRowMap} 35 键 + enrich 派生键）。
 * aftersales_address 空/blank/\"0\" 且有默认店铺地址时替换为 5 键对象；refund_fee 分→元；
 * update_time>0 格式化字符串；DataPass 屏蔽态 mobile 脱敏。
 */
@Schema(name = "AftersalesListRow", description = "售后列表行（35 基础键 + 13 派生键）")
public class AftersalesListRowDoc {

	// ── aftersalesToRowMap 35 键 ──

	@Schema(description = "售后单号", example = "202311270000001")
	public Long aftersales_bn;

	@Schema(description = "订单 id", example = "1001")
	public Long order_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "会员 id", example = "5")
	public Long user_id;

	@Schema(description = "导购 id", example = "0")
	public Long salesman_id;

	@Schema(description = "商品货号（enrich 后按明细覆盖，查无空串）", example = "BN001")
	public String item_bn;

	@Schema(description = "门店 id", example = "0")
	public Long shop_id;

	@Schema(description = "店铺 id", example = "0")
	public Long distributor_id;

	@Schema(description = "供应商 id（operator_id）", example = "0")
	public Integer supplier_id;

	@Schema(description = "售后类型：ONLY_REFUND 仅退款 / 其他退货退款", example = "ONLY_REFUND")
	public String aftersales_type;

	@Schema(description = "售后状态：0 待处理/1 处理中/2 已处理/3 已驳回/4 已关闭", example = "0")
	public Integer aftersales_status;

	@Schema(description = "进度（0/1/2/3/4/5/6/7/8/9，语义见 app_info.progress_msg）", example = "0")
	public Integer progress;

	@Schema(description = "申请退款金额（输出元，两位小数；库值分 /100）", example = "1.00")
	public Object refund_fee;

	@Schema(description = "申请退积分", example = "0")
	public Integer refund_point;

	@Schema(description = "申请原因", nullable = true)
	public String reason;

	@Schema(description = "问题描述", nullable = true)
	public String description;

	@Schema(description = "凭证图（JSON/逗号串原样）", nullable = true)
	public String evidence_pic;

	@Schema(description = "驳回原因", nullable = true)
	public String refuse_reason;

	@Schema(description = "商家备注", nullable = true)
	public String memo;

	@Schema(description = "回寄物流数据（JSON 原样）", nullable = true)
	public String sendback_data;

	@Schema(description = "收货确认数据（JSON 原样）", nullable = true)
	public String sendconfirm_data;

	@Schema(description = "第三方数据（JSON 原样）", nullable = true)
	public String third_data;

	@Schema(
			description =
					"退货地址：库值非空且非\"0\"时为原字符串；否则命中店铺默认地址时替换为对象"
							+ " {aftersales_address_id,aftersales_address,aftersales_contact,aftersales_mobile,is_default}",
			example = "{\"aftersales_address_id\":1,\"aftersales_address\":\"北京市东城区示例路1号\","
					+ "\"aftersales_contact\":\"张三\",\"aftersales_mobile\":\"13800138000\",\"is_default\":1}")
	public Object aftersales_address;

	@Schema(description = "店铺备注", example = "")
	public String distributor_remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(
			description = "更新时间：>0 时格式化 yyyy-MM-dd HH:mm:ss（系统时区）；否则原 Unix 秒/null",
			example = "2023-11-15 06:13:20")
	public Object update_time;

	@Schema(description = "联系人", nullable = true)
	public String contact;

	@Schema(description = "联系手机号（DataPass 屏蔽态脱敏）", nullable = true, example = "13800138000")
	public String mobile;

	@Schema(description = "商户 id", example = "0")
	public Long merchant_id;

	@Schema(description = "是否部分取消", example = "false")
	public Boolean is_partial_cancel;

	@Schema(description = "退货方式：logistics 物流 / offline 到店", example = "logistics")
	public String return_type;

	@Schema(description = "退货目标店铺 id", example = "0")
	public Long return_distributor_id;

	@Schema(description = "自配送员 operator_id", example = "0")
	public Long self_delivery_operator_id;

	@Schema(description = "运费（分）", example = "0")
	public Integer freight;

	@Schema(description = "运费类型", example = "cash")
	public String freight_type;

	// ── enrich 派生键 ──

	@Schema(description = "自配送员手机号（查无空串）", example = "")
	public String self_delivery_operator_mobile;

	@Schema(description = "自配送员姓名（查无空串）", example = "")
	public String self_delivery_operator_name;

	@Schema(description = "会员是否已注销（members_delete_record 命中）", example = "false")
	public Boolean user_delete;

	@ArraySchema(
			schema = @Schema(implementation = AftersalesListDetailDoc.class),
			arraySchema = @Schema(description = "售后明细数组（含 orderItem/供应商/处方装饰）"))
	public List<AftersalesListDetailDoc> detail;

	@Schema(description = "APP 展示信息（按钮/进度/状态/订单头/创建日期）")
	public AftersalesListAppInfoDoc app_info;

	@Schema(description = "店铺信息（自营 {name:平台自营}；否则原始 73 键，见 AftersalesListDistributorInfo）")
	public AftersalesListDistributorInfoDoc distributor_info;

	@Schema(description = "收货手机号（订单头；查无空串）", example = "13800138000")
	public String receiver_mobile;

	@Schema(description = "下单方（订单头 order_holder；查无空串）", example = "self")
	public String order_holder;

	@Schema(description = "导购企微 work_userid（查无空串）", example = "")
	public String salesman_name;

	@Schema(description = "供应商名称（查无空串）", example = "")
	public String supplier_name;

	@Schema(description = "实退金额（分；aftersales_refund.refunded_fee，无退款 0）", example = "0")
	public Integer refunded_fee;

	@Schema(description = "实退积分（无退款 0）", example = "0")
	public Integer refunded_point;

	@Schema(description = "商品名称（按售后单聚合；查无空串）", example = "示例商品")
	public String item_name;
}