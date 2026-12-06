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
 * 仅 OpenAPI 文档；H5 收藏商品入参 body（front MembersController.addItemsFav，@FlexibleBody Map）。
 * **body 仅读 item_type 一键**（query item_type 非空白优先；均缺省 normal）；
 * pointsmall → 积分商城快照（pointsmall_items，point 取快照值）；其他值 → 普通商品快照（items，point=0）。
 * item_id 走 path（见 @Operation.parameters）；company_id/user_id 取自拦截器属性/claims，body 传值无效。
 */
@Schema(name = "MembersFrontItemsFavAddBody", description = "收藏商品 body 入参（恒 1 键；item_type 可选，query 优先）")
public class MembersFrontItemsFavAddBodyDoc {

	@Schema(description = "商品类型（可选；query item_type 非空白优先，其次本键，均缺省 normal；"
			+ "pointsmall=积分商城商品（快照含 point）；其他值按普通商品处理并原样存 item_type）",
			example = "normal")
	public String item_type;
}
