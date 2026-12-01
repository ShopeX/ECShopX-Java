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
 * 仅 OpenAPI 文档；上传本地图片成功信封（**标准 ApiResult**，{@code ApiResult.ok({image_url})}，
 * UploadImagesController.respondEspierImageUrl）。data 恒 1 键 image_url（string）。
 * 证据：{@code FileStorageService.uploadeImage} 写入成功后 buildPostUploadToken 取 token.key；
 * key 缺失/非字符串/空白 → ResourceException「上传失败」（422）。
 * 对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{basename}：
 * basename = 客户端原始文件名（未以 .MIME子类型 结尾时补一次该后缀；无原始文件名 → UUID），**不再追加扩展名**。
 * 存储写入失败（含 qiniu/cosv5 驱动 put 未实现）→ 422「上传失败」；未知驱动 → 422「请选择正确的存储系统！」。
 * @Activated(routeAlias="espier.localimage.upload")。
 */
@Schema(name = "EspierLocalImageUploadSuccessEnvelope")
public class EspierLocalImageUploadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传结果（恒 1 键 image_url）")
	public EspierLocalImageUploadDataDoc data;

	@Schema(name = "EspierLocalImageUploadData")
	public static class EspierLocalImageUploadDataDoc {

		@Schema(
				description = "上传对象键（token.key；[projectName/]{fileType}/{companyId}/{日期}/[group/]{md5(时间)}{文件名}，非完整 URL）",
				example = "image/1/2026/12/01/abc123test.png")
		public String image_url;
	}
}