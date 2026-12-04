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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；签到记录参数失败 data（message + **status_code 400**，无 code 键；BadRequestException 显式嵌入 400）。
 */
@Schema(name = "SalespersonSignlogsBizFailData")
public class SalespersonSignlogsBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：page 须为正整数 / pageSize 须为正整数（非数字/≤0）/ distributor_id 格式错误（非数字）/"
			+ " 时间格式须为 yyyy-MM-dd HH:mm:ss（**begin/end 须成对非空才校验**；系统时区）",
			example = "page 须为正整数")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
