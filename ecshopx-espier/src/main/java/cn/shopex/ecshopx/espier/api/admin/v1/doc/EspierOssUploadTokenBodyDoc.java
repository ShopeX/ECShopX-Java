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
 * 仅 OpenAPI 文档；获取云存储上传token请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code UploadImagesController.getUploadToken}（/oss_upload_token）merged(query/form + body，body 覆盖同名键) →
 * filetype/group/filename 均经 optionalTrimmedString（trim 后空白 → null）；
 * {@code FileStorageService.getUploadToken}：filetype null → ResourceException「不支持的文件存储类型」、
 * 不在 {file,image,videos} → 「不支持的文件存储类型{t}」（均 HTTP 200 + 嵌入 422）；
 * group null → ""；filename null → buildUploadKey 用 32 位无连字符 UUID。
 * 对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{filename|UUID}（本端点不追加扩展名）。
 * 本端点无 COS 文件名扩展名校验（与 /upload_token 的 getPicUploadToken 不同）。
 * company_id 由 Operator JWT 注入（非请求字段）。双通道：同名 query/form 与 body 等价，body 覆盖。
 */
@Schema(
		name = "EspierOssUploadTokenBody",
		description = "获取云存储上传token请求体（filetype 必填；group/filename 可选）")
public class EspierOssUploadTokenBodyDoc {

	@Schema(
			description = "文件存储类型（必填；file/image/videos 之一；缺失/空白 → 嵌入 422「不支持的文件存储类型」，"
					+ "其它值 → 「不支持的文件存储类型{t}」；分别对应通用文件/图片/视频磁盘配置）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"file", "image", "videos"},
			example = "image")
	public String filetype;

	@Schema(description = "分组（可选；trim 后非空时作为对象键路径段 [group/]）", example = "goods")
	public String group;

	@Schema(
			description = "自定义文件名（可选；trim 后空白 → 服务端用 32 位无连字符 UUID；参与对象键基名，本端点不追加扩展名）",
			example = "test.png")
	public String filename;
}