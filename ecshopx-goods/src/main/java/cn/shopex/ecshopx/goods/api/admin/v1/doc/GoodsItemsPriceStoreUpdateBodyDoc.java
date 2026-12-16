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
 * 仅 OpenAPI 文档；价格库存上下架请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.updateItemsPriceStoreStatus}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * operator_type 取 JWT（trim 后精确 "supplier" → 供应商分支）。
 * {@code ItemsPriceStoreStatusWriteService.updateFromRequest}：goods_id/item_id 二选一定位（goods_id 优先；单值/数组；≥1 整数，
 * ≤0/非数字 → 请指定商品；平台取首个 ID，supplier 取全部）；price/cost_price/market_price/store/rebate/rebate_type/status/is_market/audit_status
 * 至少一项（否则 params 错误）；price 元转分（×100 HALF_UP；非法/溢出 → 价格格式错误；平台校验商品存在/非赠品价格须为正/拼团与会员价守卫）；
 * cost_price/market_price 0 忽略、非数字 → 真实 500（BigDecimal 未捕获）；store/rebate 整数（非数字/溢出 → params 错误）；
 * status → approve_status、audit_status → audit_status 原样写入（无枚举校验；audit_status=processing 附加过滤 submiting/submitting/rejected）；
 * is_market 归一 0/1（supplier 分支按真值改写 approve_status/audit_status 并过滤当前 is_market）。
 * 平台且 item_id 定位时 item_name/brief/intro 触发多语言 upsert（{@code ItemsTableLangSyncAfterMainUpdateService}，country_code 解析）。
 */
@Schema(
		name = "GoodsItemsPriceStoreUpdateBody",
		description = "价格库存上下架请求体（goods_id/item_id 二选一 + 至少一个更新字段；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsPriceStoreUpdateBodyDoc {

	@Schema(
			description = "产品 SPU ID（与 item_id 二选一，**优先**；单值/数组；≥1 整数，≤0/非数字 → 包装 422「请指定商品」；平台取首个，supplier 取全部）",
			example = "11")
	public Object goods_id;

	@Schema(
			description = "商品 SKU ID（与 goods_id 二选一；单值/数组；≥1 整数，≤0/非数字 → 包装 422「请指定商品」；平台取首个，supplier 取全部；平台路径触发多语言同步与搜索索引扇出）",
			example = "101")
	public Object item_id;

	@Schema(
			description = "销售价（可选；元，数字/数字串；×100 HALF_UP 转分；非法/溢出 → 包装 422「价格格式错误」；平台：商品不存在 → 包装 422「商品不存在」；"
					+ "≤0 且非赠品 → 包装 422「非赠品价格须为正」；拼团活动价高于售价 → 包装 422「拼团名称【{name}】的活动价格大于商品价格，请检查后再提交！」；"
					+ "会员价高于售价 → 包装 422「商品会员价大于销售价，请检查后再提交！」）",
			example = "99.90")
	public Object price;

	@Schema(description = "成本价（可选；元；0 → 忽略；×100 转分；溢出 → 包装 422「价格格式错误」；非数字 → 真实 500）", example = "50.00")
	public Object cost_price;

	@Schema(description = "原价（可选；元；0 → 忽略；×100 转分；溢出 → 包装 422「价格格式错误」；非数字 → 真实 500）", example = "129.00")
	public Object market_price;

	@Schema(description = "库存（可选；整数；非数字/超 int → 包装 422「params 错误」）", example = "100")
	public Object store;

	@Schema(description = "推广商品（可选；整数；非数字/超 int → 包装 422「params 错误」；原样写入 rebate 列）", example = "0")
	public Object rebate;

	@Schema(description = "分佣计算方式（可选；原样写入 rebate_type 列）", example = "default")
	public String rebate_type;

	@Schema(
			description = "上架状态（可选；**原样写入 approve_status 列，无枚举校验**；库值枚举：onsale/offline_sale/instock/only_show；supplier 分支 is_market 存在时被改写）",
			example = "onsale")
	public String status;

	@Schema(
			description = "供应商可售控制（可选；归一 0/1：bool/非 0 数字/\"1\"/\"true\"/\"yes\" → 1，其余 → 0；"
					+ "supplier 分支：真值 → 仅更新当前 is_market=0 的行并置 onsale；假值 → 仅更新 is_market=1 的行并置 instock；"
					+ "不改 audit_status；仅 is_market 和/或 store 时不置 is_sync_platform=0）",
			example = "1")
	public Object is_market;

	@Schema(
			description = "审核状态（可选；原样写入 audit_status 列；\"processing\"（提交审核）→ 附加过滤仅更新 audit_status ∈ {submiting,submitting,rejected} 的行；仅更新 is_market 时不改写本字段）",
			example = "processing")
	public String audit_status;

	@Schema(description = "商品名称（可选；平台且 item_id 定位时触发多语言 upsert，按 country_code 语种）", example = "口罩")
	public String item_name;

	@Schema(description = "简洁描述（可选；平台且 item_id 定位时触发多语言 upsert）", example = "")
	public String brief;

	@Schema(description = "图文详情（可选；平台且 item_id 定位时触发多语言 upsert）", example = "")
	public String intro;

	@Schema(
			description = "语言标签（可选；多语言 upsert 语种；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU（忽略大小写），非法/缺省回落 Accept-Language/zh-CN）",
			example = "zh-CN")
	public String country_code;
}