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
 * 仅 OpenAPI 文档；OSS直传文件 multipart 请求体（{@code @RequestParam MultipartFile file} +
 * {@code FlexibleHttpServletParameterMap.toObjectMap} 读取的 form/query 字段）。
 * 证据：{@code UploadImagesController.ossUpload}：filetype trim 后空白 → BadRequestException「文件类型必填」（类级 DINGO_422 → 嵌入 422）；
 * file 缺失 → 「上传文件内容必填」（422）；file 空字节 → 「上传文件内容为空」（嵌入 400）。
 * {@code FileStorageService.upload}：filetype 须在 {file,image,videos}（否则 ResourceException「不支持的文件存储类型{t}」422）；
 * {@code assertUploadMultipart}：filetype=file 恒拒绝（422「请上传正确格式或标准大小文件」）；
 * Content-Type 缺失/非法 → 400「mineType错误」；image 盘主类型须 image/*、videos 盘须 video/*（否则 400「上传文件只支持image/video格式」）；
 * 大小上限 50MB（EspierUploadMessages.MAX_UPLOAD_BYTES，超出 → 400「上传文件大小超出限制」）。
 * group/filename 可选（optionalTrimmedString）：参与对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{filename|UUID}；
 * filename 空白 → 32 位 UUID；非 local 驱动扩展名取上传文件 originalFilename 或 Content-Type 子类型（local 恒 .png）。
 * company_id 由 Operator JWT 注入（非请求字段）。
 */
@Schema(
		name = "EspierOssUploadBody",
		description = "OSS直传文件 multipart 请求体（file 文件 part 与 filetype 必填；group/filename 可选；实际可上传盘为 image/videos）")
public class EspierOssUploadBodyDoc {

	@Schema(
			description = "上传文件（multipart 文件 part，必填；缺失 → 嵌入 422「上传文件内容必填」；0 字节 → 嵌入 400「上传文件内容为空」；"
					+ "image 盘 Content-Type 须 image/*、videos 盘须 video/*，大小 ≤50MB）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public String file;

	@Schema(
			description = "文件存储类型（必填；file/image/videos 之一，否则嵌入 422「不支持的文件存储类型{t}」；"
					+ "**file 盘在本端点恒拒绝**（422「请上传正确格式或标准大小文件」），实际可上传 image/videos）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"file", "image", "videos"},
			example = "image")
	public String filetype;

	@Schema(description = "分组（可选；trim 后非空时作为对象键路径段 [group/]）", example = "goods")
	public String group;

	@Schema(
			description = "自定义文件名（可选；trim 后空白 → 服务端用 32 位无连字符 UUID；参与对象键基名，"
					+ "实际扩展名另取上传文件 originalFilename 或 Content-Type 子类型，local 驱动恒 .png）",
			example = "test.png")
	public String filename;
}