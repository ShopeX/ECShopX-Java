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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新店铺分类请求体（{@code @FlexibleBody Map}，DistributorCategoryController:394-424）。
 * 控制器读取 category_name 与 category_code（{@code stringParam(merged,...)}），均 trim 后非空必填：
 * category_name 空/空白 → HTTP 200 {data:{message:请填写店铺分类名称,status_code:422}}；
 * category_code 空/空白 → HTTP 200 {data:{message:请填写分类编号,status_code:422}}。
 * 双通道：JSON content-type 时 mergeInput 先取请求参数（query/form）再 putAll(body)（body 优先），同名 query 与 body 等价。
 */
@Schema(name = "DistributionCategoryUpdateBody")
public class DistributionCategoryUpdateBodyDoc {

	@Schema(
			description = "店铺分类名称（必填，trim 后非空；更新时 trim 存库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "服装")
	public String category_name;

	@Schema(
			description = "分类编号（必填，trim 后非空；更新时 trim 存库）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "DC123456")
	public String category_code;
}