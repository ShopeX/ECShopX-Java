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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 新增问诊单成功信封（标准 ApiResult，front PrescriptionController.createDiagnosis）。
 * 证据：PrescriptionCreateDiagnosisService.createDiagnosis —— data 恒 1 键 url：
 * 快诊 580 initPreDemand 返回跳转地址 + 固定追加 "&thirdPlatform=0"。
 * 副作用：第三方快诊预问诊单创建（HTTP）；INSERT orders_diagnosis（prescription_status=1/status=1/
 * before_ai_data_list JSON/location_url/用药人快照/门店 ID）。
 */
@Schema(name = "OrdersFrontPrescriptionDiagnosisSuccessEnvelope")
public class OrdersFrontPrescriptionDiagnosisSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "问诊跳转（恒 1 键）")
	public OrdersFrontPrescriptionDiagnosisDataDoc data;

	@Schema(name = "OrdersFrontPrescriptionDiagnosisData")
	public static class OrdersFrontPrescriptionDiagnosisDataDoc {

		@Schema(
				description = "快诊问诊跳转地址（initPreDemand 返回 + \"&thirdPlatform=0\"）",
				example = "https://kz580.example.com/preDemand?token=abc&thirdPlatform=0")
		public String url;
	}
}