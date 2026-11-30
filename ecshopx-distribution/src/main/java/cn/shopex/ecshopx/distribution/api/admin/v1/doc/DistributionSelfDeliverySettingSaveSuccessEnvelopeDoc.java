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
 * 仅 OpenAPI 文档；保存商家自配送配置成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * SelfDeliveryController:93）。data 恒 1 键 status=true。
 * 副作用（{@code SelfDeliverySettingReadService.setSelfDeliverySetting}）：merged（query 参数 + body）整体写 Redis
 * {@code SelfDeliverySetting:{sha1(companyId)}:{JWT distributor_id 后缀}}（params 空 → "[]"）；序列化失败 → IllegalStateException → 500。
 */
@Schema(name = "DistributionSelfDeliverySettingSaveSuccessEnvelope")
public class DistributionSelfDeliverySettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public DistributionSelfDeliverySettingSaveDataDoc data;

	@Schema(name = "DistributionSelfDeliverySettingSaveData")
	public static class DistributionSelfDeliverySettingSaveDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}