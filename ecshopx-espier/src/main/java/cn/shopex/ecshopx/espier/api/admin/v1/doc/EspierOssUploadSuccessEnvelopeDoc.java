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
 * 仅 OpenAPI 文档；OSS直传文件成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * UploadImagesController.ossUpload）。data 恒 2 键 driver/token，证据：
 * {@code FileStorageService.upload(MultipartFile)}：写入成功后 {@code buildPostUploadToken} 生成凭证。
 * **成功仅可能出现在 local/oss/aws 驱动**：qiniu/cosv5 驱动 put 未实现（抛 StorageException）→ 422「上传失败」，
 * 故 token 形态复用 {@link EspierImageUploadTokenSuccessEnvelopeDoc} 的 local/oss/aws 三形态：
 * local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（无 domain/key）；aws {domain,key,url}。
 * 对象键：[projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(yyyyMMddHHmmss Asia/Shanghai)}{UUID}（filename 不入键），
 * local 恒追加 .png，其它驱动追加上传文件扩展名（originalFilename 或 Content-Type 子类型，小写，可能为空）。
 * 副作用：文件字节写入存储（local 磁盘 / OSS putObject / AWS S3 putObject）；无写库。
 * @Activated(routeAlias="espier.oss.upload")。
 */
@Schema(name = "EspierOssUploadSuccessEnvelope")
public class EspierOssUploadSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传结果（恒 2 键 driver/token）")
	public EspierOssUploadDataDoc data;

	@Schema(name = "EspierOssUploadData")
	public static class EspierOssUploadDataDoc {

		@Schema(
				description = "存储驱动名（成功仅 local/oss/aws；qiniu/cosv5 驱动写入未实现，恒 422「上传失败」）",
				allowableValues = {"local", "oss", "aws"},
				example = "oss")
		public String driver;

		@Schema(
				description = "上传凭证（键集随存储驱动：local/oss/aws 三形态之一；oss/aws 凭证 1 小时有效）",
				oneOf = {
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenLocalDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenOssDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenAwsDoc.class
				})
		public Object token;
	}
}