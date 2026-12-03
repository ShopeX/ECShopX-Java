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
 * 仅 OpenAPI 文档；更新商户类型成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantSettingController.updateType:633）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（@Transactional rollbackFor=Exception，MerchantTypeUpdateService.updateMerchantType:43-111）：
 * 公司范围 selectOne 查无 → 422「数据不存在」；同父级重名（排除自身）→ 422「名称已存在」；
 * UPDATE merchant_type SET is_show/updated（+name/sort 键存在时）WHERE id AND company_id；0 行 → 422「未查询到更新数据」；
 * name 键存在时写多语言（Accept-Language 生效）；通用异常包装 → 422「更新商户类型失败」。
 * 副作用：上述 UPDATE + 多语言写入；**无操作日志**。
 * @Activated(routeAlias="merchant.type.update")。
 */
@Schema(name = "MerchantTypeUpdateSuccessEnvelope")
public class MerchantTypeUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新结果（恒 1 键）")
	public MerchantTypeUpdateDataDoc data;

	@Schema(name = "MerchantTypeUpdateData")
	public static class MerchantTypeUpdateDataDoc {

		@Schema(description = "固定布尔 true", example = "true")
		public Boolean status;
	}
}