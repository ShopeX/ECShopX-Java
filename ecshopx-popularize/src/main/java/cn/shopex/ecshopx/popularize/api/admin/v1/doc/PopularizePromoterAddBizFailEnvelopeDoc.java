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
 * 仅 OpenAPI 文档；指定顶级推广员业务失败信封（HTTP 仍 200）：
 * Resource → 类级 DINGO（嵌入缺省 422）→ {@code {"data":{message,status_code:422}}}。
 * message：当前手机号还不是会员 / 参数错误（user_id 缺失/非法）/ 推广员身份ID错误（OEM）/ 推广员身份错误 /
 * 上级推广员信息错误 / 该用户已经是推广员 / 更新失败 / 数据异常（公司不符）。
 */
@Schema(
		name = "PopularizePromoterAddBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PopularizePromoterAddBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizePromoterAddBizFailDataDoc data;

	@Schema(name = "PopularizePromoterAddBizFailData")
	public static class PopularizePromoterAddBizFailDataDoc {

		@Schema(description =
				"错误文案：当前手机号还不是会员 / 参数错误 / 推广员身份ID错误 / 推广员身份错误 / 上级推广员信息错误 /"
						+ " 该用户已经是推广员 / 更新失败 / 数据异常",
				example = "该用户已经是推广员")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}