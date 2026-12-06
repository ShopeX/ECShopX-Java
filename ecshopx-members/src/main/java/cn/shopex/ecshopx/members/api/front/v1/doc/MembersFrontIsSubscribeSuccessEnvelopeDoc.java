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
 * 仅 OpenAPI 文档；H5 是否订阅商品成功信封（标准 ApiResult，front MembersController.IsSubscribe）。
 * 证据：{@code WxappGoodsArrivalNoticeSubscribeService.isSubscribe}——Redis HGET 到货通知 hash
 * （key 含 source/company_id/item_id 原串/distributor_id，field=user_id）。
 * **data 双形态**：命中 → 恒 3 键 {user_id,item_id,item_name}（**全 String**；item_id 为 path 原串；
 * item_name 仅 path 匹配 ^[1-9]\d*$ 时解析多语言商品名，否则 ""）；未命中/匿名 user_id → **data=[]（空数组）**。
 * source：claims.alipay_user_id 非空 → alipay，否则 wechat。只读（Redis + 商品名 lookup），无副作用。
 */
@Schema(name = "MembersFrontIsSubscribeSuccessEnvelope")
public class MembersFrontIsSubscribeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：已订阅 → 3 键对象（全 String）；未订阅/匿名 → []（空数组）",
			oneOf = {MembersFrontIsSubscribeDataDoc.class})
	public Object data;

	@Schema(name = "MembersFrontIsSubscribeData")
	public static class MembersFrontIsSubscribeDataDoc {

		@Schema(description = "会员 user_id（String）", example = "99")
		public String user_id;

		@Schema(description = "商品 ID（**String，path 原串**，不做数字校验）", example = "101")
		public String item_id;

		@Schema(description = "商品名（多语言解析；path 非 ^[1-9]\\d*$ 或解析失败 → \"\"）", example = "口罩")
		public String item_name;
	}
}
