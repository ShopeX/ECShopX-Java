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
 * 仅 OpenAPI 文档；交易单列表行，对应
 * {@code AdapayTradeExportQueryMapper.selectGroupedPage}（14 个 camelCase 别名）+
 * {@code AdapayTradeListQueryService.enrichRow} 派生（tradeState/divFee/canDiv/distributor_name）。
 * 注意：本列表行键为 camelCase（Mapper 别名原样），与详情接口 snake_case 不同。
 */
@Schema(name = "AdapayTradeListRow", description = "交易单列表行（camelCase 键，18 固定 + 1 条件）")
public class AdapayTradeListRowDoc {

	@Schema(description = "交易单号", example = "3651023000015")
	public String tradeId;

	@Schema(description = "支付方式（adapay 等）", example = "adapay")
	public String payType;

	@Schema(description = "订单 id", example = "1001")
	public String orderId;

	@Schema(description = "总金额（分）", example = "100")
	public Integer totalFee;

	@Schema(description = "实付金额（分）", example = "100")
	public Integer payFee;

	@Schema(description = "已退金额（分，SUCCESS 退款聚合 SUM）", example = "0")
	public Long refundedFee;

	@Schema(description = "adapay 分账状态（null/空白归 NOTDIV）", example = "NOTDIV")
	public String adapayDivStatus;

	@Schema(description = "adapay 手续费模式 I/O", example = "I")
	public String adapayFeeMode;

	@Schema(description = "adapay 手续费（分）", example = "0")
	public Integer adapayFee;

	@Schema(description = "交易开始时间（字符串）", example = "1700000000")
	public String timeStart;

	@Schema(description = "店铺 id（字符串）", example = "0")
	public String distributorId;

	@Schema(description = "支付渠道", example = "wx_lite")
	public String payChannel;

	@Schema(description = "订单自动关闭售后时间（Unix 秒；无普通订单为 null）", nullable = true)
	public Long closeAftersalesTime;

	@Schema(description = "普通订单 id（LEFT JOIN 未命中为 null）", nullable = true, example = "1001")
	public String normalOrderId;

	// ── enrichRow 派生 ──

	@Schema(
			description = "派生交易态：refunded≤0→SUCCESS；<payFee→PARTIAL_REFUND；否则 FULL_REFUND",
			example = "SUCCESS")
	public String tradeState;

	@Schema(description = "分账金额合计（分；按 JWT 身份类型汇总，无则 0）", example = "0")
	public Long divFee;

	@Schema(
			description =
					"是否可分账：refunded≥payFee→false；无普通订单→true；否则须 closeAftersalesTime>0 且已过期",
			example = "true")
	public Boolean canDiv;

	@Schema(description = "店铺名称（条件键：distributorId 命中店铺才出现）", example = "示例店铺")
	public String distributor_name;
}