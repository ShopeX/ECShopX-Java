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
 * 仅 OpenAPI 文档；设置分类可售过滤开关真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsCategoryController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「请求体不能为空」（@FlexibleBody required）/「company_id 缺失或无效」；
 * 真实 422（Resource）：「enabled必填」；@Activated(goods.category.saleable_filter.set) 失败亦走此形态（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsCategorySaleableFilterSetPlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsCategorySaleableFilterSetPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数 / 401 未登录 / 422 enabled 缺失与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（请求体不能为空 / company_id 缺失或无效 / 未登录 / enabled必填 /"
					+ " 您没有操作权限【goods.category.saleable_filter.set】 / 未激活 等）",
			example = "enabled必填")
	public String msg;
}