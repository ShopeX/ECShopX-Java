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
 * 仅 OpenAPI 文档；添加门店人员业务/参数失败 data（message + status_code，无 code 键）。
 * status_code：422（互斥/必填/绑定/格式）或 **403（JWT 范围越界 ForbiddenException）**。
 */
@Schema(name = "SalespersonShopsCreateBizFailData")
public class SalespersonShopsCreateBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：不可同时选择门店和店铺 / 请填写必填信息（name/mobile 空白或两类 ID 均空）/"
			+ " 当前手机号已经已绑定为管理员・当前手机号已经已绑定为核销员（**原文叠字**）/ shop_id・distributor_id 格式错误 /"
			+ " 门店权限不足・店铺权限不足（**嵌入 403**，JWT shop_ids/distributor_ids 范围越界）",
			example = "不可同时选择门店和店铺")
	public String message;

	@Schema(description = "嵌入状态码：422（默认）或 403（范围越界）；HTTP 仍为 200", example = "422")
	public Integer status_code;
}
