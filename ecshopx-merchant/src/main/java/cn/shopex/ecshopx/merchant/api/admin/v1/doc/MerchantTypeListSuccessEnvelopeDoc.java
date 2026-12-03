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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；商户类型列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MerchantSettingController.getTypeList:492）。**data 直接为树数组**（顶级 parent_id=0；元素见 MerchantTypeListRow，12 属性）。
 * 证据：MerchantTypeListQueryService.queryTypeTree:42-97——company_id 过滤；sort_order_by 仅 asc/desc 生效（sort 方向），恒追加 updated DESC；
 * name 非空 → LIKE %name%（未转义）+ **关联扩展**（命中顶级带出其子级；命中子级带出其父级），按 ID 集合重查；无数据 []。
 * 失败（HTTP 200 Dingo）：403 未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加。
 * **本端点无 422 业务失败路径**（resolveName 吞 EmptyResultDataAccessException）。副作用：无（只读）。
 * @Activated(routeAlias="merchant.type.list")。
 */
@Schema(name = "MerchantTypeListSuccessEnvelope")
public class MerchantTypeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "类型树数组（顶级 parent_id=0；每行 12 属性，children 条件键；无数据 []）")
	public List<MerchantTypeListRowDoc> data;
}