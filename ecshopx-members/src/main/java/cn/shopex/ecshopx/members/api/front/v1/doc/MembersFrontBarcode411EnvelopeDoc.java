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
 * 仅 OpenAPI 文档；H5 会员码缺失包装信封（**HTTP 仍 200**，控制器直写，非异常路径）。
 * 证据：{@code MembersController.absentUserCardCode411}——claims.user_card_code 与 members.user_card_code 均缺失
 * （null/空白/字面 0/空数组）或不可归一（false/非空数组/Map/Collection）→ 直写 {data:{message:获取失败！,status_code:411}}。
 * **嵌入码 411 为本端点专属**（无 code 键，无 ApiResult 包装）。
 */
@Schema(name = "MembersFrontBarcode411Envelope", description = "会员码缺失（HTTP 200，data.status_code=411）")
public class MembersFrontBarcode411EnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontBarcode411DataDoc data;

	@Schema(name = "MembersFrontBarcode411Data")
	public static class MembersFrontBarcode411DataDoc {

		@Schema(description = "错误文案，固定：获取失败！", example = "获取失败！")
		public String message;

		@Schema(description = "嵌入状态码，固定 411（HTTP 仍为 200）", example = "411")
		public Integer status_code;
	}
}
