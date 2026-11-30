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

package cn.shopex.ecshopx.deposit.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；获取储值协议成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * RechargeController:413）。data 双形态（{@code RechargeAgreementReadService.getAgreementPayload}:34-44）：
 * 协议存在 → 对象 {company_id, content}（均 String）；不存在 → 空数组 []。
 */
@Schema(name = "DepositRechargeAgreementGetSuccessEnvelope")
public class DepositRechargeAgreementGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "储值协议（双形态：协议对象 {company_id,content} 或空数组 []）",
			oneOf = {AgreementDataDoc.class, EmptyArrayDoc.class})
	public Object data;

	@Schema(name = "DepositRechargeAgreementGetDataObject", description = "协议对象（恒 2 键）")
	public static class AgreementDataDoc {

		@Schema(description = "公司 id（String）", example = "1")
		public String company_id;

		@Schema(description = "协议内容（String，可 null）", example = "储值协议条款...")
		public String content;
	}

	@Schema(name = "DepositRechargeAgreementGetEmptyArray", description = "协议不存在时恒 []")
	public static class EmptyArrayDoc extends ArrayList<Object> {
		private static final long serialVersionUID = 1L;
	}
}