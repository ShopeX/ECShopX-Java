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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；params（DB JSON 字符串解析对象；空白/非法 → {}）。
 * 固定键证据：ProfitExportSalespersonCsvExportService / ProfitExportDistributorCsvExportService 消费键。
 * 金额类键为分；其余键运行时透传。
 */
@Schema(name = "ProfitStatisticsParams")
public class ProfitStatisticsParamsDoc {

	@Schema(description = "分润佣金（分）", example = "1000")
	public Object commissions;

	@Schema(description = "分润订单数", example = "5")
	public Object commissions_num;

	@Schema(description = "订单数", example = "10")
	public Object order_num;

	@Schema(description = "商品金额（分）", example = "100000")
	public Object goods_amount;

	@Schema(description = "商家提现金额（分）", example = "500")
	public Object seller_withdrawals_fee;

	@Schema(description = "推广佣金（分）", example = "200")
	public Object popularize_commissions;

	@Schema(description = "推广订单数", example = "2")
	public Object popularize_commissions_num;

	@Schema(description = "店铺名", example = "示例门店")
	public Object distributor_name;
}
