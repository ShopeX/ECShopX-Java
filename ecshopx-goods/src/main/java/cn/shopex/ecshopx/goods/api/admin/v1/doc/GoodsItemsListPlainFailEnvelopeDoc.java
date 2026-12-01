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
 * 仅 OpenAPI 文档；管理端商品列表真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController 类级与方法级均**无 @DingoResponse**（本方法），GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」（DualJwtSupport：POS/Operator JWT 均缺失）；
 * 真实 400（BadRequest）：「获取商品列表出错.」（page/pageSize 缺失——fieldErrors 全局不展开——或非数字，或 page<1）；
 * 真实 422（Resource）：「公司信息缺失」（JWT company_id 缺失）/「查询条件不完整」（供应商 SKU 路径空结果）；
 * @Activated(goods.items.lists) 失败亦走默认分支 → 真实 422 plain；
 * 数值解析失败（supplier_id/tag_id/main_cat_id/category/item_id/distributor_id/store_gt/store_lt/price_gt/price_lt/rebate/company_id 非数字）
 * → NumberFormatException 未捕获 → 真实 500。
 */
@Schema(
		name = "GoodsItemsListPlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本方法无 Dingo 包装）")
public class GoodsItemsListPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 分页 / 401 未登录 / 422 公司缺失・查询条件・@Activated 失败", example = "400")
	public Integer code;

	@Schema(
			description = "错误文案（获取商品列表出错. / 未登录 / 公司信息缺失 / 查询条件不完整 /"
					+ " 您没有操作权限【goods.items.lists】 / 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）",
			example = "获取商品列表出错.")
	public String msg;
}