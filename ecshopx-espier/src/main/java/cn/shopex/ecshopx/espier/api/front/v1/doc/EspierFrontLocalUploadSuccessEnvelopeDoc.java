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
 * 仅 OpenAPI 文档；H5 本地上传成功信封（标准 ApiResult）。uploadeLocalImage → uploadImportLocalRelativePath：data 恒 {image_url:相对键}（**非完整 URL**）。
 * basename=原始文件名（Content-Type 子类型未结尾时追加 .子类型），local 驱动键尾恒再追加 .png。副作用：文件字节写入本地磁盘；无 Redis 日计数（区别 upload/upload_token）、无写库。
 */
@Schema(name = "EspierFrontLocalUploadSuccessEnvelope")
public class EspierFrontLocalUploadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传结果 data（恒 1 键）")
	public EspierFrontLocalUploadData data;

	@Schema(name = "EspierFrontLocalUploadData", description = "上传结果（相对对象键，非完整 URL）")
	public static class EspierFrontLocalUploadData {

		@Schema(description = "相对对象键（[project/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{basename}.png；local 恒 .png 后缀）",
				example = "image/11/2026/12/05/5f2b9c3a1e7d4f6a8b0c2d4e6f8a0b1cphoto.png.png")
		public String image_url;
	}
}
