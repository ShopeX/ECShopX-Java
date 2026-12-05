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
 * 仅 OpenAPI 文档；H5 上传图片 multipart 请求（方法签名仅 HttpServletRequest，MultipartHttpServletRequest.getFile("file") 读取；无其他入参）。
 * 校验（全 422）：日配额（先增后校验）→ file 缺失 Upload File Error → >50MB 图片上传最大为50M → 扩展名白名单 jpg/jpeg/png（仅支持jpg，jpeg，png图片的上传）→ 写入失败 上传失败。
 */
@Schema(name = "EspierFrontUploadImageBody", description = "上传图片 multipart（仅 file part）")
public class EspierFrontUploadImageBodyDoc {

	@Schema(type = "string", format = "binary", description = "图片文件 part（名恒 file；缺 → 422 Upload File Error；仅 jpg/jpeg/png；≤50MB）")
	public String file;
}
