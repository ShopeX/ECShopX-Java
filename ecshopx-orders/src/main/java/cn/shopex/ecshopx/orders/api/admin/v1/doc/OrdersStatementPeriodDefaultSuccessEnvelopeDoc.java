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
 * 仅 OpenAPI 文档；默认结算周期成功信封（**标准 ApiResult&lt;Object&gt;**，StatementPeriodSettingController.getDefaultSetting:81）。
 * data 双形态（StatementPeriodSettingAdminGetDefaultSettingService.getDefaultSetting:43-65）：
 * ① 查无（company_id+distributor_id=0+merchant_type，updated DESC 首条）→ **[]（空数组，仍 200）**；
 * ② 命中 → 恒 7 键（period 存储 JSON 解码为数组 **[周期数, 单位 day/week/month]**，null/空/解码失败 → null；
 * 单位取值证据：SaveSettingService.PERIOD_UNITS）。本 schema 建模命中形态；[] 形态见 examples。
 * 副作用：无（只读）；GET 不触发 @ShopLog。@Activated(routeAlias="statement.period.default.setting.get")。
 */
@Schema(name = "OrdersStatementPeriodDefaultSuccessEnvelope")
public class OrdersStatementPeriodDefaultSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "默认结算周期（恒 7 键；未配置 → **[]**，见 examples）")
	public OrdersStatementPeriodDefaultDataDoc data;

	@Schema(name = "OrdersStatementPeriodDefaultData")
	public static class OrdersStatementPeriodDefaultDataDoc {

		@Schema(description = "设置 ID", example = "1")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商户 ID", example = "0")
		public Long merchant_id;

		@Schema(description = "店铺 ID（默认设置恒 0）", example = "0")
		public Long distributor_id;

		@Schema(description = "结算周期（**解码数组 [周期数, 单位]**，单位 day/week/month；存储 null/空/解码失败 → null）", example = "[7,\"day\"]")
		public List<Object> period;

		@Schema(description = "供应商 ID", example = "0")
		public Long supplier_id;

		@Schema(description = "结算主体类型（入参 merchant_type，缺省 distributor）", example = "distributor")
		public String merchant_type;
	}
}