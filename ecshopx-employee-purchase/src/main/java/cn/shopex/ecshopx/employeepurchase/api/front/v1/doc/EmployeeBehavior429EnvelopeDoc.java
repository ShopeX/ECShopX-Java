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


package cn.shopex.ecshopx.employeepurchase.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；限流失败（**真实 HTTP 429 Dingo dingoStyleErrorHttp**：{data:{message,status_code:429}}，无 code 键）。同主体（登录 u{id}/访客 v{key}/IP）同活动企业 60 秒窗口 >10 次（ECX-10917，计数先增超限零流水写入）。
 */
@Schema(name = "EmployeeBehavior429Envelope")
public class EmployeeBehavior429EnvelopeDoc {

	@Schema(description = "固定文案", example = "操作过于频繁，请稍后再试")
	public String message;

	@Schema(description = "状态码，固定 429", example = "429")
	public Integer status_code;
}
