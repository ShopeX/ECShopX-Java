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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发送导购员通知请求体（@FlexibleBody(required=false) Map；query 同名键合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。店铺上下文守卫：请求层 distributorIds 显式非空 → 422「您没有此操作的权限」。
 */
@Schema(name = "SalespersonNoticeSendBody")
public class SalespersonNoticeSendBodyDoc {

	@Schema(description = "通知 ID（**必填非 0 整数**；缺失/空白/0/非数字 → 422「请选择通知」；**查无不报错仍 status=true**（UPDATE 0 行 + 日志重建））",
			example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object notice_id;

	@Schema(description = "发送范围（**必填**；**字符串 all=全部店铺（展开为公司全部 distributor_id）或整数数组**；"
			+ "其他形态（缺省/空数组/含非法元素/超 int 范围）→ 422「请选择店铺」）",
			example = "[5,6]", requiredMode = Schema.RequiredMode.REQUIRED)
	public Object distributor_id;
}
