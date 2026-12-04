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
 * 仅 OpenAPI 文档；my 类型重复启用 data（**成功信封 code=200 内嵌失败**：status=false + message + status_code=422，恒 3 键）。
 */
@Schema(name = "WechatCustomizePageCreateDup")
public class WechatCustomizePageCreateDupDoc {

	@Schema(description = "固定 false", example = "false")
	public Boolean status;

	@Schema(description = "固定文案", example = "已经有启用的模版")
	public String message;

	@Schema(description = "固定 422（外层仍 code=200）", example = "422")
	public Integer status_code;
}
