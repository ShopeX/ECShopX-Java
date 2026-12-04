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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后关闭请求体（@FlexibleBody(required=false)：query/form 折叠 + body putAll；**仅 aftersales_bn/user_id 两键被取用**，其余键忽略）。
 * company_id 恒取 JWT（controller parseLongStrict：缺失/非数字 → BadRequestException → **嵌入 400 企业id必填**，DINGO_400）；user_id 缺省 JWT（提供时覆盖，可指定他人 id——服务按 user_id 过滤，0 时不过滤）。
 */
@Schema(name = "AftersalesFrontCloseBody")
public class AftersalesFrontCloseBodyDoc {

	@Schema(description = "售后单号（必填严格 long；缺失/空白/非数字 → 422 售后单号必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "202601010001")
	public Object aftersales_bn;

	@Schema(description = "会员 id（可选；缺省 JWT user_id；严格 long 校验；0 → 不按用户过滤）", example = "1001")
	public Object user_id;
}
