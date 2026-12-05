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
 * 仅 OpenAPI 文档；H5 上传图片成功信封（标准 ApiResult）。FrontWxappEspierUploadImageService.uploadImage：data 恒 {url}。
 * claims.company_id 真值时对象键含 companyId 前缀，否则无前缀。副作用：Redis uploadImageNum:{companyId}:{userId} 日计数 +1（TTL 86400s，上限缺省 10）+ 文件字节写入 image 盘；无写库。
 */
@Schema(name = "EspierFrontUploadImageSuccessEnvelope")
public class EspierFrontUploadImageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "上传结果 data（恒 1 键）")
	public EspierFrontUploadImageData data;

	@Schema(name = "EspierFrontUploadImageData", description = "上传结果（公开 URL）")
	public static class EspierFrontUploadImageData {

		@Schema(description = "图片公开 URL（image 盘 url(objectKey)；objectKey=[companyId/]yyyy/MM/dd/md5(时间)md5(内容).ext）",
				example = "https://cdn.example.com/11/2026/12/05/9e107d9d372bb6826bd81d3542a419d6e4b0f1a2c3d4e5f6a7b8c9d0e1f2a3b4.png")
		public String url;
	}
}
