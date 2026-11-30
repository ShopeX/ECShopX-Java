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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；短信启用状态获取成功信封，对应运行时
 * {@code ApiResult.ok(Map.of("aliyunsms_status", status))}（data 固定单键 aliyunsms_status）。
 */
@Schema(name = "AliyunsmsStatusGetSuccessEnvelope")
public class AliyunsmsStatusGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "短信开关状态")
	public AliyunsmsStatusGetDataDoc data;

	@Schema(name = "AliyunsmsStatusGetData")
	public static class AliyunsmsStatusGetDataDoc {

		@Schema(
				description = "短信是否启用（Redis aliyunsms:status: 哈希 sha1(company_id) 字段 ==\"true\" 才为 true；未设置 false）",
				example = "true")
		public Boolean aliyunsms_status;
	}
}