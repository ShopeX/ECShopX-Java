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

package cn.shopex.ecshopx.salesperson.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；签到校验**参数失败**信封（**HTTP 仍 200**，
 * {@code {"data":{message,errors,status_code:422}}}）。
 *
 * <p>证据：token 缺失/空白时控制器**直接构造响应**（不抛异常）：
 * message「参数错误.」、errors {@code {"token":["validation.required"]}}、status_code 422。
 *
 * <p>**Redis 令牌无效不走本形态**：返回 {@code data:{status:5,msg:"二维码信息出错"}}。
 */
@Schema(
		name = "SalespersonFrontSigninValidParamFailEnvelope",
		description = "签到校验参数失败信封（HTTP 200，data.status_code=422，带 errors）")
public class SalespersonFrontSigninValidParamFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public SalespersonFrontSigninValidParamFailDataDoc data;

	@Schema(name = "SalespersonFrontSigninValidParamFailData")
	public static class SalespersonFrontSigninValidParamFailDataDoc {

		@Schema(description = "错误文案，固定「参数错误.」", example = "参数错误.")
		public String message;

		@Schema(description = "字段错误，恒 {\"token\":[\"validation.required\"]}", example = "{\"token\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}