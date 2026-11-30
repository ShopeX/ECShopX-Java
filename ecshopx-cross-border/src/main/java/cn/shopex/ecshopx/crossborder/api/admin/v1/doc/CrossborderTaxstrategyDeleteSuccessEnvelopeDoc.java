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

package cn.shopex.ecshopx.crossborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；税费策略删除成功信封，对应
 * {@code ApiResult.ok({status:true})}（TaxstrategyController.isDel）。
 * 副作用（{@code TaxstrategyDeleteService.softDelete}:35-55）：按 id+company_id 查行，
 * 不存在/state null/≠1 → 422 操作失败；软删 state=-1、updated 当前秒；更新 0 行 → 422 操作失败。
 * 无商品引用检查。操作日志写库失败吞掉；merchant_id 非数值 → 500。
 */
@Schema(name = "CrossborderTaxstrategyDeleteSuccessEnvelope")
public class CrossborderTaxstrategyDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键）")
	public CrossborderTaxstrategyDeleteDataDoc data;

	@Schema(name = "CrossborderTaxstrategyDeleteData")
	public static class CrossborderTaxstrategyDeleteDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}