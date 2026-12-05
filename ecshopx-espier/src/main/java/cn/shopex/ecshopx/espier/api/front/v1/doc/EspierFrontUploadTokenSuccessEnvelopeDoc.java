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

import cn.shopex.ecshopx.espier.api.admin.v1.doc.EspierImageUploadTokenSuccessEnvelopeDoc;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 图片上传凭证成功信封（标准 ApiResult）。data 恒 2 键 driver/token（FileStorageService.getUploadToken 直出，
 * 区别 admin 凭证端点 data 为 token 本体）。token 五形态复用 admin EspierImageUploadTokenSuccessEnvelope 嵌套类。
 * **与 OSS 直传不同：仅生成凭证不写入存储，qiniu/cosv5 也可成功**。
 * 副作用：Redis uploadImageNum:{companyId}:{userId} 日计数 +1（TTL 86400s；上限 USER_UPLOAD_IMAGE_NUM 缺省 10，超限 → 422 今日图片上传超过限制）。
 */
@Schema(name = "EspierFrontUploadTokenSuccessEnvelope")
public class EspierFrontUploadTokenSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "凭证结果（恒 2 键 driver/token）")
	public EspierFrontUploadTokenData data;

	@Schema(name = "EspierFrontUploadTokenData", description = "凭证结果（driver + token 五形态）")
	public static class EspierFrontUploadTokenData {

		@Schema(description = "存储驱动名（local/oss/aws/qiniu/cosv5；仅生成凭证不写入，五驱动均可成功）",
				allowableValues = {"local", "oss", "aws", "qiniu", "cosv5"}, example = "oss")
		public String driver;

		@Schema(description = "上传凭证（键集随驱动五形态；oss/aws/cosv5 凭证 1 小时有效）",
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
