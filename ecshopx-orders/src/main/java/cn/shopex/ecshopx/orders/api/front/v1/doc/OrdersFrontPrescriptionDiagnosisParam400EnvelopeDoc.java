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
 * 仅 OpenAPI 文档；H5 新增问诊单参数失败信封（**HTTP 仍 200**，orders front DINGO_400：
 * BadRequestException → {"data":{message,status_code:400}}，无 code/msg/errors 键）。
 * 可证文案（PrescriptionCreateDiagnosisService）：缺少订单信息（order_id 缺失/空白/非 Long）；
 * 缺少参数（claims.company_id 缺失/非 Long）；缺少用户信息（claims.user_id 缺失/非 Long）；
 * 请选择用药人（medication_personnel_id）；请选择用药人是否孕妇 / 请选择用药人是否哺乳期（非 0/1/布尔）；
 * 请选择症状（键缺失/非数组/元素非对象/value 非数组）；请选择是否使用过此类药物 / 请选择肝肾功能是否有异常（键缺失/null）。
 * **嵌入 422**：订单不存在/用药人不存在/缺少配置/问诊单创建失败（ResourceException，见 BizFail 信封）。
 */
@Schema(
		name = "OrdersFrontPrescriptionDiagnosisParam400Envelope",
		description = "新增问诊单参数失败信封（HTTP 200，data.status_code=400）")
public class OrdersFrontPrescriptionDiagnosisParam400EnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPrescriptionDiagnosisParam400DataDoc data;

	@Schema(name = "OrdersFrontPrescriptionDiagnosisParam400Data")
	public static class OrdersFrontPrescriptionDiagnosisParam400DataDoc {

		@Schema(description = "错误文案（见类注释列举 9 条）", example = "请选择用药人")
		public String message;

		@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
		public Integer status_code;
	}
}