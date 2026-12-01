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
 * 仅 OpenAPI 文档；更新分类真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsCategoryController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「请求体不能为空」/「company_id 缺失或无效」/「JSON 格式错误」/
 * 「goods_spec JSON 无法解析」/「goods_params JSON 无法解析」/「goods_spec 序列化失败」/「goods_params 序列化失败」；
 * 真实 422（Resource）：「更新的分类不存在」（path 非法或行不存在）/「排序必须大于等于0」/「父级ID必须大于等于0」/
 * 「分类下存在商品已关联拟移除的属性」/「goods 参数序列化失败」；
 * @Activated(goods.category.update) 失败亦走默认分支 → 真实 422 plain（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsCategoryUpdatePlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsCategoryUpdatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数/JSON 校验 / 401 未登录 / 422 业务失败与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(
			description = "错误文案（请求体不能为空 / company_id 缺失或无效 / JSON 格式错误 / goods_spec JSON 无法解析 /"
					+ " goods_params JSON 无法解析 / goods_spec 序列化失败 / goods_params 序列化失败 / 未登录 / 更新的分类不存在 /"
					+ " 排序必须大于等于0 / 父级ID必须大于等于0 / 分类下存在商品已关联拟移除的属性 / goods 参数序列化失败 /"
					+ " 您没有操作权限【goods.category.update】 / 未激活 等）",
			example = "更新的分类不存在")
	public String msg;
}