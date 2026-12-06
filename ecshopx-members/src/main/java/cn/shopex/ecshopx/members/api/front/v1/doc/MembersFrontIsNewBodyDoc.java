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
 * 仅 OpenAPI 文档；H5 是否新会员入参（front MembersController.isNewMember，@FlexibleBody Map）。
 * 合并：query/form 首值铺底 → JSON body 覆盖 → Origin 头覆写 origin。
 * **仅读 mobile 一键**（coerceH5MobileInput：字符串 trim；整数值 Double/Float 归一 Long 串；空白 → null）。
 * company_id 取拦截器属性（客户端传值无效）；company_id ≤0 或 mobile 空/为"0" → is_new=1（不查库）。
 */
@Schema(name = "MembersFrontIsNewBody", description = "是否新会员入参（恒 1 键 mobile；缺失按新会员处理）")
public class MembersFrontIsNewBodyDoc {

	@Schema(description = "手机号（可选；trim/数值归一；缺失/空白/\"0\" → is_new=1 不查库；无格式校验，按原串查 members）",
			example = "13800138000")
	public Object mobile;
}
