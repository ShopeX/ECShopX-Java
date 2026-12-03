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
 * 仅 OpenAPI 文档；达达充值链接成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(Map.of("link",link)))}，
 * DadaFinanceController.recharge:106）。data 恒 1 键 link（字符串，达达 /api/recharge 返回 result 文本，
 * DadaLocalDeliveryRechargeHttpService:85-89）。
 * 服务链：DadaFinanceRechargeService（driver 配置 common.local-delivery-dirver 缺省 dada；shansong → 422「请前往闪送商户后台进行充值」）
 * → LocalDeliveryDadaRechargePort（http-enabled=true 时 POST /api/recharge，NoOp 缺省 → 422「达达接口未启用」）。
 * **无 DB 写**（仅 SELECT company_rel_dada 读 source_id）；副作用为条件第三方达达 API + @ShopLog 非 GET 操作员日志（尽力而为）。
 * 全部业务失败为无嵌入码 BadRequest/ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * @Activated(routeAlias="dada.finance.create")。
 */
@Schema(name = "OrdersDadaFinanceCreateSuccessEnvelope")
public class OrdersDadaFinanceCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "充值链接结果（恒 1 键）")
	public OrdersDadaFinanceCreateDataDoc data;

	@Schema(name = "OrdersDadaFinanceCreateData")
	public static class OrdersDadaFinanceCreateDataDoc {

		@Schema(description = "达达充值链接（达达 /api/recharge result 文本）", example = "https://newopen.imdada.cn/recharge/xxxx")
		public String link;
	}
}