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

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取上传图片 token 成功信封（**标准 ApiResult**，{@code ApiResult.ok(token)}，
 * UploadImagesController.getPicUploadToken:104-111 —— **data 为 token 本体，不含 driver 键**）。
 * token 键集随部署存储驱动（{@code FileStorageService.getUploadToken}:93-134）：
 * local {domain,key}；oss {accessid,host,policy,signature,expire,callback-var,dir}（fillOssWebPostToken 先 clear，无 domain/key）；
 * aws {domain,key,url}；qiniu {domain,key,host,token,region}；cosv5 {domain,key,url}。
 * key 由 buildUploadKey（:341-360）生成：[projectName/]image/{companyId}/{日期}/[group/]{md5(时间)}{filename|UUID}。
 * 副作用：只读生成凭证（oss/aws/cosv5 凭证 1 小时有效）；无写库。
 * @Activated(routeAlias="espier.image.uploadToken.get")。
 */
@Schema(name = "EspierImageUploadTokenSuccessEnvelope")
public class EspierImageUploadTokenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "上传凭证（键集随存储驱动：local/oss/aws/qiniu/cosv5 五形态之一）",
			oneOf = {
				EspierImageUploadTokenLocalDoc.class,
				EspierImageUploadTokenOssDoc.class,
				EspierImageUploadTokenAwsDoc.class,
				EspierImageUploadTokenQiniuDoc.class,
				EspierImageUploadTokenCosDoc.class
			})
	public Object data;

	/** local 驱动：无实际 token，返回上传路径与域名供前端拼接（FileStorageService:101-104）。 */
	@Schema(name = "EspierImageUploadTokenLocal", description = "local 驱动凭证（domain + key）")
	public static class EspierImageUploadTokenLocalDoc {

		@Schema(description = "存储访问域名（local 盘 URL 基址）", example = "http://localhost:18080/storage/")
		public String domain;

		@Schema(description = "上传对象键（[projectName/]image/{companyId}/{日期}/{md5(时间)}{filename|UUID}）",
				example = "image/1/2026/12/01/abc123test.png")
		public String key;
	}

	/** oss 驱动：Web 直传表单签名（OssStorageDriver.fillOssWebPostToken:146-170，先 clear 再写入，无 domain/key）。 */
	@Schema(name = "EspierImageUploadTokenOss", description = "oss 驱动 Web 直传表单签名（7 键，无 domain/key）")
	public static class EspierImageUploadTokenOssDoc {

		@Schema(description = "OSS AccessKey ID", example = "LTAI5tExample")
		public String accessid;

		@Schema(description = "直传表单提交地址（bucket.endpoint）", example = "https://bucket.oss-cn-hangzhou.aliyuncs.com/")
		public String host;

		@Schema(description = "Base64 编码的 Post Policy（1 小时有效；大小上限 1048576000 字节；key 前缀匹配）", example = "eyJleHBpcmF0aW9uIjoi...")
		public String policy;

		@Schema(description = "Post 签名", example = "abc123signature=")
		public String signature;

		@Schema(description = "过期时间（Unix 秒，生成时刻 +3600）", example = "1700003600")
		public Long expire;

		@JsonProperty("callback-var")
		@Schema(name = "callback-var", description = "回调自定义变量（固定空数组 []）")
		public List<Object> callbackVar;

		@Schema(description = "上传对象键（完整 key，非仅前缀）", example = "image/1/2026/12/01/abc123test.png")
		public String dir;
	}

	/** aws 驱动：预签名 PUT URL（FileStorageService:109-114，3600 秒）。 */
	@Schema(name = "EspierImageUploadTokenAws", description = "aws 驱动凭证（domain + key + 预签名 url）")
	public static class EspierImageUploadTokenAwsDoc {

		@Schema(description = "存储访问域名（aws 盘 URL 基址）", example = "https://bucket.s3.amazonaws.com/")
		public String domain;

		@Schema(description = "上传对象键", example = "image/1/2026/12/01/abc123test.png")
		public String key;

		@Schema(description = "预签名 PUT 上传 URL（1 小时有效）", example = "https://bucket.s3.amazonaws.com/image/1/...?X-Amz-Signature=...")
		public String url;
	}

	/** qiniu 驱动：上传 token（QiniuStorageDriver.fillQiniuUploadTokenFields:82-93；region 空白 → 422「image配置文件错误」）。 */
	@Schema(name = "EspierImageUploadTokenQiniu", description = "qiniu 驱动凭证（domain/key/host/token/region）")
	public static class EspierImageUploadTokenQiniuDoc {

		@Schema(description = "存储访问域名（配置 domain；未配置为空串）", example = "https://cdn.example.com/")
		public String domain;

		@Schema(description = "上传对象键", example = "image/1/2026/12/01/abc123test.png")
		public String key;

		@Schema(description = "七牛上传入口（按 region 映射，如 https://upload.qiniup.com）", example = "https://upload.qiniup.com")
		public String host;

		@Schema(description = "七牛上传凭证（Auth.uploadToken(bucket, key)）", example = "ak:encodedSign:encodedPolicy")
		public String token;

		@Schema(description = "存储区域（如 z0/z1/z2/na0/as0/cn-east-2/cn-north-1）", example = "z0")
		public String region;
	}

	/** cosv5 驱动：预签名 PUT URL（CosStorageDriver.fillCosUploadToken:88-100，3600 秒）。 */
	@Schema(name = "EspierImageUploadTokenCos", description = "cosv5 驱动凭证（domain + key + 预签名 url）")
	public static class EspierImageUploadTokenCosDoc {

		@Schema(description = "存储访问域名（配置 cdn，否则 bucket.cos.region.myqcloud.com）", example = "https://bucket.cos.ap-guangzhou.myqcloud.com/")
		public String domain;

		@Schema(description = "上传对象键", example = "image/1/2026/12/01/abc123test.png")
		public String key;

		@Schema(description = "预签名 PUT 上传 URL（1 小时有效）", example = "https://bucket.cos.ap-guangzhou.myqcloud.com/image/1/...?sign=...")
		public String url;
	}
}