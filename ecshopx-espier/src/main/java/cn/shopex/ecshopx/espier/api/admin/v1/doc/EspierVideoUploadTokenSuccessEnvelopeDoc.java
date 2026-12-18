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
 * 仅 OpenAPI 文档；获取上传视频token成功信封（**标准 ApiResult**，{@code ApiResult.ok(token)}，
 * UploadImagesController.getVideoUploadToken —— **data 为 token 本体，不含 driver 键**）。
 * 固定 videos 盘（{@code FileStorageService.getUploadToken("videos", companyId, "", filename)}），
 * token 键集随部署存储驱动五形态之一（复用 {@link EspierImageUploadTokenSuccessEnvelopeDoc} 的嵌套 schema）：
 * local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（无 domain/key）；
 * aws {domain,key,url}；qiniu {domain,key,host,token,region}；cosv5 {domain,key,url}。
 * 对象键前缀为 videos/（[projectName/]videos/{companyId}/{日期}/{md5(时间)}{UUID}；filename 不入键）。
 * token 缺失/非对象 → 422「上传凭证生成失败」；未知驱动 → 422「请选择正确的存储系统！」；qiniu region 空白 → 422「videos配置文件错误」。
 * 副作用：只读生成凭证（oss/aws/cosv5 凭证 1 小时有效）；无写库。
 * @Activated(routeAlias="espier.image.uploadToken.get"，与 /upload_token 共用)。
 */
@Schema(name = "EspierVideoUploadTokenSuccessEnvelope")
public class EspierVideoUploadTokenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "视频上传凭证（键集随存储驱动：local/oss/aws/qiniu/cosv5 五形态之一；对象键前缀 videos/）",
			oneOf = {
				EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenLocalDoc.class,
				EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenOssDoc.class,
				EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenAwsDoc.class,
				EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenQiniuDoc.class,
				EspierImageUploadTokenSuccessEnvelopeDoc.EspierImageUploadTokenCosDoc.class
			})
	public Object data;
}