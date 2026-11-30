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
 * 仅 OpenAPI 文档；税费策略添加成功信封，对应
 * {@code ApiResult.ok({status:true, taxstrategy_id:id})}（TaxstrategyController.isAdd）。
 * 副作用（{@code TaxstrategyAddService.add}:33-48）：插入 crossborder_taxstrategy 行
 * （state=1，created/updated 当前秒，content 为序列化 JSON 字符串）；
 * 回填 id null/≤0 → 422 操作失败（ResourceException 缺省嵌入码）。无重名检查。
 * 操作日志写库失败吞掉；merchant_id 非数值 → 500。
 */
@Schema(name = "CrossborderTaxstrategyAddSuccessEnvelope")
public class CrossborderTaxstrategyAddSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "添加结果（恒 2 键）")
	public CrossborderTaxstrategyAddDataDoc data;

	@Schema(name = "CrossborderTaxstrategyAddData")
	public static class CrossborderTaxstrategyAddDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;

		@Schema(description = "新建税费策略 id（自增回填）", example = "1")
		public Long taxstrategy_id;
	}
}