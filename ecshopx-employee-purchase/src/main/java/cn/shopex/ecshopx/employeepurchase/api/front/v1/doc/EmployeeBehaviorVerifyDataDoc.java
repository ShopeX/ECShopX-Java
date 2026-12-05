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
 * 仅 OpenAPI 文档；passphrase_verify 上报成功 data（恒 3 键 behavior_type/verified 匹配结果/log_id；**不匹配也 200**，verified=false 且照写日志）。
 */
@Schema(name = "EmployeeBehaviorVerifyData")
public class EmployeeBehaviorVerifyDataDoc {

	@Schema(description = "恒 passphrase_verify", example = "passphrase_verify")
	public String behavior_type;

	@Schema(description = "口令是否匹配（false 仍成功响应）", example = "true")
	public Boolean verified;

	@Schema(description = "行为日志 id", example = "101")
	public Long log_id;
}
