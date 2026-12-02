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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；预警库存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.setItemWarningStore}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 JWT readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）。
 * store 经 parseRequiredStoreForSetItemWarningStore：1–2147483647 整数（Number longValue，Double/Float 须整值；
 * BigDecimal longValueExact；字符串 trim+Long.parseLong）；null/空白/非数字/小数/越界/其他类型 → 包装 422「预警库存最少为1」。
 * operator_type trim=="supplier"（大小写敏感）→ JWT operator_id 必填（缺失/非数字 → 包装 422「operator_id 缺失或无效」），不读 distributor_id；
 * 否则 distributor_id 经 parseDistributorIdForWarningStore：键缺失/null/空白 → 0；Number/数字串 → long；
 * 非数字串/其他类型 → 包装 422「distributor_id 格式无效」。
 * {@code ItemWarningStoreWriteService.applyWarningStore}：supplier → 供应商预警（companyId+operatorId）；
 * distributorId>0 → 店铺预警；否则平台预警（均 Redis 写入，无 DB 写）。
 */
@Schema(
		name = "GoodsItemsWarningStoreSetBody",
		description = "预警库存请求体（store 必填；distributor_id 可选；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsWarningStoreSetBodyDoc {

	@Schema(
			description = "预警库存阈值（必填；1–2147483647 整数，数字/整值小数/数字串；null/空白/非数字/小数/越界 → 包装 422「预警库存最少为1」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "10")
	public Object store;

	@Schema(
			description =
					"店铺 ID（可选；仅非 supplier 操作员读取；键缺失/null/空白 → 0 平台预警；>0 → 店铺预警；≤0 → 平台预警；"
							+ "非数字串/其他类型 → 包装 422「distributor_id 格式无效」；supplier 操作员忽略本键，按 JWT operator_id 写供应商预警）",
			example = "0")
	public Object distributor_id;
}