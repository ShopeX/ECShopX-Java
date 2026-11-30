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

package cn.shopex.ecshopx.adapay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；分账明细行，对应 {@code AdapayDivFeeInfoAssembler.divFeeRowsAsSnakeMaps}
 * （11 键）+ username 装饰（按 operator_type：admin=主商户名、dealer=账号名、distributor=店铺名/自营）。
 */
@Schema(name = "AdapayTradeInfoDivFeeRow", description = "分账明细行（12 键）")
public class AdapayTradeInfoDivFeeRowDoc {

	@Schema(description = "分账记录 id（adapay_div_fee.id）", example = "1")
	public Long id;

	@Schema(description = "交易单号", example = "3651023000015")
	public String trade_id;

	@Schema(description = "订单 id", example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串）", example = "1")
	public String company_id;

	@Schema(description = "店铺 id（字符串）", example = "0")
	public String distributor_id;

	@Schema(description = "分账方类型：admin / dealer / distributor", example = "admin")
	public String operator_type;

	@Schema(description = "支付金额（分；null → 0）", example = "100")
	public Integer pay_fee;

	@Schema(description = "分账金额（分；null → 0）", example = "90")
	public Integer div_fee;

	@Schema(description = "汇付会员 id（null → 0）", example = "0")
	public Integer adapay_member_id;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer update_time;

	@Schema(
			description = "分账方显示名：admin=主商户名（查无 \"-\"）；dealer=账号名；distributor=店铺名（查无「自营」）；其余空串",
			example = "示例科技有限公司")
	public String username;
}