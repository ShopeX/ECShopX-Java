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
 * 仅 OpenAPI 文档；删除报名活动业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceRegistrationActivityDeleteBizFailData")
public class SelfserviceRegistrationActivityDeleteBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：company_id 无效（JWT 缺失/空白/非数字/≤0）/ 无权访问该报名活动（当前公司无此 ID）/"
			+ " 无法删除该活动（外键约束冲突）", example = "无权访问该报名活动")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
