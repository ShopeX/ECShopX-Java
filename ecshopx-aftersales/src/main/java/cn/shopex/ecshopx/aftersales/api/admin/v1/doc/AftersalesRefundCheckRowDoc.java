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
 * 仅 OpenAPI 文档；售后退款审核 result 行（{@code AftersalesRefundConfirmService.aftersalesToSnakeMap}
 * 35 键，审核事务提交后重读主行原样输出：数值 id 不字符串化、金额保持分、时间保持 Unix 秒、
 * JSON 列不解析、无 DataPass 脱敏）。审核通过后主行为 aftersales_status=1/progress=9；
 * 拒绝后为 3/3 且 refuse_reason 取备注。
 */
@Schema(name = "AftersalesRefundCheckRow", description = "审核后售后主行（35 键，库值原样）")
public class AftersalesRefundCheckRowDoc {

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

	@Schema(description = "商品货号（库值原样）", nullable = true, example = "BN001")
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

	@Schema(description = "申请退款金额（分，库值原样；不做列表的分→元转换）", nullable = true, example = "100")
	public Integer refund_fee;

	@Schema(description = "申请退积分", example = "0")
	public Integer refund_point;

	@Schema(description = "申请原因", nullable = true)
	public String reason;

	@Schema(description = "问题描述", nullable = true)
	public String description;

	@Schema(description = "凭证图（库值原样字符串，不解析为数组）", nullable = true)
	public String evidence_pic;

	@Schema(description = "驳回原因", nullable = true)
	public String refuse_reason;

	@Schema(description = "商家备注", nullable = true)
	public String memo;

	@Schema(description = "回寄物流数据（库值 JSON 字符串原样）", nullable = true)
	public String sendback_data;

	@Schema(description = "商家重新发货物流数据（库值原样）", nullable = true)
	public String sendconfirm_data;

	@Schema(description = "第三方数据（JSON 原样）", nullable = true)
	public String third_data;

	@Schema(description = "退货地址（库值 JSON 字符串原样，不解析）", nullable = true)
	public String aftersales_address;

	@Schema(description = "店铺备注", example = "")
	public String distributor_remark;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒原样；不做列表的格式化）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(description = "联系人", nullable = true)
	public String contact;

	@Schema(description = "联系手机号（库值原样，无脱敏）", nullable = true, example = "13800138000")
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
}
