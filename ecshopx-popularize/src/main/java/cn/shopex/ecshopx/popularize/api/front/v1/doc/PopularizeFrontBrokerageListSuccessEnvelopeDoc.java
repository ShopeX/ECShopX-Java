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
 * 仅 OpenAPI 文档；佣金列表成功信封（标准 ApiResult，popularize front BrokerageController.getBrokerageList →
 * PopularizeH5BrokerageListReadService.getBrokerageList）。
 *
 * <p>证据：服务对 is_close=true / false 各查一段（{@code fetchOneSegment}），再按 close_type 决定外层：
 * <ul>
 *   <li>{@code close_type=close} → data **直接是已结算段** {total_count,list}</li>
 *   <li>{@code close_type=noClose} → data **直接是未结算段** {total_count,list}</li>
 *   <li>其余（含缺省）→ data = {close:{total_count,list}, noClose:{total_count,list}}</li>
 * </ul>
 * 本 schema 用 {@code oneOf} 表达这两种外层形态；单段形态复用 {@link PopularizeFrontBrokerageSegmentDoc}。
 *
 * <p>每段：{@code popularize_brokerage} 按 company_id+user_id+source+is_close，created DESC 分页；
 * total_count 为该段全量计数。**行 17 基础键**；total_count&gt;0 且列表非空时统一追加 created_date，
 * 且当页存在 buy_user_id&gt;0 时再追加 username/mobile/nickname/headimgurl（共 22 声明键）。
 *
 * <p>副作用：无（只读 SELECT + 敏感字段解密）。
 */
@Schema(
		name = "PopularizeFrontBrokerageListSuccessEnvelope",
		description = "佣金列表成功信封（data 双形态：{close,noClose} 或单段 {total_count,list}）")
public class PopularizeFrontBrokerageListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description =
					"结果两形态（互斥）：① 缺省/其他 close_type → {close,noClose} 双段；"
							+ "② close_type=close|noClose → 直接为对应单段 {total_count,list}。"
							+ "完整样例见本操作 200 响应的 examples",
			oneOf = {
				PopularizeFrontBrokerageListBothDoc.class,
				PopularizeFrontBrokerageSegmentDoc.class
			})
	public Object data;

	/** 形态①：{@code both.put("close", ...)} + {@code both.put("noClose", ...)}。 */
	@Schema(name = "PopularizeFrontBrokerageListBoth", description = "双段包裹（close_type 非 close/noClose 时）")
	public static class PopularizeFrontBrokerageListBothDoc {

		@Schema(description = "已结算段（is_close=true）")
		public PopularizeFrontBrokerageSegmentDoc close;

		@Schema(description = "未结算段（is_close=false）")
		public PopularizeFrontBrokerageSegmentDoc noClose;
	}

	/** 单段：{@code out.put("total_count", ...)} + {@code out.put("list", ...)}。 */
	@Schema(name = "PopularizeFrontBrokerageSegment", description = "佣金分页段（恒 2 键）")
	public static class PopularizeFrontBrokerageSegmentDoc {

		@Schema(description = "该段全量计数（Long；分页前 total）", example = "2")
		public Long total_count;

		@ArraySchema(
				arraySchema = @Schema(description = "佣金行（created DESC；17 基础键 + 条件富化键；无数据 → []）"),
				schema = @Schema(implementation = PopularizeFrontBrokerageRowDoc.class))
		public List<PopularizeFrontBrokerageRowDoc> list;
	}

	/**
	 * 行 22 声明键 = 17 基础（{@code toH5DefaultRow}）+ created_date（{@code putCreatedDate}）
	 * + username/mobile/nickname/headimgurl（{@code applyBuyerContactsMaskingAndCreatedDate}，仅当页有 buy_user_id&gt;0）。
	 */
	@Schema(name = "PopularizeFrontBrokerageRow", description = "佣金行（17 基础键 + 5 条件富化键）")
	public static class PopularizeFrontBrokerageRowDoc {

		@Schema(description = "佣金记录主键", example = "1001")
		public Long id;

		@Schema(description = "佣金类型（写入端常量 first_level）", example = "first_level")
		public String brokerage_type;

		@Schema(description = "订单号（可 null）", example = "2026120712345678")
		public String order_id;

		@Schema(description = "推广员会员 ID（= 当前登录会员）", example = "102")
		public Long user_id;

		@Schema(description = "买家会员 ID（富化 username/mobile/nickname/headimgurl 的依据）", example = "101")
		public Long buy_user_id;

		@Schema(description = "佣金来源（= 请求 brokerage_source；写入端 order，统计端另读 order_team）", example = "order")
		public String source;

		@Schema(description = "订单类型（订单 order_class，空则 normal）", example = "normal")
		public String order_type;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "销售金额（**分**）", example = "19900")
		public Integer price;

		@Schema(description = "是否已结算（该段固定 true/false）", example = "false")
		public Boolean is_close;

		@Schema(description = "计划结算时间（Unix 秒；可 null）", example = "1765728000")
		public Integer plan_close_time;

		@Schema(
				description = "计划结算日期（yyyy-MM-dd HH:mm:ss，系统时区；plan_close_time 为 null 时该键值为 null）",
				example = "2026-12-14 12:00:00")
		public String plan_close_date;

		@Schema(description = "返佣类型（写入端 money；另有 point）", example = "money")
		public String commission_type;

		@Schema(description = "返佣金额（**分**）", example = "1990")
		public Integer rebate;

		@Schema(
				description = "返佣积分（**字符串列原样**；money 类型行写入端存字面 \"money\"）",
				example = "money")
		public String rebate_point;

		@Schema(
				description =
						"佣金计算详情（detail 列 JSON 解析结果；空/空白/两次解析均失败 → null。"
								+ "固定键 ratio_type/ratio/total_fee/cost_fee/rebate_detail，"
								+ "冲负行另带 remarks，原 detail 非 JSON 时带 origin_detail；"
								+ "rebate_detail 的**键为商品 ID 字符串**（动态键）")
		public PopularizeFrontBrokerageDetailDoc detail;

		@Schema(description = "创建时间（Unix 秒）", example = "1765123200")
		public Integer created;

		@Schema(
				description = "创建日期（yyyy-MM-dd HH:mm:ss，系统时区；created 为 null 或非数字 → null）",
				example = "2026-12-07 12:00:00")
		public String created_date;

		@Schema(
				description =
						"买家用户名（**条件键**：当页存在 buy_user_id>0 时才出现；解密后 maskTruename → (n-1) 个 * + 末字符；"
								+ "无联系人记录 → 空串）",
				example = "*三")
		public String username;

		@Schema(
				description =
						"买家手机号（**条件键**，同上；解密后 maskMobile → 前 3 位 + ****** + 第 10 位起；无记录 → 空串）",
				example = "138******0000")
		public String mobile;

		@Schema(
				description = "买家微信昵称（**条件键**，同上；maskTruename；无 unionid 关联/微信资料 → null）",
				example = "**昵称")
		public String nickname;

		@Schema(description = "买家微信头像（**条件键**，同上；**不脱敏**；无资料 → null）", example = "https://cdn.example.com/h.jpg")
		public String headimgurl;
	}

	/**
	 * detail JSON。证据：{@code NormalOrderFinishBrokerageCoordinator.computeRates} 写入
	 * ratio_type/ratio/total_fee/cost_fee/rebate_detail；
	 * {@code BrokerageAftersalesClawbackService.detailWithAftersalesRemarks} 与
	 * {@code BrokerageCancelOnOrderService.detailWithCancelRemarks} 追加 remarks（原 detail 非 JSON 时先落 origin_detail）。
	 */
	@Schema(name = "PopularizeFrontBrokerageDetail", description = "佣金计算详情（5 固定键 + 2 冲负条件键）")
	public static class PopularizeFrontBrokerageDetailDoc {

		@Schema(
				description = "比例口径（推广配置 popularize_ratio.type；缺省 order_money，另见 profit）",
				example = "order_money")
		public String ratio_type;

		@Schema(description = "返佣比例（百分数，double）", example = "10.0")
		public Double ratio;

		@Schema(description = "计佣基数（**分**）", example = "19900")
		public Long total_fee;

		@Schema(description = "成本金额（**分**；写入端恒 0）", example = "0")
		public Integer cost_fee;

		@Schema(description = "按商品拆分的返佣明细（键为商品 ID 字符串）")
		public PopularizeFrontBrokerageRebateDetailDoc rebate_detail;

		@Schema(
				description = "冲负备注（**条件键**：售后冲负行 \"申请售后生成\"，取消订单冲负行 \"取消订单生成\"）",
				example = "取消订单生成")
		public String remarks;

		@Schema(
				description = "原始 detail 文本（**条件键**：冲负时原 detail 非 JSON 对象才落入）",
				example = "legacy-detail-text")
		public String origin_detail;
	}

	/**
	 * rebate_detail：**动态键 = 商品 ID 字符串**（{@code rebateDetail.put(String.valueOf(line.itemId()), item)}），
	 * 无固定键可枚举；每个值恒 7 键，见 {@link PopularizeFrontBrokerageRebateDetailItemDoc}。
	 * 真实样例：{@code {"1001":{"item_id":1001,"cost_fee":0,"total_fee":19900,"item_num":1,"rebate":1990,
	 * "item_ratio":10.0,"desc":"单品通用配置返佣"}}}。
	 */
	@Schema(
			name = "PopularizeFrontBrokerageRebateDetail",
			description =
					"返佣明细字典：**键为商品 ID 字符串（动态键，取值来自订单行 item_id）**，值为 7 键明细对象。"
							+ "样例 {\"1001\":{\"item_id\":1001,\"cost_fee\":0,\"total_fee\":19900,\"item_num\":1,"
							+ "\"rebate\":1990,\"item_ratio\":10.0,\"desc\":\"单品通用配置返佣\"}}",
			additionalPropertiesSchema = PopularizeFrontBrokerageRebateDetailItemDoc.class)
	public static class PopularizeFrontBrokerageRebateDetailDoc {}

	/** rebate_detail 的值对象（computeRates 中每个订单行恒 7 键）。 */
	@Schema(name = "PopularizeFrontBrokerageRebateDetailItem", description = "单商品返佣明细（恒 7 键）")
	public static class PopularizeFrontBrokerageRebateDetailItemDoc {

		@Schema(description = "商品 ID（与外层字典键一致）", example = "1001")
		public Long item_id;

		@Schema(description = "该行成本金额（**分**，按 feeRate 折算后四舍五入）", example = "0")
		public Long cost_fee;

		@Schema(description = "该行计佣金额（**分**，按 feeRate 折算后四舍五入）", example = "19900")
		public Long total_fee;

		@Schema(description = "购买数量", example = "1")
		public Integer item_num;

		@Schema(description = "该行返佣（**分**；total_fee × ratio / 100 四舍五入，负数归 0）", example = "1990")
		public Long rebate;

		@Schema(description = "该行返佣比例（百分数，double；同外层 ratio）", example = "10.0")
		public Double item_ratio;

		@Schema(description = "说明文案（写入端常量）", example = "单品通用配置返佣")
		public String desc;
	}
}