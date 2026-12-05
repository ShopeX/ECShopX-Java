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

package cn.shopex.ecshopx.espier.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 OSS 直传图片 multipart 请求（consumes multipart/form-data；@RequestParam MultipartFile file + FlexibleHttpServletParameterMap 读 filename/group）。
 * 控制器缺 file part → BadRequestException 请上传文件数据（类级 DINGO_400 → HTTP 200 嵌入 400）；file.isEmpty → 上传文件内容为空。
 * FileStorageService.upload(image,…)：MIME 主类型须 image（否则 400 上传文件只支持image格式）；大小 ≤50MB；写入失败 → 422 上传失败。
 */
@Schema(name = "EspierFrontOssUploadBody", description = "OSS 直传 multipart（file part + 2 form 字段）")
public class EspierFrontOssUploadBodyDoc {

	@Schema(type = "string", format = "binary", description = "图片文件 part（必填；空 → 嵌入 400；Content-Type 须 image/*；>50MB → 400）")
	public String file;

	@Schema(description = "文件名（可选 form 字段；空白归一 null → 对象键用 UUID）")
	public String filename;

	@Schema(description = "分组（可选 form 字段；非空时进对象键路径段）")
	public String group;
}
