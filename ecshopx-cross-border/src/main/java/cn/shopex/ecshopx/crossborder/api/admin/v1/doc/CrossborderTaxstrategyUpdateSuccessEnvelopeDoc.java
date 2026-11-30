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
 * 仅 OpenAPI 文档；税费策略修改成功信封，对应
 * {@code ApiResult.ok({status:true})}（TaxstrategyController.isUpdate）。
 * 副作用（{@code TaxstrategyUpdateService.update}:34-47）：按 id+company_id+state=1 更新
 * name/content/updated（当前秒）；更新 0 行（不存在/已删除/跨公司）→ 422 操作失败。无重名检查。
 * 操作日志写库失败吞掉；merchant_id 非数值 → 500。
 */
@Schema(name = "CrossborderTaxstrategyUpdateSuccessEnvelope")
public class CrossborderTaxstrategyUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "修改结果（恒 1 键）")
	public CrossborderTaxstrategyUpdateDataDoc data;

	@Schema(name = "CrossborderTaxstrategyUpdateData")
	public static class CrossborderTaxstrategyUpdateDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}