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

/**
 * 仅 OpenAPI 文档；结算单行（toStatementRowMap:205-231，恒 23 键；确认结算返回更新后重查行）。
 * 类型证据 Statements 域。statement_status 流转：ready →（商家/店铺/供应商确认）confirmed →（平台 admin/staff 结算）done。
 */
@Schema(name = "OrdersStatementRow", description = "结算单（恒 23 键）")
public class OrdersStatementRowDoc {

	@Schema(description = "结算单 ID", example = "1")
	public Long id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "商户 ID", example = "0")
	public Long merchant_id;

	@Schema(description = "店铺 ID", example = "0")
	public Long distributor_id;

	@Schema(description = "结算单号", example = "S202311010001")
	public String statement_no;

	@Schema(description = "订单数", example = "10")
	public Integer order_num;

	@Schema(description = "订单总额（分）", example = "99000")
	public Integer total_fee;

	@Schema(description = "运费（分）", example = "1000")
	public Integer freight_fee;

	@Schema(description = "同城配送运费（分）", example = "0")
	public Integer intra_city_freight_fee;

	@Schema(description = "分销佣金（分）", example = "500")
	public Integer rebate_fee;

	@Schema(description = "退款金额（分）", example = "0")
	public Integer refund_fee;

	@Schema(description = "应结金额（分）", example = "97500")
	public Integer statement_fee;

	@Schema(description = "结算周期起（Unix 秒）", example = "1698768000")
	public Integer start_time;

	@Schema(description = "结算周期止（Unix 秒）", example = "1701360000")
	public Integer end_time;

	@Schema(description = "供应商 ID（缺省 0）", example = "0")
	public Long supplier_id;

	@Schema(description = "结算主体类型（缺省 distributor）", example = "distributor")
	public String merchant_type;

	@Schema(description = "积分抵扣金额（分；缺省 0）", example = "0")
	public Integer point_fee;

	@Schema(description = "退款单数（缺省 0）", example = "0")
	public Integer refund_num;

	@Schema(description = "退还积分（缺省 0）", example = "0")
	public Integer refund_point;

	@Schema(description = "退还成本（分；缺省 0）", example = "0")
	public Integer refund_cost_fee;

	@Schema(description = "商家确认时间（Unix 秒；未确认 null）", example = "1700000000")
	public Integer confirm_time;

	@Schema(description = "平台结算时间（Unix 秒；未结算 null）", example = "null")
	public Integer statement_time;

	@Schema(description = "结算状态：ready 待确认 / confirmed 已确认待结算 / done 已结算", example = "confirmed")
	public String statement_status;
}