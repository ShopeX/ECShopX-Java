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

package cn.shopex.ecshopx.popularize.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；提现列表分页参数失败信封（**HTTP 仍 200**，popularize front 类级
 * {@code @DingoResponse(resource = DINGO)} → {@code dingoStyleError(msg, embedded ?? 422)}
 * → {@code {"data":{message,status_code:422}}}，无 code/msg 键）。
 *
 * <p>可证文案（BrokerageController.getCashWithdrawalList 直接抛 ResourceException）：
 * <ul>
 *   <li>分页参数错误 —— page 缺失/空白/非整数/&lt;1</li>
 *   <li>每页最多查询50条数据 —— pageSize 缺失/空白/非整数/&lt;1/&gt;50</li>
 * </ul>
 */
@Schema(
		name = "PopularizeFrontCashWithdrawalListBizFailEnvelope",
		description = "提现列表分页参数失败信封（HTTP 200，data.status_code=422）")
public class PopularizeFrontCashWithdrawalListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeFrontCashWithdrawalListBizFailDataDoc data;

	@Schema(name = "PopularizeFrontCashWithdrawalListBizFailData")
	public static class PopularizeFrontCashWithdrawalListBizFailDataDoc {

		@Schema(description = "错误文案（分页参数错误 / 每页最多查询50条数据）", example = "分页参数错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}