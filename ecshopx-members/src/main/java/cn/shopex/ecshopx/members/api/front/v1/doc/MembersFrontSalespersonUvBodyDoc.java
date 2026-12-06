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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 导购 UV 入参（front MembersController.salespersonUniqueVisito，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * **仅读 work_userid 一键**（trimToNull，缺失 → 422 导购员工编号不能为空）；
 * unionid 取自 claims（缺省空串），company_id 取自属性/claims，body 传值无效。
 */
@Schema(name = "MembersFrontSalespersonUvBody", description = "导购 UV 入参（恒 1 键；work_userid 必填）")
public class MembersFrontSalespersonUvBodyDoc {

	@Schema(description = "导购企微员工编号（必填；trim 后非空，否则 422 导购员工编号不能为空；作为 gu_user_id 上报营销中心）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "ZhangSan")
	public String work_userid;
}
