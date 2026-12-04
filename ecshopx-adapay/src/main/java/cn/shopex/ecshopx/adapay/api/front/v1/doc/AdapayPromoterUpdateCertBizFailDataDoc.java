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
 * 仅 OpenAPI 文档；编辑分销员认证业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 * 文案：认证ID必传 / 开户信息不存在（member_id 非数字或本租户无行）/ 手机号码必须是11位 / 银行账号必填 / 身份证号必须是18位 / 开户人姓名必填且不能超过15个字符 / 身份证号码格式错误 / 未查询到更新数据（结算行缺失）/ 用户更新失败 / 结算账户更新失败。
 */
@Schema(name = "AdapayPromoterUpdateCertBizFailData")
public class AdapayPromoterUpdateCertBizFailDataDoc {

	@Schema(description = "错误文案（十种固定）", example = "开户信息不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
