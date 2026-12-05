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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 门店详情失败 data：path 校验（BadRequest fieldErrors → 局部 handler errors 信封 422 获取门店详情出错.：wx_shop_id → validation.required/integer/min.numeric）；资源包行缺失（Resource 422 resource_id={id}的资源包不存在！，无 errors）。
 */
@Schema(name = "CompanysH5WxShopsDetailFailData")
public class CompanysH5WxShopsDetailFailDataDoc {

	@Schema(description = "错误文案（固定或动态 id）", example = "获取门店详情出错.")
	public String message;

	@Schema(description = "嵌入状态码，固定 422", example = "422")
	public Integer status_code;

	@Schema(description = "字段错误（**条件键：path 校验分支**）", example = "{\"wx_shop_id\":[\"validation.integer\"]}")
	public java.util.Map<String, java.util.List<String>> errors;
}
