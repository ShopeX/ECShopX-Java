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
 * 仅 OpenAPI 文档；更新属性真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：ItemsAttributesController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「company_id 缺失或无效」/「attribute_id 无效」/「attribute_values 格式无效」/「请填写名称」/「attribute_values 不能为空」；
 * 真实 422（Resource）：「更新的数据不存在」/「品牌名称不能重复」/「参数或规格值不能超过60个」/「请添加参数或者规格值」/
 * 「数值有关联商品，请先处理关联的商品」/「参数值不能为空」/「创建属性值失败」；
 * **@Activated(goods.attributes.update) 失败亦走默认分支 → 真实 422 plain**（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsAttributesUpdatePlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsAttributesUpdatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数校验 / 401 未登录 / 422 业务失败与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（company_id 缺失或无效 / attribute_id 无效 / attribute_values 格式无效 / 请填写名称 /"
					+ " attribute_values 不能为空 / 未登录 / 更新的数据不存在 / 品牌名称不能重复 / 参数或规格值不能超过60个 /"
					+ " 请添加参数或者规格值 / 数值有关联商品，请先处理关联的商品 / 参数值不能为空 / 创建属性值失败 /"
					+ " 您没有操作权限【goods.attributes.update】 / 未激活 等）",
			example = "更新的数据不存在")
	public String msg;
}