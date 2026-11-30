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
 * 仅 OpenAPI 文档；删除角色成功信封，对应
 * {@code ApiResult.ok(Map.of("status", true))}：data 恒 1 键 status=true。
 * @Transactional 硬删除：employee_rel_roles 关联计数>0 →「该角色有账号关联，不可删除」422；
 * 逐行清理 common_lang_mod 全配置语种译文后 DELETE companys_roles；无匹配/影响行 0 →「删除的数据不存在」422。
 */
@Schema(name = "CompanysRolesManagementDeleteSuccessEnvelope")
public class CompanysRolesManagementDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果（恒 1 键，CompanysRolesManagementDeleteData）")
	public CompanysRolesManagementDeleteDataDoc data;

	@Schema(name = "CompanysRolesManagementDeleteData")
	public static class CompanysRolesManagementDeleteDataDoc {

		@Schema(description = "删除成功标记（布尔 true）", example = "true")
		public Boolean status;
	}
}