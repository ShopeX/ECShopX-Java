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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新会员卡设置必填校验失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code MemberCardSetService.validateRequired} 抛 BadRequestException（缺失项文案以「，」拼接，无 fieldErrors）；
 * 本控制器**不在** DiscountCardControllerExceptionAdvice assignableTypes 内，经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(badRequest=DINGO_422) 分支 → {"data":{message,status_code:422}}（**无 errors 键**）。
 * 文案项：商户名称必填 / 商户logo必传 / 会员卡名称必填 / 会员卡背景颜色必填 / 会员卡code类型必选。
 */
@Schema(
		name = "MemberCardSetValidationFail",
		description = "必填校验失败包装信封（HTTP 200，data.status_code=422；全局 Dingo DINGO_422；无 errors 键）")
public class MemberCardSetValidationFailDoc {

	@Schema(description = "错误详情")
	public MemberCardSetValidationFailDataDoc data;

	@Schema(name = "MemberCardSetValidationFailData")
	public static class MemberCardSetValidationFailDataDoc {

		@Schema(
				description = "错误文案（缺失项以「，」拼接）：商户名称必填 / 商户logo必传 / 会员卡名称必填 / 会员卡背景颜色必填 / 会员卡code类型必选",
				example = "商户名称必填，会员卡名称必填")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}