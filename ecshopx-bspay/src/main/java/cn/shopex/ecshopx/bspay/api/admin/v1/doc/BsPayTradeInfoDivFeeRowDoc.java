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

package cn.shopex.ecshopx.bspay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；交易单详情 div_fee_info.list.list 元素
 * （{@code BspayDivFeeInfoAssembler.divFeeRowsAsSnakeMaps} 13 键 + username 装饰：
 * admin→「总部」、merchant→商户名（查无空串）、distributor→店铺名（查无「自营」）、其他类型无 username 键）。
 */
@Schema(name = "BsPayTradeInfoDivFeeRow", description = "分账手续费行（13 键 + 条件 username）")
public class BsPayTradeInfoDivFeeRowDoc {

	@Schema(description = "分账记录 id", example = "1")
	public Long id;

	@Schema(description = "交易单号", example = "tx1")
	public String trade_id;

	@Schema(description = "订单 id", nullable = true, example = "1001")
	public String order_id;

	@Schema(description = "公司 id（字符串）", nullable = true, example = "1")
	public String company_id;

	@Schema(description = "店铺 id（字符串）", nullable = true, example = "0")
	public String distributor_id;

	@Schema(description = "供应商 id（null → 0）", example = "0")
	public Long supplier_id;

	@Schema(description = "分账方类型：admin 总部 / merchant 商户 / distributor 店铺", nullable = true, example = "admin")
	public String operator_type;

	@Schema(description = "支付金额（分；null → 0）", example = "100")
	public Integer pay_fee;

	@Schema(description = "分账手续费（分；null → 0）", example = "1")
	public Integer div_fee;

	@Schema(description = "汇付 id", nullable = true)
	public String huifu_id;

	@Schema(description = "商户 id（字符串）", nullable = true, example = "0")
	public String merchant_id;

	@Schema(description = "创建时间（Unix 秒）", nullable = true, example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", nullable = true)
	public Integer updated;

	@Schema(description = "分账方显示名（条件键：admin=总部 / merchant=商户名 / distributor=店铺名或自营；其他类型无此键）", example = "总部")
	public String username;
}