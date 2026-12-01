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
 * 仅 OpenAPI 文档；获取上传图片 token 请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.getPicUploadToken}（:87-112）merged(query+body，body 覆盖) 仅读 filename
 * （trim 后空白 → null）；{@code FileStorageService.getPicUploadToken}（:83-86）固定 image 盘 +
 * {@code assertCosNonBlankFilenameHasExtensionIfNeeded}（:66-78，cosv5 驱动下非空白文件名必须含有效扩展名，否则 422「文件名必须包含有效的扩展名」）；
 * {@code buildUploadKey}（:341-360）filename 缺省用 32 位 UUID。
 * company_id 由 Operator JWT 注入（缺失 → 422「未登录」/「无法获取公司ID」，非请求字段）。
 * 双通道：同名 query 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierImageUploadTokenBody",
		description = "获取上传图片 token 请求体（仅 filename 可选；cosv5 驱动下非空白文件名须含有效扩展名）")
public class EspierImageUploadTokenBodyDoc {

	@Schema(
			description = "原始文件名（可选；trim 后空白视为未提供 → 服务端用 32 位 UUID；cosv5 驱动下非空白时必须含有效扩展名，否则 422「文件名必须包含有效的扩展名」）",
			example = "test.png")
	public String filename;
}