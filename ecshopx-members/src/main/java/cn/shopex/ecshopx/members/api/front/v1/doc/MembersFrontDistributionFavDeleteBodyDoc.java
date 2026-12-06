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
 * 仅 OpenAPI 文档；H5 取消收藏店铺入参（front MembersController.deleteDistributionFav，@FlexibleBody Map）。
 * **不走 merge**：body 含 distributor_id 键即用 body 值（**null/空白也占用，不再回退**），否则回退 query distributor_id。
 * 校验（isDistributorIdRequiredFailure/resolveDistributorIdForDeleteDistributionFav）：null/空白串/空数组 →
 * 嵌入 422 删除收藏店铺出错.（fieldErrors 不展开）；单元素数组/Collection 逐层解包（≤8 层）；
 * 多元素/Map/布尔 → 嵌入 422 参数有误；数字/数字串 → Long（**0 → 422 参数有误**，负数放行）；
 * **非数字串原样透传作 SQL 等值参数**（删除不命中仍成功）。
 * company_id/user_id 取自拦截器属性/claims，body 传值无效。
 */
@Schema(name = "MembersFrontDistributionFavDeleteBody", description = "取消收藏店铺入参（恒 1 键；distributor_id 必填，body 键优先 query 回退）")
public class MembersFrontDistributionFavDeleteBodyDoc {

	@Schema(description = "店铺 ID（必填；数字或数字串，单元素数组逐层解包 ≤8 层；null/空白/空数组 → 422 删除收藏店铺出错.；"
			+ "多元素数组/Map/布尔/0 → 422 参数有误；非数字串原样作等值查询（不命中仍 status=true）；负数放行）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
	public Object distributor_id;
}
