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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；导购企微关联成功信封（标准 ApiResult）。只读，无写副作用；GET 不触发类级 @ShopLog。
 * **不读取 JWT company_id、查询不过滤公司（salespersonId 直查，代码原样）**。
 * @Activated(routeAlias="workwechat.rel.list")；类级 DINGO/DINGO_422/unauthorized=true。
 */
@Schema(name = "WorkWechatRelListSuccessEnvelope")
public class WorkWechatRelListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public WorkWechatRelListDataDoc data;
}
