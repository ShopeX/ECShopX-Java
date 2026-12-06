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
 * 仅 OpenAPI 文档；H5 会员注销入参（front MembersController.deleteMember，@FlexibleBody Map）。
 * 证据：h5LoginRequestAssembler.merge（query 铺底 → body 覆盖 → Origin 覆写 origin）；
 * **仅读取 is_delete 一键**（ValuePresence.hasEffectiveValue：非空非 0 即真）。
 * is_delete 假/缺失 → **预检模式**：可注销时返回脱敏手机号确认（不执行删除）；真 → 执行注销事务。
 */
@Schema(name = "MembersFrontMemberDeleteBody", description = "会员注销入参（is_delete 确认开关）")
public class MembersFrontMemberDeleteBodyDoc {

	@Schema(description = "注销确认（有效值（非空非 0）→ 执行注销；缺失/0/空 → 预检返回脱敏手机号；被阻止时无论何值均返回阻止文案）",
			example = "1")
	public Object is_delete;
}