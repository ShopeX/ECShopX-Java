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
 * 仅 OpenAPI 文档；获取云存储上传token成功信封（**标准 ApiResult**，{@code ApiResult.ok(result)}，
 * UploadImagesController.getUploadToken（/oss_upload_token））。data 恒 2 键 driver/token，证据：
 * {@code FileStorageService.getUploadToken}：按部署存储驱动生成凭证，**五驱动均可成功**（本端点不写字节）：
 * local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（fillOssWebPostToken 先 clear，无 domain/key）；
 * aws {domain,key,url}；qiniu {domain,key,host,token,region}（region 空白 → 422「{fileType}配置文件错误」）；cosv5 {domain,key,url}。
 * token 形态复用 {@link EspierImageUploadTokenSuccessEnvelopeDoc} 的五个嵌套 schema。
 * 对象键 [projectName/]{fileType}/{companyId}/{yyyy/MM/dd}/[group/]{md5(时间)}{UUID}（不追加扩展名；filename 不入键）。
 * 副作用：只读生成凭证（oss/aws/cosv5 凭证 1 小时有效）；无写库、无存储写入。
 * @Activated(routeAlias="espier.oss.uploadToken.get")。
 */
@Schema(name = "EspierOssUploadTokenSuccessEnvelope")
public class EspierOssUploadTokenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传凭证结果（恒 2 键 driver/token）")
	public EspierOssUploadTokenDataDoc data;

	@Schema(name = "EspierOssUploadTokenData")
	public static class EspierOssUploadTokenDataDoc {

		@Schema(
				description = "存储驱动名（部署配置决定；五形态之一）",
				allowableValues = {"local", "oss", "aws", "qiniu", "cosv5"},
				example = "oss")
		public String driver;

		@Schema(
				description = "上传凭证（键集随存储驱动：local/oss/aws/qiniu/cosv5 五形态之一；oss/aws/cosv5 凭证 1 小时有效）",
				oneOf = {
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenLocalDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenOssDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenAwsDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenQiniuDoc.class,
					EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenCosDoc.class
				})
		public Object token;
	}
}