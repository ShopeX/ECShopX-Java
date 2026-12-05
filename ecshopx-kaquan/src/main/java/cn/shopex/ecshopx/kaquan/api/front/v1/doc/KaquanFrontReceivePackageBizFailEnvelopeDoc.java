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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 领取券包业务失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据（front receivesPackage → CardPackageReceivesPackageService / UserDiscountCardPackageGrantService）固定文案：
 * 「 卡券包ID必填」（**前导空格系源码原文**）；「未找到该卡券包信息」；「已超过限领次数」；「数据创建失败，请稍后重试」；
 * 逐券失败明细 message（优惠券已过期/优惠券已领完/该优惠券不支持前台领取/优惠券状态异常/会员等级不符合领取条件/
 * 付费会员功能未开启或不可用/付费会员等级不符合领取条件/已超过个人限领数量/已领取过该优惠券/领取优惠券失败/该优惠券已失效）。
 * package_id ≤0 走 BadRequest 嵌入 400（见 KaquanFrontReceivePackageParam400Envelope）。
 */
@Schema(
		name = "KaquanFrontReceivePackageBizFailEnvelope",
		description = "领取券包业务失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontReceivePackageBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontReceivePackageBizFailDataDoc data;

	@Schema(name = "KaquanFrontReceivePackageBizFailData")
	public static class KaquanFrontReceivePackageBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举；首条失败明细 message 透出）", example = "已超过限领次数")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}