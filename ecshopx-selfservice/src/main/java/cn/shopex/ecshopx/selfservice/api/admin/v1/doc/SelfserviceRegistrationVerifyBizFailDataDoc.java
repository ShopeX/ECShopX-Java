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
 * 仅 OpenAPI 文档；报名记录核销业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceRegistrationVerifyBizFailData")
public class SelfserviceRegistrationVerifyBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 报名记录id不能为空 / 核销码必填 / 操作太频繁，请稍后再试（Redis 3s 防重）/报名记录不存在 / 无权访问该报名记录（跨租户，硬编码）/ 报名记录不可核销（非 passed）/ 核销码错误 / 未查询到更新数据（影响 0 行）",
			example = "核销码错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
