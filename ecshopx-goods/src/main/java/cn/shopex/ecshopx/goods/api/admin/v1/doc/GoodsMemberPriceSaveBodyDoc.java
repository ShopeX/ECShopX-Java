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
 * 仅 OpenAPI 文档；保存会员价请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberPriceController.saveMemberPrice}：AdminGoodsUploadRequestMerge.mergeInputLikeFlexibleResolver
 * （application/json 时 query + body 合并，body 覆盖；非 JSON 有 body 取 body，无 body 取 query；Activated 选店 distributor_id 注入）；
 * item_id/mprice 经 requireNonBlankParam（null/空白 → 商品ID必填 / 会员价必填）；
 * company_id 经 AdminGoodsUploadRequestMerge.readRequiredLong（缺失/非数字 → UnauthorizedException「未登录」→ 真实 401 包装）。
 * {@code MemberPriceSaveService.saveMemberPrice}（事务）：**item_id 仅校验非空白，不参与写入**（参数名 itemIdIgnored）；
 * 实际 SKU 范围取 mprice JSON 的正整数键；mprice 须为非空 JSON 对象，每键值须为含 grade/vipGrade 两对象桶的结构；
 * 桶内等级键 → 元值（数字/数字串，×100 HALF_UP 转分；null/空白 → "0"；≤0 → 会员价必须大于0；非法 → 会员价数据有误）；
 * 守卫：总部销售价低于会员价 → 会员价格不能比销售价高；门店非共享库存价低于会员价 → 会员价格不能比门店销售价高（店铺号：{shopCode}）；
 * 可选 start_num（正数 ≤int max）→ 更新 items.start_num；先删后插 member_price；提交后搜索索引 upsert 扇出。
 */
@Schema(
		name = "GoodsMemberPriceSaveBody",
		description = "保存会员价请求体（item_id/mprice 必填；mprice JSON 键为 SKU item_id；JSON 时同名 query 键被 body 覆盖）")
public class GoodsMemberPriceSaveBodyDoc {

	@Schema(
			description = "商品 ID（必填；非空白校验，null/空白 → 包装 422「商品ID必填」；**仅校验，不参与写入**——实际 SKU 范围取 mprice JSON 的正整数键）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "101")
	public String item_id;

	@Schema(
			description =
					"会员价 JSON 串（必填；非空白，否则 → 包装 422「会员价必填」；须为非空 JSON 对象，否则 → 包装 422「会员价数据有误」）。"
							+ "结构：{\"<item_id>\":{\"grade\":{\"<等级ID>\":元值},\"vipGrade\":{\"<VIP等级ID>\":元值},\"start_num\":可选正数}}；"
							+ "动态键：外层键为 SKU item_id（正整数串，非正/非数字键忽略；本公司行不存在 → 包装 422「商品不存在」），"
							+ "桶内键为等级 ID 串；固定键 grade/vipGrade（均须为对象，缺失 → 会员价数据有误）、start_num（可选，正数 ≤int max 时更新 items.start_num）。"
							+ "元值：数字/数字串 ×100 HALF_UP 转分存储；null/空白 → \"0\"；≤0 → 包装 422「会员价必须大于0」；非法/溢出 → 会员价数据有误；"
							+ "高于总部销售价 → 包装 422「会员价格不能比销售价高」；高于门店非共享库存销售价 → 包装 422「会员价格不能比门店销售价高（店铺号：{shopCode}）」",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "{\"101\":{\"grade\":{\"2\":\"85.00\"},\"vipGrade\":{\"1\":\"90.00\"},\"start_num\":2}}")
	public String mprice;
}