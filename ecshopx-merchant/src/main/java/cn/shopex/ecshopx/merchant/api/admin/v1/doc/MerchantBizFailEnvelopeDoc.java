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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商户业务失败 Dingo 信封（HTTP 200），类注解 resource=DINGO（badRequest 缺省 NONE）：
 * ResourceException 经 {@code GlobalExceptionHandler.handleResourceException} 写出
 * {@code {"data":{message,status_code}}}（422 或嵌入码）。BadRequestException 不走本形态（真实 400 标准 ApiResult）。
 */
@Schema(name = "MerchantBizFailEnvelope")
public class MerchantBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantBizFailDataDoc data;

	@Schema(name = "MerchantBizFailData")
	public static class MerchantBizFailDataDoc {

		@Schema(description = "错误文案（业务失败原因）", example = "未查询到更新数据")
		public String message;

		@Schema(description = "业务状态码（HTTP 仍为 200）：422 业务失败/参数校验（嵌入码可覆盖）", example = "422")
		public Integer status_code;
	}
}