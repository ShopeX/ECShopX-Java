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
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 收藏店铺列表成功信封（标准 ApiResult，front MembersController.getDistributionFavList）。
 * 证据：{@code MemberDistributionFavListService.getDistributionFavList}——
 * **data 三形态**：本页无收藏记录 → **data=[]（空数组）**；
 * 有收藏但 ids 全非法或有效店未命中 → **{total_count:收藏总数, list:[]}**（total_count 语义切换为 favTotal）；
 * 命中有效店 → {total_count:**命中有效店数**（非收藏总数）, list:店铺行 80 键（含 fav_num）}。
 * 店铺行按收藏 fav_id 倒序 ids 顺序输出，仅 is_valid=true；mobile/contact 加密原样。
 * 只读（DB + Redis 自配送配置），无副作用。鉴权合并失败 → HTTP 200 嵌入 422。
 */
@Schema(name = "MembersFrontDistributionFavListSuccessEnvelope")
public class MembersFrontDistributionFavListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**三形态**：本页无收藏 → []；收藏存在但有效店未命中 → {total_count:收藏总数,list:[]}；命中 → {total_count:有效店数,list}",
			oneOf = {MembersFrontDistributionFavListDataDoc.class})
	public Object data;

	@Schema(name = "MembersFrontDistributionFavListData")
	public static class MembersFrontDistributionFavListDataDoc {

		@Schema(description = "计数（**语义随分支切换**：命中有效店 → 本页 ids 命中的有效店数；有效店全未命中 → 当前用户收藏总数）", example = "1")
		public Long total_count;

		@Schema(description = "店铺行数组（收藏 fav_id 倒序 ids 顺序；仅 is_valid=true；行 80 键见 MembersFrontDistributionFavRow；未命中 []）")
		public List<MembersFrontDistributionFavRowDoc> list;
	}
}
