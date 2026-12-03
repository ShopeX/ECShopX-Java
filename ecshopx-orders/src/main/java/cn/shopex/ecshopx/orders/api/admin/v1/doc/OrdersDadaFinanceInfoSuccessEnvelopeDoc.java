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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；达达账户余额成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * DadaFinanceController.queryBalance）。data 为**第三方返回透传**（键名运行时决定）：
 * driver=dada → DadaLocalDeliveryQueryBalanceHttpService:104-116：/api/balance/query result 对象原样 convertValue 透传，
 * result null → 空对象 {}，非对象 → 422「达达余额返回格式异常」；本地代码无 dada result 固定键可归纳。
 * driver=shansong → ShansongLocalDeliveryQueryBalanceHttpService:104-132：getUserAccount data 对象透传；
 * **balance 存在且非 null 时恒追加 deliverBalance**（balance 字符串化按分 /100 → 元，2 位小数 HALF_UP 字符串）；
 * balance 空白/非数字 → 422「闪送账户余额格式错误」；data 非对象 → 422「闪送余额返回格式异常」。
 * 代码证实固定键：balance（shansong 路径读取校验，分）、deliverBalance（shansong 路径写入，元字符串）。
 * **无 DB 写**（仅 SELECT company_rel_dada/company_rel_shansong）；副作用为条件第三方 API；GET 不触发 @ShopLog。
 * 全部业务失败为无嵌入码 ResourceException → OrdersAdminV1ExceptionAdvice → HTTP 200 嵌入 422。
 * @Activated(routeAlias="dada.finance.info")。
 */
@Schema(name = "OrdersDadaFinanceInfoSuccessEnvelope")
public class OrdersDadaFinanceInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "账户余额（**第三方返回透传，键名运行时决定**）：dada → /api/balance/query result 对象原样透传"
					+ "（result null → {}；本地代码无固定键可归纳，键集以达达接口返回为准）；"
					+ "shansong → getUserAccount data 对象透传，代码证实键 balance（分，存在且非 null 时校验）与"
					+ "恒追加的 deliverBalance（元字符串，balance/100 保留 2 位小数 HALF_UP）；"
					+ "证据 DadaLocalDeliveryQueryBalanceHttpService:104-116、ShansongLocalDeliveryQueryBalanceHttpService:104-132；"
					+ "example 为代码证实键（shansong 路径）真实样例",
			example = "{\"balance\":\"10000\",\"deliverBalance\":\"100.00\"}")
	public Map<String, Object> data;
}