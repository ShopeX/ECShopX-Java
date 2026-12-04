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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新建分销员认证业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 * 文案：手机号码必须是11位 / 银行账号必填 / 身份证号必须是18位 / 开户人姓名必填且不能超过15个字符 / 身份证号码格式错误 / adapay 支付信息未配置（Redis 无 app_id）/ 用户创建失败 / 结算账户创建失败。
 */
@Schema(name = "AdapayPromoterCreateCertBizFailData")
public class AdapayPromoterCreateCertBizFailDataDoc {

	@Schema(description = "错误文案（八种固定）", example = "手机号码必须是11位")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
