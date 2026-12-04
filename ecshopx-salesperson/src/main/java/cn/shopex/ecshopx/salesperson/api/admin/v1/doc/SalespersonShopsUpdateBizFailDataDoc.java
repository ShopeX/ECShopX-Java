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
 * 仅 OpenAPI 文档；更新门店人员业务/参数失败 data（message + status_code，无 code 键）。
 * status_code：422（默认）或 **403（JWT 范围越界）**。
 */
@Schema(name = "SalespersonShopsUpdateBizFailData")
public class SalespersonShopsUpdateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：请填写必填信息（salespersonId 空白/≤0；name/mobile 空白或两类 ID 均空）/ salespersonId・shop_id・distributor_id 格式错误 /"
			+ " 不可同时选择门店和店铺 / 更新的人员不存在（id+company+type 查无）/ 当前手机号已经已绑定为管理员・为核销员（原文叠字）/"
			+ " 未查询到更新数据（UPDATE 0 行）/ 门店权限不足・店铺权限不足（**嵌入 403**）",
			example = "更新的人员不存在")
	public String message;

	@Schema(description = "嵌入状态码：422（默认）或 403（范围越界）；HTTP 仍为 200", example = "422")
	public Integer status_code;
}
