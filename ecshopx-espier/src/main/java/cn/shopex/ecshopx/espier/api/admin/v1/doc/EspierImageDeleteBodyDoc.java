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
 * 仅 OpenAPI 文档；删除图片请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.deleteImage}（:979-993）merged(query+body，body 覆盖) → optionalTrimmedString(image_id)；
 * {@code UploadImagesService.deleteImage}（:544-572，@Transactional）：null/空/"0" → 422「请选择要删除的图片」；
 * split(",", -1) 段数 >100 → 422「单次最多删除100个图片」；段值**原样字符串参与 IN 匹配，无逐段数字校验**；
 * UPDATE disabled=true（软删除）WHERE company_id + image_id IN；0 行 → 422「未查询到更新数据」。
 * company_id 由 Operator JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierImageDeleteBody",
		description = "删除图片请求体（image_id 必填；逗号分隔 ≤100 段；软删除 disabled=true）")
public class EspierImageDeleteBodyDoc {

	@Schema(
			description = "图片 ID（必填；逗号分隔多 id，如 \"1,2,3\"；trim 后空/\"0\" → 422「请选择要删除的图片」；"
					+ "段数 >100 → 422「单次最多删除100个图片」；段值原样参与 SQL IN 匹配；无匹配行 → 422「未查询到更新数据」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1,2,3")
	public String image_id;
}