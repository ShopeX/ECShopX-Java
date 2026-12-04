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
 * 仅 OpenAPI 文档；data.filter 回显（键随请求条件出现）。company_id/salesperson_type 恒有；
 * shop_id=merchant 有效店铺 ID 数组（operator_type=merchant）或 distributor_id 覆盖字符串；
 * is_valid 传值 eq / 缺省 is_valid|neq=delete；name|contains、mobile|contains 传值才出现。
 */
@Schema(name = "SalespersonSalesmansFilter")
public class SalespersonSalesmansFilterDoc {

	@Schema(description = "公司 ID（恒有）", example = "1")
	public Long company_id;

	@Schema(description = "人员类型（恒 shopping_guide）", example = "shopping_guide")
	public String salesperson_type;

	@Schema(description = "【条件键】店铺范围（merchant → Long 数组；distributor_id 传值 → 覆盖为字符串）", example = "5")
	public Object shop_id;

	@Schema(description = "【条件键：is_valid 传值】有效标记精确值", example = "true")
	public String is_valid;

	@Schema(description = "【条件键：is_valid 缺省】排除值（恒 delete）", example = "delete")
	@com.fasterxml.jackson.annotation.JsonProperty("is_valid|neq")
	public String is_valid_neq;

	@Schema(description = "【条件键】姓名模糊值（对加密列 like）", example = "李四")
	@com.fasterxml.jackson.annotation.JsonProperty("name|contains")
	public String name_contains;

	@Schema(description = "【条件键】手机号模糊值（对加密列 like）", example = "139")
	@com.fasterxml.jackson.annotation.JsonProperty("mobile|contains")
	public String mobile_contains;
}
