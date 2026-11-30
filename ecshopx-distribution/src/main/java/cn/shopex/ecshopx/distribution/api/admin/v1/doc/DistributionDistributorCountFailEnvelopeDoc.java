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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺统计 id 校验失败信封（**标准 ApiResult 包装**，{@code distributorCountDingoStyle}，
 * DistributorController:598-603/1170-1184）。HTTP 200，{code:200, msg:success, data:{message, status_code:422}}。
 * 触发：distributorId 为 null/空白/「0」/解析后 ≤0 → message 固定「请指定需要获取的经销商」。
 * 注意区别于普通 Dingo 失败信封（{@code CompanysBizFailEnvelope}，无 code/msg 外层）——激活/路由/越权失败走后者。
 */
@Schema(
		name = "DistributionDistributorCountFailEnvelope",
		description = "店铺统计 id 校验失败（ApiResult 包装，data.status_code=422）")
public class DistributionDistributorCountFailEnvelopeDoc {

	@Schema(description = "业务码，固定 200（HTTP 亦 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "错误详情")
	public DistributionDistributorCountFailDataDoc data;

	@Schema(name = "DistributionDistributorCountFailData")
	public static class DistributionDistributorCountFailDataDoc {

		@Schema(description = "错误文案，固定「请指定需要获取的经销商」", example = "请指定需要获取的经销商")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}