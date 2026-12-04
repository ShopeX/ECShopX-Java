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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；FrontAuth 拦截器失败 data（401：Unable to authenticate user./401001；403：该账号已被禁用./403001，claims.disabled 为 true/"1"/"true"）。
 */
@Schema(name = "AdapayFrontAuthFailData")
public class AdapayFrontAuthFailDataDoc {

	@Schema(description = "错误文案（401 或 403 固定）", example = "Unable to authenticate user.")
	public String message;

	@Schema(description = "业务码（401001 未认证 / 403001 已禁用）", example = "401001")
	public Integer code;

	@Schema(description = "状态码（401 或 403，与真实 HTTP 一致）", example = "401")
	public Integer status_code;
}
