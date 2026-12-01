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
 * 仅 OpenAPI 文档；上传本地图片 multipart 请求体（{@code @RequestParam MultipartFile images} +
 * {@code FlexibleHttpServletParameterMap.toObjectMap} 读取的 query/form 字段；方法绑定的 filetype/group 参数实际未用）。
 * 证据：{@code UploadImagesController.uploadLocalImage} → resolveEspierFileTypeForUploade（filetype trim 后 null/"0" → "image"）
 * → respondEspierImageUrl（images 缺失 → ResourceException「请上传图片」422）→ {@code FileStorageService.uploadeImage}：
 * filetype 须在 {file,image,videos}（否则 422「不支持的文件存储类型{t}」）；assertEspierUploadeImageMultipart（THROW_RESOURCE）：
 * file 盘恒拒（422「不支持的文件存储类型file」）；Content-Type 缺失/非法 → 422「不支持的图片存储类型」；
 * image 盘仅 image/jpeg|jpg|png|gif、videos 盘仅 video/mp4（否则 422「不支持的图片存储类型{mime}」）；
 * 大小 >50MB → 422 i18n「图片上传最大为50M」。group 可选（对象键路径段）。
 * company_id 由 Operator JWT 注入（非请求字段）。
 */
@Schema(
		name = "EspierLocalImageUploadBody",
		description = "上传本地图片 multipart 请求体（images 文件 part 必填；filetype/group 可选；实际可上传盘为 image/videos）")
public class EspierLocalImageUploadBodyDoc {

	@Schema(
			description = "图片/视频文件（multipart 文件 part，必填；缺失 → 嵌入 422「请上传图片」；"
					+ "image 盘 Content-Type 须 image/jpeg|jpg|png|gif，videos 盘须 video/mp4；大小 ≤50MB）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			type = "string",
			format = "binary")
	public String images;

	@Schema(
			description = "文件存储类型（可选；trim 后 null 或 \"0\" → image；须在 {file,image,videos}，"
					+ "**file 盘恒拒绝**（422「不支持的文件存储类型file」），实际可上传 image/videos）",
			allowableValues = {"file", "image", "videos"},
			example = "image")
	public String filetype;

	@Schema(description = "分组（可选；trim 后非空时作为对象键路径段 [group/]）", example = "goods")
	public String group;
}