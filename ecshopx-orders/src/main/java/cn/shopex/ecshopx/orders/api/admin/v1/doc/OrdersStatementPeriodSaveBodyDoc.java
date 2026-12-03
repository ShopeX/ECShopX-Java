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
 * 仅 OpenAPI 文档；保存结算周期请求体（StatementPeriodSettingController.saveSetting:114-123，merged=query/form+body，body 覆盖）。
 * 证据 StatementPeriodSettingAdminSaveSettingService.saveSetting:55-121：
 * period **必填**（数组/JSON 数组串，恒 2 元素 [周期数>0, 单位 day/week/month 忽略大小写]；否则 422「结算周期设置错误」）；
 * id 可选（>0 → 定向更新，查无 → 422「未查询到更新数据」；与既有同维度他行冲突 → 422「每个店铺/供应商只能配置一个结算周期」）；
 * distributor_id/supplier_id 宽松 parseLong（null/负 → 0）；merchant_type 空白 → distributor，
 * **非 distributor 一律按 supplier 维度查重**；distributor_id>0 → 店铺查无 → 422「店铺不存在」，merchant_id 取店铺行。
 * Upsert：同维度既有行 → 更新；否则插入。
 */
@Schema(name = "OrdersStatementPeriodSaveBody")
public class OrdersStatementPeriodSaveBodyDoc {

	@Schema(description = "设置 ID（可选；>0 → 定向更新〔查无 → 422「未查询到更新数据」；同维度他行冲突 → 422「每个店铺/供应商只能配置一个结算周期」〕；缺失 → 同维度 upsert）", example = "1")
	public Object id;

	@Schema(description = "店铺 ID（可选；宽松 parseLong，null/负 → 0；>0 → 店铺须存在否则 422「店铺不存在」，merchant_id 取店铺行；0=默认设置）", example = "1")
	public Object distributor_id;

	@Schema(description = "供应商 ID（可选；宽松 parseLong，null/负 → 0；supplier 维度查重键）", example = "0")
	public Object supplier_id;

	@Schema(description = "结算主体类型（可选；空白 → distributor；**非 distributor 一律按 supplier 维度处理**）", example = "distributor")
	public Object merchant_type;

	@Schema(
			description = "结算周期（**必填**；数组或 JSON 数组串，恒 2 元素 [周期数, 单位]：周期数 parseLong>0，"
					+ "单位 day/week/month 忽略大小写；缺失/结构错/越界 → 422「结算周期设置错误」）",
			example = "[7,\"day\"]")
	public List<Object> period;
}