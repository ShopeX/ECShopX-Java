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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；云店留资创建成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}（OperatorsController:1626）。
 * 副作用（{@code OperatorsYdleadsService.createYdleadsData}:36-52 +
 * {@code PrismIshopexFacade.opaYdleadsCreate}:42-58）：
 * 按 company_id + operator_type=admin 查运营账号；**查无 → 静默跳过仍 success**；
 * 命中则 Prism /opa/ydleads/create 签名表单（shopexid=passport_uid、entid=eid + 4 字段）；
 * **Prism 未配置/调用异常全部吞掉（log.warn）仍 success**——status=true 不保证留资已送达。
 */
@Schema(name = "CompanysYdleadsCreateSuccessEnvelope")
public class CompanysYdleadsCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "受理结果（恒 1 键）")
	public CompanysYdleadsCreateDataDoc data;

	@Schema(name = "CompanysYdleadsCreateData")
	public static class CompanysYdleadsCreateDataDoc {

		@Schema(description = "固定 true（admin 查无/Prism 未配置/调用失败均仍 true，不保证留资送达）", example = "true")
		public Boolean status;
	}
}