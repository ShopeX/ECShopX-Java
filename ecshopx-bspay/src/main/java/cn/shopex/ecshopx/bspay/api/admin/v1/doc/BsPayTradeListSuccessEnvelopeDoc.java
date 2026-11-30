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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；交易单列表成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （{@code BspayTradeListQueryService.getTradelist}：data 固定 list/total/total_count 三键；
 * 行为分组 SQL camelCase 14 列 + enrichRow 派生 tradeState/divFee/canDiv + 条件 distributor_name；
 * total 为**全量匹配**合计（非当前页）：totalFee=Σ支付、payFee=Σ(支付-退款)、bspayFee=Σ手续费、divFee=Σ分账）。
 */
@Schema(name = "BsPayTradeListSuccessEnvelope")
public class BsPayTradeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果与全量合计")
	public BsPayTradeListDataDoc data;

	@Schema(name = "BsPayTradeListData")
	public static class BsPayTradeListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = BsPayTradeListRowDoc.class),
				arraySchema = @Schema(description = "交易单列表（time_start 倒序；pageSize≤0 时全量）；无匹配为 []"))
		public List<BsPayTradeListRowDoc> list;

		@Schema(description = "全量匹配合计（分）")
		public BsPayTradeListTotalDoc total;

		@Schema(description = "匹配总数（分组行数）", example = "1")
		public Integer total_count;
	}

	/** 全量合计（4 键，camelCase）。 */
	@Schema(name = "BsPayTradeListTotal", description = "全量合计（4 键，分）")
	public static class BsPayTradeListTotalDoc {

		@Schema(description = "支付金额合计（分）", example = "100")
		public Long totalFee;

		@Schema(description = "净支付合计（分；Σ(支付-退款)）", example = "100")
		public Long payFee;

		@Schema(description = "斗拱手续费合计（分）", example = "1")
		public Long bspayFee;

		@Schema(description = "分账手续费合计（分；按 JWT 类型过滤）", example = "0")
		public Long divFee;
	}

	/** 交易单列表行（14 SQL 列 + 3 派生 + 条件 distributor_name，camelCase）。 */
	@Schema(name = "BsPayTradeListRow", description = "交易单列表行（17 固定键 + 条件 distributor_name）")
	public static class BsPayTradeListRowDoc {

		@Schema(description = "交易单号", example = "tx1")
		public String tradeId;

		@Schema(description = "支付方式（bspay 等）", nullable = true, example = "bspay")
		public String payType;

		@Schema(description = "订单 id", nullable = true, example = "1001")
		public String orderId;

		@Schema(description = "订单总额（分）", nullable = true, example = "100")
		public Integer totalFee;

		@Schema(description = "支付金额（分）", nullable = true, example = "100")
		public Integer payFee;

		@Schema(description = "已退金额合计（分；SUM 退款，COALESCE 0）", example = "0")
		public Long refundedFee;

		@Schema(description = "分账状态（空值归 NOTDIV；如 DIVED/SUCCESS）", example = "NOTDIV")
		public String bspayDivStatus;

		@Schema(description = "手续费模式 I/O", nullable = true)
		public String bspayFeeMode;

		@Schema(description = "斗拱手续费（分）", nullable = true)
		public Integer bspayFee;

		@Schema(description = "交易开始时间（Unix 秒字符串；排序键 DESC）", nullable = true, example = "1700000000")
		public String timeStart;

		@Schema(description = "店铺 id（字符串）", nullable = true, example = "0")
		public String distributorId;

		@Schema(description = "支付渠道（wx_lite/alipay_wap 等）", nullable = true, example = "wx_lite")
		public String payChannel;

		@Schema(description = "订单自动关闭售后时间（MAX 聚合；无订单 null）", nullable = true)
		public Long closeAftersalesTime;

		@Schema(description = "关联普通订单 id（MAX 聚合；无订单 null）", nullable = true)
		public String normalOrderId;

		@Schema(description = "派生交易态：无退款 SUCCESS / 部分退款 PARTIAL_REFUND / 全额退款 FULL_REFUND", example = "SUCCESS")
		public String tradeState;

		@Schema(description = "分账手续费合计（分；按 JWT 类型过滤，staff 归 admin）", example = "0")
		public Long divFee;

		@Schema(description = "店铺名称（条件键：distributor_id 命中本公司店铺才出现）")
		public String distributor_name;

		@Schema(description = "是否可分账（未全退且：无关联订单 true；有关联订单须售后关闭时间>0 且已过）", example = "true")
		public Boolean canDiv;
	}
}
