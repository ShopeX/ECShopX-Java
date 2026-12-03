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
 * 仅 OpenAPI 文档；可见商户类型列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * MerchantSettingController.getVisibleTypeList:1247）。**data 直接为扁平数组**（元素见 MerchantVisibleTypeListRow，10 键）。
 * 证据：MerchantTypeVisibleListQueryService.queryVisibleTypeList:41-85——恒 is_show=true；
 * parent_id>0 → 该父级直接子级（sort ASC + created ASC，name 过滤生效）；
 * parent_id=0 → **仅返回有可见子级的顶级类型**（顶级 name 过滤 → 子级计数〔无 name 过滤〕→ 按有子级的顶级 ID 集合重查）；无数据 []。
 * 语言硬编码 zh-CN。失败（HTTP 200 Dingo）：403 未激活 / 未激活或者被禁止登入 / 您没有此操作的权限 / 帐号没有绑定角色，请联系管理员添加；
 * parent_id 非法 → 真实 400「无效的 parent_id」。**本端点无 422 业务失败路径**。副作用：无（只读）。
 * @Activated(routeAlias="merchant.visibletype.list")。
 */
@Schema(name = "MerchantVisibleTypeListSuccessEnvelope")
public class MerchantVisibleTypeListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "可见类型扁平数组（每行恒 10 键；无数据 []）")
	public List<MerchantVisibleTypeListRowDoc> data;
}