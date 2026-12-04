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
 * 仅 OpenAPI 文档；售后列表行 detail 元素（aftersales_detail 按 company_id+aftersales_bn+user_id 查询；恒 23 键 + is_prescription 条件键〔子订单处方状态命中时〕）。
 */
@Schema(name = "AftersalesFrontListDetailRow")
public class AftersalesFrontListDetailRowDoc {

	@Schema(description = "明细 id", example = "1")
	public Long detail_id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "门店/分销商 id", example = "0")
	public Long distributor_id;

	@Schema(description = "用户 id", example = "1001")
	public Long user_id;

	@Schema(description = "售后单号", example = "202601010001")
	public Long aftersales_bn;

	@Schema(description = "订单号（**字符串形态**，与主行 Long 不同）", example = "202601010001")
	public String order_id;

	@Schema(description = "子订单 id", example = "1")
	public Long sub_order_id;

	@Schema(description = "商品 id", example = "1")
	public Long goods_id;

	@Schema(description = "货品 id", example = "1")
	public Long item_id;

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

	@Schema(description = "子订单处方状态（**条件键**：selectSubOrderPrescriptionBySubIds 命中才出现；DB 原值）", example = "0")
	public Object is_prescription;
}
