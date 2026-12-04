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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；上传图文内图片请求（**multipart/form-data**，仅 file 文件 part）。
 * 非 multipart / file 缺失/空 → 422「缺少上传文件」；size≤0 → 422「上传图片失败」。
 * 副作用：临时目录落盘（用后即删）→ 微信 media/uploadimg（图文正文图片，不占素材库额度）。
 */
@Schema(name = "WechatNewsImageBody")
public class WechatNewsImageBodyDoc {

	@Schema(description = "图片文件 part（必填）", requiredMode = Schema.RequiredMode.REQUIRED, type = "string", format = "binary")
	public String file;
}
