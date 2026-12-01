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
 * 仅 OpenAPI 文档；平面创建分类真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsCategoryController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」（JWT 属性缺失 / company_id 缺失或非数字）；
 * 真实 400（BadRequest）：「请求体不能为空」（@FlexibleBody required）/「distributor_id 无效」（JWT distributor_id 非数字）；
 * 真实 422（Resource）：「分类名称必填」/「排序必须大于等于0」/「父级ID必须大于等于0」/「分类名称已存在」/「父级分类不存在」/
 * 「保存失败」/「goods 参数序列化失败」；
 * @Activated(goods.createcategory.create) 失败亦走默认分支 → 真实 422 plain（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsCreatecategoryPlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsCreatecategoryPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 请求体/JWT distributor_id / 401 未登录 / 422 业务校验与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（请求体不能为空 / distributor_id 无效 / 未登录 / 分类名称必填 / 排序必须大于等于0 /"
					+ " 父级ID必须大于等于0 / 分类名称已存在 / 父级分类不存在 / 保存失败 / goods 参数序列化失败 /"
					+ " 您没有操作权限【goods.createcategory.create】 / 未激活 等）",
			example = "分类名称已存在")
	public String msg;
}