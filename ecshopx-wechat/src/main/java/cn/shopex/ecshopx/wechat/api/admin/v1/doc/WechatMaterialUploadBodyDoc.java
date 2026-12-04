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
 * 仅 OpenAPI 文档；上传素材请求（**multipart/form-data**，Content-Type 非 multipart → 422「缺少上传文件」）。
 * type：@RequestParam 必填（缺失 → 真实 400 参数缺失；trim lowercase 后仅 image/thumb/video/voice，否则 422「素材类型不正确」）。
 * file：文件 part（缺失/空 → 422「缺少上传文件」；size≤0 → 422「上传素材失败」）。
 * is_temp：仅字符串「true」（trim）→ 临时素材（media/upload）；否则永久（material/add_material）。**临时+video → 422 长文案**（临时接口无标题简介）。
 * title/description：仅**永久 video** 用于 description JSON {title,introduction}（null → 空串）；其他类型忽略。
 * 副作用：临时目录落盘（用后即删）→ 微信上传接口；响应剔除 errcode/errmsg 原样透传。
 */
@Schema(name = "WechatMaterialUploadBody")
public class WechatMaterialUploadBodyDoc {

	@Schema(description = "素材类型（必填；trim lowercase 仅 image/thumb/video/voice）", requiredMode = Schema.RequiredMode.REQUIRED, example = "image")
	public String type;

	@Schema(description = "素材文件 part（必填；缺失/空 → 422「缺少上传文件」；size≤0 → 422「上传素材失败」）", requiredMode = Schema.RequiredMode.REQUIRED, type = "string", format = "binary")
	public String file;

	@Schema(description = "是否临时素材（仅「true」→ 临时；临时+video → 422）", example = "false")
	public String is_temp;

	@Schema(description = "视频标题（仅永久 video 用；null → 空串）", example = "示例视频")
	public String title;

	@Schema(description = "视频简介（仅永久 video 用，作 introduction；null → 空串）", example = "示例视频简介")
	public String description;
}
