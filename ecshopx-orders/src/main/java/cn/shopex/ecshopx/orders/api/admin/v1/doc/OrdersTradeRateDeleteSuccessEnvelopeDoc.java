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

/**
 * 仅 OpenAPI 文档；删除评价成功信封（**标准 ApiResult**，TradeRateController.tradeRateDelete:161-163）。
 * data 恒 1 键 status（**Integer 固定 1，非布尔**）。
 * 实为**软删除**：TradeRateAdminDeleteService.tradeRateDelete:36-52（@Transactional）——
 * 按 rate_id（**字符串原样 eq，无 company_id 过滤，无数字解析**）selectOne 查无 → Resource「未查询到更新数据」；
 * UPDATE trade_rate SET disabled=true（0 行同文案）。**不删除回复行，不做物理 DELETE**。
 * 方法不读 JWT company_id（无方法级 401 路径，仅 AdminAuth 拦截器 401/403）。
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="traderate.rate.delete")。
 */
@Schema(name = "OrdersTradeRateDeleteSuccessEnvelope")
public class OrdersTradeRateDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public OrdersTradeRateDeleteDataDoc data;

	@Schema(name = "OrdersTradeRateDeleteData")
	public static class OrdersTradeRateDeleteDataDoc {

		@Schema(description = "固定整数 1（**非布尔**；已置 disabled=true）", example = "1")
		public Integer status;
	}
}