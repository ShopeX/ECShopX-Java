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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取店铺小程序码兼容失败信封（**标准 ApiResult 包装**，{@code wxaCodeDingoStyle}，
 * DistributorController:608-622/1496-1516）。HTTP 200，{code:200, msg:success, data:{message, status_code:422, errors?}}。
 * 触发：distributor_id 缺失/空白/非数字 → message 固定「获取小程序码参数出错，请检查.」+ errors.distributor_id=["validation.required"]；
 * buildWxaCodePayload 抛 ResourceException（没有开通此小程序，不能下载 / codetype 无效 / 小程序码相关）→ 同信封但**无 errors**。
 * 注意区别于普通 Dingo 失败信封（{@code CompanysBizFailEnvelope}，无 code/msg 外层）——激活/路由/越权失败走后者。
 */
@Schema(
		name = "DistributionWxaCodeFailEnvelope",
		description = "小程序码参数/取码失败（ApiResult 包装，data.status_code=422，可选 errors）")
public class DistributionWxaCodeFailEnvelopeDoc {

	@Schema(description = "业务码，固定 200（HTTP 亦 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "错误详情")
	public DistributionWxaCodeFailDataDoc data;

	@Schema(name = "DistributionWxaCodeFailData")
	public static class DistributionWxaCodeFailDataDoc {

		@Schema(
				description = "错误文案：「获取小程序码参数出错，请检查.」/ 没有开通此小程序，不能下载 / codetype 无效 / 小程序码相关错误",
				example = "获取小程序码参数出错，请检查.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;

		@Schema(description = "字段校验错误（仅 distributor_id 校验失败时出现；取码失败无此键）", nullable = true)
		public DistributionWxaCodeFailErrorsDoc errors;
	}

	@Schema(name = "DistributionWxaCodeFailErrors")
	public static class DistributionWxaCodeFailErrorsDoc {

		@ArraySchema(
				schema = @Schema(type = "string", example = "validation.required"),
				arraySchema = @Schema(description = "distributor_id 校验错误码列表"))
		public List<String> distributor_id;
	}
}