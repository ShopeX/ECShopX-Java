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
 * 仅 OpenAPI 文档；H5 缺货订阅成功信封（标准 ApiResult，front MembersController.itemsSubscribe）。
 * 证据：{@code WxappGoodsArrivalNoticeSubscribeService.itemsSubscribe}——**切换语义**：
 * 已订阅（subscribe_notice NO 行存在）→ 删除（取消）；未订阅 → 校验商品存在后插入；Redis hash 同步切换。
 * **data 双形态**：订阅后 → 恒 3 键 {user_id,item_id,item_name}（**全 String**，item_name=多语言商品名快照）；
 * 取消后 → **data=[]（空数组）**。
 * 副作用：subscribe_notice 插入/删除；Redis 到货通知 hash 字段写入（{open_id,wxa_appid} JSON）/删除。
 */
@Schema(name = "MembersFrontItemsSubscribeSuccessEnvelope")
public class MembersFrontItemsSubscribeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：订阅后 → 3 键对象（全 String）；取消后 → []（空数组）",
			oneOf = {MembersFrontItemsSubscribeDataDoc.class})
	public Object data;

	@Schema(name = "MembersFrontItemsSubscribeData")
	public static class MembersFrontItemsSubscribeDataDoc {

		@Schema(description = "会员 user_id（String）", example = "99")
		public String user_id;

		@Schema(description = "商品 SKU ID（String）", example = "101")
		public String item_id;

		@Schema(description = "商品名（订阅时多语言快照，存 remarks；null → \"\"）", example = "口罩")
		public String item_name;
	}
}
