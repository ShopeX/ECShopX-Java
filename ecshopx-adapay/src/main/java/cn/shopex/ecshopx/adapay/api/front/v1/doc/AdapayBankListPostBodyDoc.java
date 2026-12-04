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
 * 仅 OpenAPI 文档；获取银行列表（POST，@FrontAuth）请求体（@FlexibleBody(required=false) Map；**任何 CT**：query/form 参数折叠（FlexibleHttpServletParameterMap）先入，body putAll 覆盖（**null 值也覆盖**））。
 * 三字段全部可选：page/page_size 非数字/空白/null → 缺省 1/20（Number intValue 截断；**≤0 page_size → 全量返回**）；bank_name trim 非空 → contains LIKE %name%（不转义）。
 * **非法 JSON body 不产生真实 400**（required=false → null，仅剩 query/form）。业务不消费 JWT company_id（银行码表全表）。
 */
@Schema(name = "AdapayBankListPostBody")
public class AdapayBankListPostBodyDoc {

	@Schema(description = "页码（可选；非数字/空白/null → 1；page_size≤0 时忽略）", example = "1")
	public Object page;

	@Schema(description = "每页条数（可选；非数字/空白/null → 20；≤0 → 全量返回）", example = "20")
	public Object page_size;

	@Schema(description = "银行名过滤（可选；trim 非空 → contains LIKE %name%，不转义）", example = "工商")
	public Object bank_name;
}
