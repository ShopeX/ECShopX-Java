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
 * 仅 OpenAPI 文档；删除商品真实 HTTP 400/401/403/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController 类级与方法级均**无 @DingoResponse**（本方法），GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「company_id 缺失或无效」/「operator_id 缺失或无效」/「operator_type 不能为空」；
 * 真实 403（Forbidden）：「未激活」/「未激活或者被禁止登入」/「权限信息有误」/「您没有权限管理此店铺」/「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」；
 * 真实 422（Resource）：「删除商品信息有误」（商品不存在/跨公司）/「店铺商品信息有误，不可删除」（distributor_id 与商品归属不符）/
 * 「商品可售状态,不能删除」（供应商 is_market=1）/「商品id不能为空」（供应商路径）；
 * @Activated(goods.items.delete) 失败亦走默认分支 → 真实 422 plain。
 * 注意：路径 item_id 非数字/<1 不走本形态，而是 HTTP 200 校验体（见 GoodsItemsDeleteValidationFail）。
 */
@Schema(
		name = "GoodsItemsDeletePlainFailEnvelope",
		description = "真实 HTTP 400/401/403/422 标准 ApiResult（无 data；本方法无 Dingo 包装）")
public class GoodsItemsDeletePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 JWT 键/operator_type / 401 未登录 / 403 权限/激活 / 422 删除校验与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（company_id 缺失或无效 / operator_id 缺失或无效 / operator_type 不能为空 / 未登录 / 未激活 /"
					+ " 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加 /"
					+ " 删除商品信息有误 / 店铺商品信息有误，不可删除 / 商品可售状态,不能删除 / 商品id不能为空 / 您没有操作权限【goods.items.delete】）",
			example = "删除商品信息有误")
	public String msg;
}