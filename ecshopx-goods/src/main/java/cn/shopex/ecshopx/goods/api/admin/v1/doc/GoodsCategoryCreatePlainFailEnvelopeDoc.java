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
 * 仅 OpenAPI 文档；添加分类真实 HTTP 400/401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsCategoryController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「请求体不能为空」（@FlexibleBody required）/「form 须为 JSON 字符串」/「form JSON 无法解析」/
 * 「form 须为分类节点数组」/「分类名称必填」/「category_id 无效」/「分类名称长度最多16个汉字或50个字符」/「company_id 缺失或无效」；
 * 真实 422（Resource）：「保存失败」/「goods 参数序列化失败」/其它包装异常原文；
 * @Activated(goods.category.create) 失败亦走默认分支 → 真实 422 plain（嵌入 500+业务码不体现）。
 */
@Schema(
		name = "GoodsCategoryCreatePlainFailEnvelope",
		description = "真实 HTTP 400/401/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsCategoryCreatePlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数/form 校验 / 401 未登录 / 422 保存失败与 @Activated 失败", example = "400")
	public Integer code;

	@Schema(
			description = "错误文案（请求体不能为空 / form 须为 JSON 字符串 / form JSON 无法解析 / form 须为分类节点数组 /"
					+ " 分类名称必填 / category_id 无效 / 分类名称长度最多16个汉字或50个字符 / company_id 缺失或无效 / 未登录 /"
					+ " 保存失败 / goods 参数序列化失败 / 您没有操作权限【goods.category.create】 / 未激活 等）",
			example = "分类名称必填")
	public String msg;
}