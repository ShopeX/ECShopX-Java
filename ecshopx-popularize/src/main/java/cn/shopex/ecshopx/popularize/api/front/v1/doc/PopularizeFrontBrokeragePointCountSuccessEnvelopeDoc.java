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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；积分佣金成功信封（标准 ApiResult，popularize front BrokerageController.brokeragePointCount →
 * PopularizeH5BrokerageCountReadService.brokeragePointCount）。
 *
 * <p>证据：data 恒 9 键（**snake_case，与 /promoter/brokerage/count 的 camelCase 相反**），
 * LinkedHashMap 插入序即下列声明序。**混合类型**：
 * <ul>
 *   <li>grand_point_total = {@code bcaddInt(orderClose, orderTeamClose)} → {@code Long.toString(...)}，
 *       **字符串**</li>
 *   <li>order_total / order_team_total 同为 bcaddInt → **字符串**</li>
 *   <li>其余 6 键为 {@code Integer}（BigInteger 累加后 {@code intValue()} 窄化）</li>
 *   <li>rebate_point **服务写死 0**（不读任何列）</li>
 * </ul>
 *
 * <p>数据来源：point_total 取 {@code popularize_brokerage_statistics}（company_id+user_id 单行；
 * 无行/列 null → 0）；其余聚合自 {@code popularize_brokerage} 中 {@code commission_type='point'} 的行，
 * 按 {@code source='order'|'order_team'} × {@code is_close} 分四桶累加 {@code rebate_point}
 * （字符串列，非数字/空白 → 0；**其他 source 的行被丢弃**）。单位为积分。
 *
 * <p>副作用：无（只读 SELECT）。
 */
@Schema(
		name = "PopularizeFrontBrokeragePointCountSuccessEnvelope",
		description = "积分佣金成功信封（data 恒 9 键；合计键为字符串，其余为整数）")
public class PopularizeFrontBrokeragePointCountSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "积分佣金统计（恒 9 键）")
	public PopularizeFrontBrokeragePointCountDataDoc data;

	@Schema(name = "PopularizeFrontBrokeragePointCountData")
	public static class PopularizeFrontBrokeragePointCountDataDoc {

		@Schema(
				description =
						"已结算积分总额（**字符串**；order_close_rebate + order_team_close_rebate，long 相加后 toString）",
				example = "1500")
		public String grand_point_total;

		@Schema(description = "分销佣金总积分（统计表 point_total，无行/null → 0）", example = "2000")
		public Integer point_total;

		@Schema(description = "**服务写死 0**（不读任何列，保留键以兼容旧客户端）", example = "0")
		public Integer rebate_point;

		@Schema(
				description = "订单积分未结算部分（commission_type=point、source=order、is_close=false 的 rebate_point 累加）",
				example = "300")
		public Integer order_no_close_rebate;

		@Schema(description = "订单积分已结算部分（同上 is_close=true）", example = "1200")
		public Integer order_close_rebate;

		@Schema(
				description = "订单积分合计（**字符串**；order_no_close_rebate + order_close_rebate）",
				example = "1500")
		public String order_total;

		@Schema(description = "团队订单积分未结算部分（source=order_team、is_close=false）", example = "200")
		public Integer order_team_no_close_rebate;

		@Schema(description = "团队订单积分已结算部分（source=order_team、is_close=true）", example = "300")
		public Integer order_team_close_rebate;

		@Schema(
				description = "团队订单积分合计（**字符串**；order_team_no_close_rebate + order_team_close_rebate）",
				example = "500")
		public String order_team_total;
	}
}