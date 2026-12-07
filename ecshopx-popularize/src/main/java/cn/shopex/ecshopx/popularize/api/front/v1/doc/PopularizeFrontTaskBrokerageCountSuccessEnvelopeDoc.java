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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；任务佣金统计成功信封（标准 ApiResult，popularize front
 * BrokerageController.getTaskBrokerageCountList → PopularizeTaskBrokerageCountListQueryService.getTaskBrokerageCountList）。
 *
 * <p>证据：data 基础 2 键 {total_count,list}；**仅当显式传入非空白 plan_date 时追加 total_rebate**
 * （{@code sumRebateMoney(filter)}，单位分）。缺省 plan_date 时**没有该键**。
 *
 * <p>过滤：company_id + user_id（=claims.user_id）+ plan_date 等值；time_start/time_end **两者都非空白**时
 * 追加 updated 区间（按日起止秒）。**plan_date 缺省取「当前 Asia/Shanghai 日期所在月的月末」**（yyyy-MM-dd）；
 * 显式传值时按 {@code endOfMonthYmd}（yyyy-MM-dd 或 yyyy-MM）归一到月末；解析失败则不加该过滤条件。
 * item_name 过滤在本端点恒传 null（不开放）。
 *
 * <p>行结构：{@code countEntityToRow} 17 键，其中 total_fee/finish_num/wait_num/close_num/rebate_money
 * **被订单聚合重算覆盖**，rebate_conf 由 DB JSON 字符串解析为对象；另追加 orders/status/promoter_mobile
 * 与条件 limit_desc。**promoter_mobile 为解密明文，本端点无 @DataPass，不脱敏**。
 *
 * <p>副作用：无（只读 SELECT + 敏感字段解密）。
 */
@Schema(
		name = "PopularizeFrontTaskBrokerageCountSuccessEnvelope",
		description = "任务佣金统计成功信封（data 2 键；显式 plan_date 时追加 total_rebate）")
public class PopularizeFrontTaskBrokerageCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "任务佣金统计分页")
	public PopularizeFrontTaskBrokerageCountDataDoc data;

	@Schema(name = "PopularizeFrontTaskBrokerageCountData")
	public static class PopularizeFrontTaskBrokerageCountDataDoc {

		@Schema(description = "过滤后全量计数（DB count，分页前）", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "任务佣金统计行（created DESC；无数据 → []）"),
				schema = @Schema(implementation = PopularizeFrontTaskBrokerageCountRowDoc.class))
		public List<PopularizeFrontTaskBrokerageCountRowDoc> list;

		@Schema(
				description =
						"**条件键**：仅当请求显式传入非空白 plan_date 时出现；该过滤条件下的 rebate_money 合计（**分**）",
				example = "300")
		public Long total_rebate;
	}

	/** 行 20 基础键 + 条件 limit_desc。证据：countEntityToRow + 聚合重算 + 追加键。 */
	@Schema(name = "PopularizeFrontTaskBrokerageCountRow", description = "任务佣金统计行（20 基础键 + 条件 limit_desc）")
	public static class PopularizeFrontTaskBrokerageCountRowDoc {

		@Schema(description = "任务佣金统计 ID", example = "1")
		public Long id;

		@Schema(description = "返佣模式（total_money 按金额 / total_num 按件数）", example = "total_money")
		public String rebate_type;

		@Schema(description = "商品 ID", example = "1001")
		public Long item_id;

		@Schema(description = "商品编号", example = "BN1001")
		public String item_bn;

		@Schema(description = "推广员会员 ID（= claims.user_id）", example = "102")
		public Long user_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "已完成销售额合计（**分**；**按 orders 聚合重算覆盖 DB 值**）", example = "19900")
		public Long total_fee;

		@Schema(description = "商品名称（可 null）", example = "示例商品")
		public String item_name;

		@Schema(description = "商品规格描述（可 null）", example = "")
		public String item_spec_desc;

		@Schema(description = "分销配置（**DB JSON 解析为对象**，解析失败 → {}）")
		public PopularizeFrontTaskBrokerageRebateConfDoc rebate_conf;

		@Schema(description = "已完成订单数（**聚合重算覆盖 DB 值**）", example = "1")
		public Integer finish_num;

		@Schema(description = "待统计订单数（聚合重算）", example = "0")
		public Integer wait_num;

		@Schema(description = "关闭订单数（含取消/售后，聚合重算）", example = "0")
		public Integer close_num;

		@Schema(description = "计划结算日期（yyyy-MM-dd，月末）", example = "2026-12-31")
		public String plan_date;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765123200")
		public Integer updated;

		@Schema(description = "预估返佣金额（**分**；按 rebate_conf 与达标额重算覆盖 DB 值）", example = "100")
		public Long rebate_money;

		@ArraySchema(
				arraySchema = @Schema(description = "关联订单明细（元素 7 键；无订单 → []）"),
				schema = @Schema(implementation = PopularizeFrontTaskBrokerageCountOrderDoc.class))
		public List<PopularizeFrontTaskBrokerageCountOrderDoc> orders;

		@Schema(description = "达标状态（0 未达标 / 1 已达标；按 rebate_type 与首档 filter 阈值判定）", example = "1")
		public Integer status;

		@Schema(
				description = "推广员手机号（**解密明文，本端点无 @DataPass 不脱敏**；查无会员 → 空串）",
				example = "13800000000")
		public String promoter_mobile;

		@Schema(
				description = "**条件键**：未达标且首档阈值有效时出现——total_money → 「还差 N 元达标」，total_num → 「还差 N 件达标」",
				example = "还差 5 元达标")
		public String limit_desc;
	}

	/** orders 元素恒 7 键；total_fee/order_status/order_status_msg 仅在订单表查有时写入。 */
	@Schema(name = "PopularizeFrontTaskBrokerageCountOrder", description = "关联订单明细（7 键）")
	public static class PopularizeFrontTaskBrokerageCountOrderDoc {

		@Schema(description = "订单号（trim 后；无值 → 空串）", example = "2026120712345678")
		public String order_id;

		@Schema(
				description = "下单手机号（orders_normal_orders.mobile **原值，可能为加密串，本端不脱敏**；订单查无则该键值为 null）",
				example = "13800000000")
		public String mobile;

		@Schema(description = "订单金额（**元**，BigDecimal 两位；订单查无则该键值为 null）", example = "199.00")
		public Object total_fee;

		@Schema(description = "订单状态码（订单查无则该键值为 null）", example = "DONE")
		public String order_status;

		@Schema(
				description =
						"订单状态中文（NOTPAY 未支付 / CANCEL 已取消 / CANCEL_WAIT_PROCESS 取消待处理 / DONE 已完成 / PAYED 已支付 / "
								+ "REFUND_SUCCESS 已退款 / WAIT_BUYER_CONFIRM 待收货 / REVIEW_PASS 审核通过待出库 / "
								+ "WAIT_GROUPS_SUCCESS 等待成团 / REFUND_PROCESS 退款处理中；未命中 → 空串；订单查无 → null）",
				example = "已完成")
		public String order_status_msg;

		@Schema(
				description =
						"任务聚合状态（wait/finish/close；售后已关闭 → 重写为 close，未到自动关闭时间 → 重写为 wait）",
				example = "finish",
				allowableValues = {"wait", "finish", "close"})
		public String status;

		@Schema(description = "聚合状态中文（待统计 / 已完成 / 关闭；售后重写为「已关闭」）", example = "已完成")
		public String status_msg;
	}

	/**
	 * rebate_conf：DB json_array 列解析结果。证据：{@code computeRebateMoneyFen} 读 rebate_task_type 与
	 * rebate_task[].filter/money/total_fee/ratio；{@code firstRebateTaskFilter} 取首档 filter 作达标阈值。
	 * 真实样例：{@code {"rebate_task_type":"money","rebate_task":[{"filter":"10","money":"1"}]}}。
	 */
	@Schema(
			name = "PopularizeFrontTaskBrokerageRebateConf",
			description =
					"分销配置对象（解析失败 → {}）。样例 {\"rebate_task_type\":\"money\",\"rebate_task\":[{\"filter\":\"10\",\"money\":\"1\"}]}")
	public static class PopularizeFrontTaskBrokerageRebateConfDoc {

		@Schema(
				description = "返佣计算方式（money → 取档位 money×100 分；其他值 → total_fee×ratio 四舍五入）",
				example = "money")
		public String rebate_task_type;

		@ArraySchema(
				arraySchema = @Schema(description = "阶梯档位数组（按顺序遍历，**最后一个达标档位生效**）"),
				schema = @Schema(implementation = PopularizeFrontTaskBrokerageRebateTaskDoc.class))
		public List<PopularizeFrontTaskBrokerageRebateTaskDoc> rebate_task;
	}

	/** rebate_task 元素。 */
	@Schema(name = "PopularizeFrontTaskBrokerageRebateTask", description = "返佣阶梯档位")
	public static class PopularizeFrontTaskBrokerageRebateTaskDoc {

		@Schema(
				description = "达标阈值（total_money 模式为元，total_num 模式为件数；null/0/空串/空集合视为无效档，跳过）",
				example = "10")
		public Object filter;

		@Schema(description = "固定返佣金额（**元**；rebate_task_type=money 时生效，落库为 ×100 分；≤0 → 0）", example = "1")
		public Object money;

		@Schema(description = "计佣基数（rebate_task_type 非 money 时与 ratio 相乘）", example = "19900")
		public Object total_fee;

		@Schema(description = "返佣比例（rebate_task_type 非 money 时生效；≤0 → 0）", example = "0.1")
		public Object ratio;
	}
}