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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；地区权限删除成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}：data 恒 1 键 status=true。
 * 软删除：UPDATE companys_regionauth SET state=-1, updated=now WHERE regionauth_id={id} AND company_id AND state=1；
 * 影响行≤0（不存在/已删除/禁用 state=0/非数字 id）→「操作失败」422。
 */
@Schema(name = "CompanysRegionauthDelSuccessEnvelope")
public class CompanysRegionauthDelSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键，CompanysRegionauthDelData）")
	public CompanysRegionauthDelDataDoc data;

	@Schema(name = "CompanysRegionauthDelData")
	public static class CompanysRegionauthDelDataDoc {

		@Schema(description = "删除成功标记（布尔 true）", example = "true")
		public Boolean status;
	}
}