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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存基础设置业务失败信封（HTTP 仍 200）：
 * BadRequest → GlobalExceptionHandler DINGO_422（SettingController 无局部 Advice）→
 * {@code {"data":{message,status_code:422}}}。
 * message：物流费用必选 / 积分商城汇率设置必填。
 */
@Schema(
		name = "PointsmallSettingSaveBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointsmallSettingSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointsmallSettingSaveBizFailDataDoc data;

	@Schema(name = "PointsmallSettingSaveBizFailData")
	public static class PointsmallSettingSaveBizFailDataDoc {

		@Schema(description = "错误文案：物流费用必选 / 积分商城汇率设置必填", example = "物流费用必选")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}