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
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取权限详情成功信封，对应
 * {@code ApiResult.ok(rolesPermissionQueryService.getPermission(version, jwt, requestLang))}：
 * data 为权限菜单树数组（CompanysPermissionMenuNode）。
 * 公司不存在/过期 → data 恒 [{url:"/login"}]；菜单无匹配行 → data=[]。
 */
@Schema(name = "CompanysPermissionGetSuccessEnvelope")
public class CompanysPermissionGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(
			description = "权限菜单树（顶层节点数组；公司不存在/过期退化 [{url:\"/login\"}]；无匹配菜单 []）")
	public List<CompanysPermissionMenuNodeDoc> data;
}