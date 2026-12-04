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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；测试短信请求体（@FlexibleBody Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。tmpl_name 必填（template_name 备用键实际不可达：tmpl_name 空白已在前面抛错）。
 */
@Schema(name = "PromotionsSmsSendTestBody")
public class PromotionsSmsSendTestBodyDoc {

	@Schema(description = "短信模板名（**必填非空**；否则 422「短信模板名称必填」；按 company_id+tmpl_name 查 sms_template，"
			+ "查无回退内置默认模板注册表，再查无 → 422「未知短信模板」；trade_pay_success/registration_result_notice 有内置测试占位数据）",
			example = "trade_pay_success", requiredMode = Schema.RequiredMode.REQUIRED)
	public String tmpl_name;

	@Schema(description = "模板名备用键（**实际不可达**：仅 tmpl_name trim 后为空才读取，而该情形已先抛「短信模板名称必填」）", example = "trade_pay_success")
	public String template_name;

	@Schema(description = "测试手机号（**必填非空**；否则 422「测试手机必填」；**支持逗号分隔多号码**（split 后 trim 过滤空段）；"
			+ "全为空段 → 嵌入 400「手机号格式不正确,不能发送短信」；无格式/位数校验）",
			example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
	public String mobile;

	@Schema(description = "模板内容（**必填非空**；否则 422「模板内容必填」；作为发送正文，{{中文标签}} 占位符按测试数据替换"
			+ "（trade_pay_success：{{支付时间}}=now、{{支付金额}}=99999.99；registration_result_notice：{{活动名称}}/{{审核结果}}；其他模板不替换）；"
			+ "fan-out 类型追加「 拒收请回复R」；签名【sms_idiograph】OEM 数云前置、否则后置）",
			example = "您已支付{{支付金额}}元，支付时间{{支付时间}}。", requiredMode = Schema.RequiredMode.REQUIRED)
	public String content;
}
