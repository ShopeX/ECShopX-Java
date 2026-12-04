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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新资源位参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "ResourceLevelUpdateBizFailData")
public class ResourceLevelUpdateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：资源位名称必填・简介必填・服务项目必填・服务项目格式错误（批内多错误全角「，」连接，无尾逗号）/"
			+ " resourceLevelId 格式错误（非空白非数字）",
			example = "资源位名称必填，简介必填，服务项目必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
