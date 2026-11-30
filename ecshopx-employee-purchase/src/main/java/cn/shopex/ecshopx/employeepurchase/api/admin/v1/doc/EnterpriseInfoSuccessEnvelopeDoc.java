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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业详情成功信封（**标准 ApiResult**，{@code ApiResult.ok(payload)}，
 * EnterpriseController:235-236，返回类型 ApiResult&lt;Object&gt;）。
 * data 为联合形态：命中企业 → 企业行对象（14 基础键；email 认证另含 5 SMTP 键）；id 空白/非数字/不存在 → 空数组 []。
 * 证据：{@code EnterpriseInfoService.getEnterpriseInfo}（:43-107）。只读查询，无写库。
 * @Activated(routeAlias="employeepurchase.enterprise.get")。
 */
@Schema(name = "EnterpriseInfoSuccessEnvelope")
public class EnterpriseInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "企业详情（命中 → 企业行对象；id 无效/不存在 → 空数组 []）",
			oneOf = {EnterpriseInfoRowDoc.class, EnterpriseInfoEmptyArrayDoc.class})
	public Object data;
}