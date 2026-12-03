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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存基础设置成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantSettingController.saveBase:158）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：Redis SET settlementAgreement:{companyId}（4 键 JSON，ESCAPE_NON_ASCII；序列化/写入失败 → 422「缓存写入失败」，
 * MerchantBaseSettingSaveService.saveBase:110-134）+ 操作日志（失败吞掉）。不写 MySQL。
 * @Activated(routeAlias="merchant.basesetting.save")。
 */
@Schema(name = "MerchantBaseSettingSaveSuccessEnvelope")
public class MerchantBaseSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public MerchantBaseSettingSaveDataDoc data;

	@Schema(name = "MerchantBaseSettingSaveData")
	public static class MerchantBaseSettingSaveDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}