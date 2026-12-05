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
 * 仅 OpenAPI 文档；H5 领取券包成功信封（标准 ApiResult，front UserDiscountController.receivesPackage）。
 * 证据：{@code CardPackageReceivesPackageService.receivesPackage}（from 固定 "template"）——
 * 限领校验（已领次数≥limit_count → 422 已超过限领次数）→ 逐券预检 → INSERT 领取记录/明细 → 逐券发放 →
 * assertReceiveSucceeded（receive_status 非成功 → 422 首条失败明细 message 或兜底文案）。
 * 全部通过才返回；控制器恒 data={status:true}。失败一律嵌入 422/400，无软失败形态。
 */
@Schema(name = "KaquanFrontReceivePackageSuccessEnvelope")
public class KaquanFrontReceivePackageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "领取结果")
	public KaquanFrontReceivePackageDataDoc data;

	@Schema(name = "KaquanFrontReceivePackageData")
	public static class KaquanFrontReceivePackageDataDoc {

		@Schema(description = "恒 true（失败走嵌入 422/400）", example = "true")
		public Boolean status;
	}
}