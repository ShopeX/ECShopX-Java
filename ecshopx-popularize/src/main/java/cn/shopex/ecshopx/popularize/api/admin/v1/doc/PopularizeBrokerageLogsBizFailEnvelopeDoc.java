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
 * 仅 OpenAPI 文档；获取佣金记录参数失败信封（HTTP 仍 200）：
 * BadRequest → 方法级 DINGO_422 → GlobalExceptionHandler → {@code {"data":{message,status_code:422}}}。
 * message：分页参数错误（page 缺失/非整数/<1）/ 每页最多查询50条数据（pageSize 缺失/非整数/越界 1-50）/
 * user_id 格式错误 / distributor_id 格式错误。
 */
@Schema(
		name = "PopularizeBrokerageLogsBizFailEnvelope",
		description = "参数失败（HTTP 200，data.status_code=422）")
public class PopularizeBrokerageLogsBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeBrokerageLogsBizFailDataDoc data;

	@Schema(name = "PopularizeBrokerageLogsBizFailData")
	public static class PopularizeBrokerageLogsBizFailDataDoc {

		@Schema(description = "错误文案：分页参数错误 / 每页最多查询50条数据 / user_id 格式错误 / distributor_id 格式错误",
				example = "分页参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}