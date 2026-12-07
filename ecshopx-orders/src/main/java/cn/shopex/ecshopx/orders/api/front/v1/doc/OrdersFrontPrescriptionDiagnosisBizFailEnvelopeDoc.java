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
 * 仅 OpenAPI 文档；H5 新增问诊单业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 可证文案（PrescriptionCreateDiagnosisService）：订单不存在（company+order〔+user 视 random〕查无）；
 * 用药人不存在（本人限定查无）；缺少配置（快诊门店 ID 无法解析：店铺 peek 与医药行业配置均缺）；
 * 问诊单创建失败（快诊 initPreDemand 返回空白/前后数据 JSON 序列化失败）。
 * **嵌入 400**：参数校验系列（BadRequestException，见 Param400 信封）。
 */
@Schema(
		name = "OrdersFrontPrescriptionDiagnosisBizFailEnvelope",
		description = "新增问诊单业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontPrescriptionDiagnosisBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontPrescriptionDiagnosisBizFailDataDoc data;

	@Schema(name = "OrdersFrontPrescriptionDiagnosisBizFailData")
	public static class OrdersFrontPrescriptionDiagnosisBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 4 条）", example = "问诊单创建失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}