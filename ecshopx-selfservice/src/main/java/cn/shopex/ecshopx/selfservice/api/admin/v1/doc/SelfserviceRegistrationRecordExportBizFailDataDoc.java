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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导出报名记录业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceRegistrationRecordExportBizFailData")
public class SelfserviceRegistrationRecordExportBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请选择要导出的活动（activity_id 缺失/空白/≤0，Locale 消息）/"
			+ " activity_id 参数格式错误（非整数）/ 时间参数格式错误（start_time/end_time 成对提供但非纯数字或超 int 范围）/"
			+ " 导出有误,暂无数据导出（计数 0）/ 导出数据不能超过15000条（计数>15000）",
			example = "请选择要导出的活动")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
