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
 * 仅 OpenAPI 文档；H5 保存浏览入参（front MembersController.saveBrowseHistory，@FlexibleBody Map）。
 * **本端点不走 H5LoginRequestAssembler.merge**：仅读 item_id 一键，body 优先（trimToNull），
 * body 缺失/空白时回退同名 query 参数；双缺 → 422 参数错误（errors.item_id=[validation.required]）。
 * company_id/user_id 取自拦截器属性/claims（resolveCompanyId/resolveUserId），body 传值无效。
 * 宽松解析：trim 后须匹配 ^[1-9]\d*$，否则按 0 处理 → 200 data.status=false（不报错）。
 */
@Schema(name = "MembersFrontBrowseHistorySaveBody", description = "保存浏览入参（恒 1 键；item_id 必填，body 优先 query 回退）")
public class MembersFrontBrowseHistorySaveBodyDoc {

	@Schema(description = "商品 SKU ID（必填；body 优先，缺失回退 query item_id；双缺 → 422 参数错误 + errors.item_id=[validation.required]；"
			+ "非 ^[1-9]\\d*$ 宽松归 0 → 200 status=false；商品不存在同样 status=false）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "101")
	public Object item_id;
}
