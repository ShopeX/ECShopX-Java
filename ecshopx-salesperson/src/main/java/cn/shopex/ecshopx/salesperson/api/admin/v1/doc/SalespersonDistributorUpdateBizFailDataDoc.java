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
 * 仅 OpenAPI 文档；更新店铺导购员业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SalespersonDistributorUpdateBizFailData")
public class SalespersonDistributorUpdateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：更新的人员不存在（salesmanId 非数字/查无/非 shopping_guide）/"
			+ " 当前手机号已经已绑定（同店他人占用，**原文叠字**）/ distributor_id 格式错误（非数字）/ 未查询到更新数据（UPDATE 0 行）",
			example = "更新的人员不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
