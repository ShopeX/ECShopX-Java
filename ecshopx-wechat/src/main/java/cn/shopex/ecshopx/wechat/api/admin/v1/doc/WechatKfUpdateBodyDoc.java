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
 * 仅 OpenAPI 文档；修改客服请求（**multipart/form-data**：account/nick 字段 part + avatar 文件 part；query/表单与 body 恒合并）。
 * account：String.valueOf trim 必填（空白 → 422「更改的账号必填」原文如此）；nick trim 可选；avatar 文件 part 可选（size≤0/读写失败 → 422「更新头像失败」）。
 * **nick 与 avatar 至少一项**（均无 → 422「请填写需要修改的昵称或头像」）。未知键忽略。
 * 副作用：nick 非空 → 微信 kfaccount/update（errcode!=0 仅日志仍成功）；avatar → 微信头像上传（失败 → 422）；临时文件用后即删。
 */
@Schema(name = "WechatKfUpdateBody")
public class WechatKfUpdateBodyDoc {

	@Schema(description = "客服账号（完整 kf_account；trim 必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "test1@gh_demo12345678")
	public String account;

	@Schema(description = "新昵称（trim 可选；与 avatar 至少一项）", example = "示例客服（改）")
	public String nick;

	@Schema(description = "新头像文件 part（可选；size≤0/读写失败 → 422「更新头像失败」）", type = "string", format = "binary")
	public String avatar;
}
