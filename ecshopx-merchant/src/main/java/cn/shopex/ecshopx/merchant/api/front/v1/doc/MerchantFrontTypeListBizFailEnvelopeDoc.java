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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 商户类型列表业务失败信封（**HTTP 仍 200**，双路径）：
 * ResourceException → 类级 DINGO → {"data":{message,status_code:422}}——
 * 当前页数为大于0的整数（page 缺失/非法/<1）/ 每页数量为1-50的整数（page_size 缺失/非法/超界）；
 * BadRequestException → DINGO_400 → {"data":{message:无效的 parent_id,status_code:400}}（负数/非整数）。
 * 鉴权：**商户 JWT 过滤器**（非分组默认 FrontToken）失败 → 真实 401 Dingo 401001。
 */
@Schema(
		name = "MerchantFrontTypeListBizFailEnvelope",
		description = "商户类型列表业务失败信封（HTTP 200，data.status_code=422/400）")
public class MerchantFrontTypeListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontTypeListBizFailDataDoc data;

	@Schema(name = "MerchantFrontTypeListBizFailData")
	public static class MerchantFrontTypeListBizFailDataDoc {

		@Schema(description = "错误文案：当前页数为大于0的整数 / 每页数量为1-50的整数（422）/ 无效的 parent_id（400）", example = "当前页数为大于0的整数")
		public String message;

		@Schema(description = "嵌入状态码（HTTP 仍为 200）：422 分页参数 / 400 parent_id", example = "422")
		public Integer status_code;
	}
}
