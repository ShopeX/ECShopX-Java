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
 * 仅 OpenAPI 文档；H5 心愿单查询成功信封（标准 ApiResult，front MembersController.getArticleFavInfo）。
 * 证据：{@code MemberArticleFavGetInfoService.getArticleFavInfo}——
 * **data 双形态**：命中收藏且文章存在 → 文章详情行（MembersFrontArticleFavInfoRow，24 固定键 + 8 *_lang 条件键）；
 * **其余一律 data=[]（空数组）**：query article_id 参数缺失（**先于鉴权合并判定，匿名也返回 []**）/
 * 非 Long 数字串 / ≤0 / 收藏未命中 / 收藏行 company_id/article_id 非法 / 文章已删除。
 * 只读（DB），无副作用。鉴权合并失败 → ResourceException 获取用户信息失败 → HTTP 200 嵌入 422。
 */
@Schema(name = "MembersFrontArticleFavInfoSuccessEnvelope")
public class MembersFrontArticleFavInfoSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "**双形态**：命中 → 文章详情行对象；缺失/非法/未收藏/文章删除 → []（空数组）",
			oneOf = {MembersFrontArticleFavInfoRowDoc.class})
	public Object data;
}
