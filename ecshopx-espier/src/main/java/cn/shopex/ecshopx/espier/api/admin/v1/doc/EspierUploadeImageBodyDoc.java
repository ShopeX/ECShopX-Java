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
 * 仅 OpenAPI 文档；上传图片（遗留拼写路由 /uploade_image）multipart 请求体。
 * 证据：{@code UploadImagesController.uploadeImage}：与 /upload_localimage 共用 resolveEspierFileTypeForUploade
 * （filetype trim 后 null/"0" → "image"）、resolveEspierGroup 与 respondEspierImageUrl（同一 @Activated alias espier.localimage.upload）；
 * **绑定参数 newfilename 在方法体中从未读取（遗留参数，服务端忽略）**。
 * 校验/响应语义与 /upload_localimage 完全一致（见 {@link EspierLocalImageUploadSuccessEnvelopeDoc}）：
 * images 缺失 → 422「请上传图片」；file 盘恒拒；image 盘仅 jpeg/jpg/png/gif、videos 盘仅 mp4；50MB 上限；
 * 成功 data 恒 1 键 image_url（对象键）。company_id 由 Operator JWT 注入（非请求字段）。
 */
@Schema(
		name = "EspierUploadeImageBody",
		description = "上传图片 multipart 请求体（遗留路由；images 文件 part 必填；filetype/group 可选；newfilename 被忽略）")
public class EspierUploadeImageBodyDoc {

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

	@Schema(description = "遗留参数（**服务端不读取，传值被忽略**；对象键文件名段取自上传文件原始文件名）", example = "")
	public String newfilename;
}