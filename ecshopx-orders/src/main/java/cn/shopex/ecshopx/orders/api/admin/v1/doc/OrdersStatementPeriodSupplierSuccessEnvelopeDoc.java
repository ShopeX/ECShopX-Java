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
 * 仅 OpenAPI 文档；供应商结算周期成功信封（**标准 ApiResult**，StatementPeriodSettingController.getSupplierSetting:109）。
 * data 恒 2 键 total_count/list（StatementPeriodSettingAdminGetSupplierSettingService.getSupplierSetting:52-156）。
 * **supplier_id 实际必填**：无 supplier_name 时 supplier_id 缺失/非法/≤0 → **空列表（仍 200）**；
 * 有 supplier_name（模糊查供应商，转义）时须 supplier_id **字符串精确命中名称结果集**，否则空列表；名称查无 → 空列表。
 * 过滤：company_id + merchant_type=supplier + supplier_id>0 + 命中的 supplier_id 精确。
 * page 缺省 1（<1 归 1）/pageSize 缺省 20（<1 归缺省，无上限）；无显式排序。
 * 行恒 10 键：9 存储键（period 解码数组 [周期数, day/week/month]，失败 → null）+ supplier_name（查无 → 空串）。
 * 副作用：无（只读 + 供应商 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="statement.period.supplier.setting.get")。
 */
@Schema(name = "OrdersStatementPeriodSupplierSuccessEnvelope")
public class OrdersStatementPeriodSupplierSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersStatementPeriodSupplierDataDoc data;

	@Schema(name = "OrdersStatementPeriodSupplierData")
	public static class OrdersStatementPeriodSupplierDataDoc {

		@Schema(description = "总条数（int；超 Integer.MAX_VALUE 截断）", example = "1")
		public Integer total_count;

		@Schema(description = "供应商周期行数组（每行 10 键；无数据/条件不满足 []）")
		public List<OrdersStatementPeriodSupplierRowDoc> list;
	}

	/** 供应商周期行。证据：getSupplierSetting:137-149 + StatementPeriodSetting 域。 */
	@Schema(name = "OrdersStatementPeriodSupplierRow")
	public static class OrdersStatementPeriodSupplierRowDoc {

		@Schema(description = "设置 ID", example = "3")
		public Long id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商户 ID", example = "0")
		public Long merchant_id;

		@Schema(description = "店铺 ID", example = "0")
		public Long distributor_id;

		@Schema(description = "供应商 ID（>0）", example = "1")
		public Long supplier_id;

		@Schema(description = "结算主体类型（恒 supplier）", example = "supplier")
		public String merchant_type;

		@Schema(description = "结算周期（**解码数组 [周期数, 单位 day/week/month]**；null/空/解码失败 → null）", example = "[30,\"day\"]")
		public List<Object> period;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "供应商名称（查无 → 空串）", example = "示例供应商")
		public String supplier_name;
	}
}