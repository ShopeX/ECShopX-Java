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
 * 仅 OpenAPI 文档；H5 绑定导购入参（front MembersController.bindSalesperson，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin（H5LoginRequestAssembler.merge）；
 * **方法仅读取 work_userid 一键**（trimToNull）。company_id/user_id/unionid/mobile 均取自 JWT claims
 * （resolveCompanyId：属性→claims 回退；resolveUserId：claims.user_id 必须 >0；unionid/mobile 缺省空串），
 * 客户端 body 传这些键无效。
 */
@Schema(name = "MembersFrontBindSalespersonBody", description = "绑定导购入参（恒 1 键；work_userid 必填）")
public class MembersFrontBindSalespersonBodyDoc {

	@Schema(description = "导购企微员工编号（必填；trim 后非空，否则 422 导购员工编号不能为空；"
			+ "按 company_id+work_userid 查 shop_salesperson（salesperson_type=shopping_guide 且 is_valid=true），未命中 → 200 软失败 导购不存在）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "ZhangSan")
	public String work_userid;
}
