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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 新增问诊单请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：PrescriptionController.createDiagnosis → PrescriptionCreateDiagnosisService.createDiagnosis:81-300。
 * 读取 14 用户键（见字段）；company_id/user_id 由 claims 覆写（缺失/非 Long → 400 缺少参数/缺少用户信息）。
 * **prescription_order_random 非空白 → 订单查询不锁 user_id**（分享代问诊场景）。
 * 校验失败 BadRequestException → **嵌入 400**；订单/用药人/配置/第三方失败 ResourceException → 嵌入 422（HTTP 均 200）。
 */
@Schema(
		name = "OrdersFrontPrescriptionDiagnosisBody",
		description = "新增问诊单入参（order_id/medication_personnel_id/孕妇/哺乳/症状/用药史/肝肾 7 键必填；query/body 等价合并，body 优先）")
public class OrdersFrontPrescriptionDiagnosisBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "订单号（**必填**；缺失/空白/非 Long → 嵌入 400 缺少订单信息；查无 → 422 订单不存在）",
			example = "202612070001")
	public Object order_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "用药人 ID（**必填**；缺失/非 Long → 400 请选择用药人；查无（id+company_id+user_id 本人限定）→ 422 用药人不存在）",
			example = "1")
	public Object medication_personnel_id;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否孕妇（**必填**；0/1/true/false〔字符串忽略大小写〕；其余 → 400 请选择用药人是否孕妇）",
			example = "0")
	public Object is_pregnant_woman;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否哺乳期（**必填**；0/1/true/false；其余 → 400 请选择用药人是否哺乳期）",
			example = "0")
	public Object is_lactation;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "症状选择（**必填**；数组，元素 {value:[...]}；缺失/非数组/元素非对象/value 非数组 → 400 请选择症状；"
					+ "value 元素 String.valueOf 去重逗号拼接提交快诊；元素结构见 OrdersFrontPrescriptionSymptomItem）")
	@ArraySchema(schema = @Schema(implementation = OrdersFrontPrescriptionSymptomItemDoc.class))
	public List<OrdersFrontPrescriptionSymptomItemDoc> before_ai_result_symptom;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "是否使用过此类药物（**必填**；键缺失/null → 400 请选择是否使用过此类药物；宽松转 是/否：0/false/空白 → 否，其余 → 是）",
			example = "0")
	public Object before_ai_result_used_medicine;

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "肝肾功能是否异常（**必填**；键缺失/null → 400 请选择肝肾功能是否有异常；宽松转 是/否）",
			example = "0")
	public Object before_ai_result_body_abnormal;

	@Schema(description = "过敏史（可选；空白 → 否；原样字符串提交）", example = "否")
	public Object before_ai_result_allergy_history;

	@Schema(
			description = "分享代问诊随机串（可选；**非空白 → 订单查询不锁 user_id**；仅控制查询范围，不透传第三方）",
			example = "")
	public Object prescription_order_random;

	@Schema(description = "问诊服务类型（可选；int，缺省/非法 → 0；透传快诊 service_type）", example = "0")
	public Object service_type;

	@Schema(description = "来源标记（可选；int，缺省/非法 → 0；透传快诊 source_from）", example = "0")
	public Object source_from;

	@Schema(description = "用药人地址（可选；null → 空串；透传 user_family_addr）", example = "")
	public Object user_family_addr;

	@Schema(description = "凭证图片列表（可选；缺省空串；原样透传 img_list）", example = "")
	public Object img_list;

	@Schema(description = "第三方回跳地址（可选；缺省空串；透传 third_return_url）", example = "https://m.example.com/rx/result")
	public Object third_return_url;

	/** 症状元素。证据：createDiagnosis 症状解析（元素 Map，读 value 数组）。 */
	@Schema(name = "OrdersFrontPrescriptionSymptomItem", description = "症状选择元素（仅读 value 数组键）")
	public static class OrdersFrontPrescriptionSymptomItemDoc {

		@Schema(
				description = "症状值数组（**必填数组**；元素 String.valueOf 去重逗号拼接；非数组 → 400 请选择症状）",
				example = "[\"发热\",\"咳嗽\"]")
		public List<Object> value;
	}
}