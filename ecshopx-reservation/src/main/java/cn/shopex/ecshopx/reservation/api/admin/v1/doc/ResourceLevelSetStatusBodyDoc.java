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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；修改资源状态请求体（@FlexibleBody(required=false) Map；query 同名键等价合并，body 覆盖 query）。
 * company_id 以 Operator JWT 覆盖。无必填校验——非法输入静默空数组或写 invalid。
 */
@Schema(name = "ResourceLevelSetStatusBody")
public class ResourceLevelSetStatusBodyDoc {

	@Schema(description = "资源位 ID（缺失/null/空白/非数字 → 不报错，data=[]；id+company 查无 → data=[]）", example = "3")
	public Object resourceLevelId;

	@Schema(description = "状态开关（**String.valueOf 后精确等于字符串 true → 写 active；其他一切值（含 Boolean true、数字 1、缺省 null）→ 写 invalid**）",
			example = "true")
	public Object status;
}
