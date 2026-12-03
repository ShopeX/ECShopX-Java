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

package cn.shopex.ecshopx.point.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；积分调整业务失败信封（HTTP 仍 200）：
 * BadRequest → 控制器局部 @ExceptionHandler（PointMemberController:171-185）；
 * Resource → GlobalExceptionHandler（类级 DINGO，嵌入缺省 422）。均 {@code {"data":{message,status_code:422}}}。
 * message：会员ID必填 / 调整类型必填 / 积分必填 / 可调整积分最大为9999999 / 未查询到相关会员信息 / 积分不足 /
 * 达摩CRM积分变更失败（或第三方异常原文透传）。
 */
@Schema(
		name = "PointAdjustmentBizFailEnvelope",
		description = "业务失败（HTTP 200，data.status_code=422）")
public class PointAdjustmentBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PointAdjustmentBizFailDataDoc data;

	@Schema(name = "PointAdjustmentBizFailData")
	public static class PointAdjustmentBizFailDataDoc {

		@Schema(description =
				"错误文案：会员ID必填 / 调整类型必填 / 积分必填 / 可调整积分最大为9999999 / 未查询到相关会员信息 / 积分不足 /"
						+ " 达摩CRM积分变更失败（或第三方原文）",
				example = "积分不足")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}