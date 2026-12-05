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


package cn.shopex.ecshopx.distribution.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；验证进店规则命中响应（**非标准 ApiResult：{status:true,msg:成功,data:{3 键}}**，controller 直接返回 Port map）。
 */
@Schema(name = "DistributionCheckInRuleOkEnvelope")
public class DistributionCheckInRuleOkEnvelopeDoc {

	@Schema(description = "恒 true", example = "true")
	public Boolean status;

	@Schema(description = "恒 成功", example = "成功")
	public String msg;

	@Schema(description = "命中信息（3 键）")
	public DistributionCheckInRuleSuccessDataDoc data;
}
