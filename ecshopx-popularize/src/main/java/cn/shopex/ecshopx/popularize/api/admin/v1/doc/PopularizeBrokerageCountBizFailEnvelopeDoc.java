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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取佣金统计参数失败信封（HTTP 仍 200）：
 * user_id/distributor_id 非空白但非 ^\d+$ / 超 long → BadRequestException，
 * 方法级 DINGO_400 → GlobalExceptionHandler.dingoStyleError(msg, 400)
 * → {@code {"data":{message,status_code:400}}}（**嵌入 400 非 422**）。
 * message：user_id 格式错误 / distributor_id 格式错误。
 */
@Schema(
		name = "PopularizeBrokerageCountBizFailEnvelope",
		description = "参数格式失败（HTTP 200，data.status_code=400）")
public class PopularizeBrokerageCountBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeBrokerageCountBizFailDataDoc data;

	@Schema(name = "PopularizeBrokerageCountBizFailData")
	public static class PopularizeBrokerageCountBizFailDataDoc {

		@Schema(description = "错误文案：user_id 格式错误 / distributor_id 格式错误", example = "user_id 格式错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}