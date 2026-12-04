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
 * 仅 OpenAPI 文档；编辑排班类型业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "WorkShiftTypeUpdateBizFailData")
public class WorkShiftTypeUpdateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：类型名称必填・类型ID必填（批全角「，」连接无尾逗号）/ 类型ID格式错误（非数字）/ 排班类型不存在（id+company 查无）",
			example = "排班类型不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
