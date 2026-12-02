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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取用户可用优惠券**空结果**信封（UserDiscountController.getUserCardList）。
 * **响应为裸 {data:{list:[],count:0}}，无 code/msg 包装**；注意空结果键为 count（非 total_count）：
 * user_id=0 短路分支与 buildList 空列表分支均返回 {list:[],count:0}。
 */
@Schema(
		name = "UserDiscountUserCardListEmptyEnvelope",
		description = "空结果（裸 data 包装；键为 count 而非 total_count；user_id=0 或过滤后为空）")
public class UserDiscountUserCardListEmptyEnvelopeDoc {

	@Schema(description = "空列表结果")
	public UserDiscountUserCardListEmptyDataDoc data;

	@Schema(name = "UserDiscountUserCardListEmptyData")
	public static class UserDiscountUserCardListEmptyDataDoc {

		@Schema(description = "固定空数组", example = "[]")
		public List<Object> list;

		@Schema(description = "固定 0（注意：空结果键为 count，非 total_count）", example = "0")
		public Integer count;
	}
}