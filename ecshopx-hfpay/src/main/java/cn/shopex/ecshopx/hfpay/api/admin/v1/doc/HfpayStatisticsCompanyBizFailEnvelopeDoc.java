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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；平台分账交易统计业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 本端点可达文案：请选择对应的日期范围（start_date/end_date 缺失/空白）；日期格式有误（非 ISO yyyy-MM-dd）。
 * countType2 内汇付配置 ResourceException 被捕获回落 0，不外抛。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayStatisticsCompanyBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayStatisticsCompanyBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayStatisticsCompanyBizFailDataDoc data;

	@Schema(name = "HfpayStatisticsCompanyBizFailData")
	public static class HfpayStatisticsCompanyBizFailDataDoc {

		@Schema(description = "错误文案：请选择对应的日期范围 / 日期格式有误", example = "请选择对应的日期范围")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}