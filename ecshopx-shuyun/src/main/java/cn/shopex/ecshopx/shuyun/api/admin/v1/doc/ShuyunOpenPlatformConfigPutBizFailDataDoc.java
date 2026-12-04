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


package cn.shopex.ecshopx.shuyun.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；数云配置保存业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ShuyunOpenPlatformConfigPutBizFailData")
public class ShuyunOpenPlatformConfigPutBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：无配置记录，请先保存应用凭据。/ 无配置记录，无法变更启用状态；请先保存应用凭据。/无配置记录，无法写入 access_token；请先保存应用凭据或在库中建立 company 配置行。/库中缺少 app_id 或 app_secret，无法写入 access_token；请先保存应用凭据。/须先获取有效 access_token 后再开启数云同步。/ access_token 已过期，请先刷新 token 后再开启数云同步。",
			example = "须先获取有效 access_token 后再开启数云同步。")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
