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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；移动图片到指定分类请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.moveImageCat}（:992-1007）merged(query+body，body 覆盖) 后 remove("company_id")；
 * {@code UploadImagesService.moveImageCat}（:574-684）：image_cat_id 必填（缺失/null/空白 → 422「图片分类必填」；
 * 有限整数禁小数，否则「图片分类ID格式不正确」；0=未分类不校验分类行，非 0 分类必须存在否则 422「被移动到的图片类型分类不存在」）；
 * image_id 必填（逗号分隔多 id，逐段有限整数禁小数，否则 422「图片ID格式不正确」；空段跳过，全空 →「图片id必填」；
 * 多条校验错误以「，」拼接）。仅移动未失效图片，固定取前 100 条；已在目标分类的图片幂等跳过。
 * company_id 由 Operator JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierImageMoveCatBody",
		description = "移动图片到指定分类请求体（image_cat_id/image_id 均必填；company_id 被忽略仅取 JWT）")
public class EspierImageMoveCatBodyDoc {

	@Schema(
			description = "目标分类 ID（必填；有限整数禁小数；0=移动到未分类；非 0 分类必须存在，否则 422「被移动到的图片类型分类不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long image_cat_id;

	@Schema(
			description = "图片 ID（必填；逗号分隔多 id，如 \"1,2,3\"；逐段有限整数禁小数，空段跳过；仅未失效图片生效，固定取前 100 条；无匹配 → 422「被移动图片不存在」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1,2,3")
	public String image_id;
}