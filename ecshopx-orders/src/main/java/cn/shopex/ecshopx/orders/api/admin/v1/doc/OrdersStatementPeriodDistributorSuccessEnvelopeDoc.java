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
import java.util.List;

/**
 * 仅 OpenAPI 文档；店铺结算周期成功信封（**标准 ApiResult**，StatementPeriodSettingController.getDistributorSetting:95）。
 * data 恒 2 键 total_count/list（StatementPeriodSettingAdminGetDistributorSettingService.getDistributorSetting:52-126）。
 * 过滤：company_id + merchant_type=distributor + **distributor_id>0**（排除默认设置）；
 * distributor_id/merchant_id query 真值且 parseLong>0 才精确匹配（非法/≤0 忽略）；
 * page 缺省 1（<1 归 1）/pageSize 缺省 20（<1 归缺省，无上限）；无显式排序。
 * 行恒 11 键：9 存储键（period 解码数组 [周期数, day/week/month]，失败 → null）+ distributor_name/merchant_name（查无 → 空串）。
 * 副作用：无（只读 + 名称 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="statement.period.distributor.setting.get")。
 */
@Schema(name = "OrdersStatementPeriodDistributorSuccessEnvelope")
public class OrdersStatementPeriodDistributorSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersStatementPeriodDistributorDataDoc data;

	@Schema(name = "OrdersStatementPeriodDistributorData")
	public static class OrdersStatementPeriodDistributorDataDoc {

		@Schema(description = "总条数（int；超 Integer.MAX_VALUE 截断）", example = "3")
		public Integer total_count;

		@Schema(description = "店铺周期行数组（每行 11 键；无数据 []）")
		public List<OrdersStatementPeriodDistributorRowDoc> list;
	}

	/** 店铺周期行。证据：getDistributorSetting:105-119 + StatementPeriodSetting 域。 */
	@Schema(name = "OrdersStatementPeriodDistributorRow")
	public static class OrdersStatementPeriodDistributorRowDoc {

		@Schema(description = "设置 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商户 ID", example = "0")
		public Long merchant_id;

		@Schema(description = "店铺 ID（>0）", example = "1")
		public Long distributor_id;

		@Schema(description = "供应商 ID", example = "0")
		public Long supplier_id;

		@Schema(description = "结算主体类型（恒 distributor）", example = "distributor")
		public String merchant_type;

		@Schema(description = "结算周期（**解码数组 [周期数, 单位 day/week/month]**；null/空/解码失败 → null）", example = "[7,\"day\"]")
		public List<Object> period;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "店铺名称（查无 → 空串）", example = "示例店铺")
		public String distributor_name;

		@Schema(description = "商户名称（查无 → 空串）", example = "")
		public String merchant_name;
	}
}