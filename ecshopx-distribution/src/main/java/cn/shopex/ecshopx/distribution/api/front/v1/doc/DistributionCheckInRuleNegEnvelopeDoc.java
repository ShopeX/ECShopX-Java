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
 * 仅 OpenAPI 文档；验证进店规则未命中/异常响应（**非标准 ApiResult：{status:false,msg,data:[]}**）。两种来源：会员无专属导购 → msg=用户没有专属导购；**Port 任何异常被 controller catch → msg=异常原文**（请先登录（user_id≤0）/ 导购员不存在 / 导购员失效 / 店铺不存在 / 店铺失效 / 其他运行时异常 message，null → 空串）。data 恒 []。
 */
@Schema(name = "DistributionCheckInRuleNegEnvelope")
public class DistributionCheckInRuleNegEnvelopeDoc {

	@Schema(description = "恒 false", example = "false")
	public Boolean status;

	@Schema(description = "原因文案（用户没有专属导购 或 异常原文）", example = "用户没有专属导购")
	public String msg;

	@Schema(description = "恒空数组")
	public java.util.List<Object> data;
}
