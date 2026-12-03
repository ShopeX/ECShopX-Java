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
 * 仅 OpenAPI 文档；删除商户类型成功信封（**标准 ApiResult**，{@code ApiResult.ok(Map.of("status", true))}，
 * MerchantSettingController.deleteType:679）。data 恒 1 键 status（布尔，固定 true）。
 * 服务（@Transactional rollbackFor=Exception，MerchantTypeDeleteService.deleteMerchantType:33-46）：
 * DELETE merchant_type WHERE company_id AND id（**公司范围**）；存在直接子类型（parent_id=该 ID）时**级联删除子类型**；
 * **不校验存在性**——repository 两删除方法恒返回 true（DELETE 0 行也成功）；「删除失败」422 仅理论路径。
 * 副作用：上述 DELETE（含级联）+ 操作日志 addLogs（log_type=operator；异常吞掉）。
 * @Activated(routeAlias="merchant.type.delete")。
 */
@Schema(name = "MerchantTypeDeleteSuccessEnvelope")
public class MerchantTypeDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public MerchantTypeDeleteDataDoc data;

	@Schema(name = "MerchantTypeDeleteData")
	public static class MerchantTypeDeleteDataDoc {

		@Schema(description = "固定布尔 true（不校验存在性，DELETE 0 行也成功）", example = "true")
		public Boolean status;
	}
}