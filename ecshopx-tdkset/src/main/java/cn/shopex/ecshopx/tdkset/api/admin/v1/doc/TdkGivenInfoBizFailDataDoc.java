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


package cn.shopex.ecshopx.tdkset.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取 TDK 配置业务失败 data（ResourceException → message + status_code 422；HTTP 仍 200）。
 */
@Schema(name = "TdkGivenInfoBizFailData")
public class TdkGivenInfoBizFailDataDoc {

	@Schema(description = "错误文案：不存在的多语言配置,请检查 application.yml 中 langue.list 配置（langue.list 为空时）",
			example = "不存在的多语言配置,请检查 application.yml 中 langue.list 配置")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
